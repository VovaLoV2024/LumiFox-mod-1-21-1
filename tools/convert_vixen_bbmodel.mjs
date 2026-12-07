#!/usr/bin/env node
/**
 * Rebuild the GeckoLib runtime resources from the preserved upstream Vixen BBModel.
 *
 * Run from the LumiFox repository root:
 *   node tools/convert_vixen_bbmodel.mjs
 *
 * This does not remodel the character. It converts the original Blockbench
 * bone hierarchy, cube bounds, pivots, UV faces, planar mesh details and
 * animation keyframes into the GeckoLib Bedrock-style resource format.
 */
import { readFileSync, writeFileSync, mkdirSync } from "node:fs";
import { dirname } from "node:path";

const sourcePath = "src/main/resources/assets/lumifox/source/vixen/model.bbmodel";
const geoPath = "src/main/resources/assets/lumifox/geo/vixen.geo.json";
const animationPath = "src/main/resources/assets/lumifox/animations/vixen.animation.json";
const model = JSON.parse(readFileSync(sourcePath, "utf8"));

const groups = new Map(model.groups.map(group => [group.uuid, group]));
const elementIds = new Set(model.elements.map(element => element.uuid));
const parentById = Object.create(null);
const groupOrder = [];

function walkOutliner(node, parent = null) {
    if (typeof node === "string") {
        if (elementIds.has(node))
            parentById[node] = parent;
        return;
    }

    parentById[node.uuid] = parent;
    if (groups.has(node.uuid))
        groupOrder.push(node.uuid);

    for (const child of node.children ?? [])
        walkOutliner(child, node.uuid);
}

for (const node of model.outliner)
    walkOutliner(node);

function isVisibleGroup(groupId) {
    let currentId = groupId;
    while (currentId && groups.has(currentId)) {
        const group = groups.get(currentId);
        if (group.visibility === false || group.export === false)
            return false;
        currentId = parentById[currentId];
    }
    return true;
}

// Experimental sign conversion for static geometry rotations only.
// Animation keyframes are deliberately left unchanged for this test.
function toBedrockRotation(rotation) {
    return [-rotation[0], -rotation[1], rotation[2]].map(value => value === 0 ? 0 : value);
}

const bonesById = new Map();

for (const groupId of groupOrder) {
    const group = groups.get(groupId);
    const bone = {
        name: group.name,
        pivot: group.origin ?? [0, 0, 0],
        cubes: []
    };
    const parentId = parentById[groupId];

    if (parentId && groups.has(parentId))
        bone.parent = groups.get(parentId).name;
    if (group.rotation?.some(value => Math.abs(value) > 1e-8))
        bone.rotation = toBedrockRotation(group.rotation);

    bonesById.set(groupId, bone);
}

function convertCube(element) {
    const cube = {
        origin: element.from,
        size: element.to.map((value, index) => value - element.from[index]),
        uv: {}
    };

    for (const [side, face] of Object.entries(element.faces ?? {})) {
        const [u1, v1, u2, v2] = face.uv;
        cube.uv[side] = {
            uv: [u1, v1],
            uv_size: [u2 - u1, v2 - v1]
        };
    }

    if (element.rotation?.some(value => Math.abs(value) > 1e-8)) {
        cube.pivot = element.origin;
        cube.rotation = toBedrockRotation(element.rotation);
    }

    return cube;
}

function convertPlanarMeshFace(element, face) {
    const vertices = face.vertices.map(vertexId => ({
        position: element.origin.map((value, axis) => value + element.vertices[vertexId][axis]),
        uv: face.uv[vertexId]
    }));

    const min = [0, 1, 2].map(axis => Math.min(...vertices.map(vertex => vertex.position[axis])));
    const max = [0, 1, 2].map(axis => Math.max(...vertices.map(vertex => vertex.position[axis])));
    const size = max.map((value, axis) => value - min[axis]);
    const planeAxis = size.findIndex(value => Math.abs(value) < 1e-7);

    if (planeAxis < 0)
        throw new Error(`Unsupported non-planar Vixen mesh face: ${element.name}`);

    // These axis directions reproduce Blockbench's face UV orientation.
    const uAxis = planeAxis === 0 ? 2 : 0;
    const vAxis = planeAxis === 1 ? 2 : 1;
    const vSign = planeAxis === 1 ? 1 : -1;
    const uValues = vertices.map(vertex => vertex.position[uAxis]);
    const vValues = vertices.map(vertex => vertex.position[vAxis] * vSign);
    const uMin = Math.min(...uValues);
    const uMax = Math.max(...uValues);
    const vMin = Math.min(...vValues);
    const vMax = Math.max(...vValues);

    const findCorner = (u, v) => vertices.find(vertex =>
        Math.abs(vertex.position[uAxis] - u) < 1e-6 &&
        Math.abs(vertex.position[vAxis] * vSign - v) < 1e-6);

    const topLeft = findCorner(uMin, vMin);
    const topRight = findCorner(uMax, vMin);
    const bottomLeft = findCorner(uMin, vMax);

    if (!topLeft || !topRight || !bottomLeft)
        throw new Error(`Could not map source UVs for Vixen mesh: ${element.name}`);

    const uv = {
        uv: topLeft.uv,
        uv_size: [
            topRight.uv[0] - topLeft.uv[0],
            bottomLeft.uv[1] - topLeft.uv[1]
        ]
    };

    const faces = planeAxis === 0 ? { west: uv, east: uv }
        : planeAxis === 1 ? { up: uv, down: uv }
        : { north: uv, south: uv };

    return { origin: min, size, uv: faces };
}

for (const element of model.elements) {
    const parentId = parentById[element.uuid];
    if (!isVisibleGroup(parentId) || element.visibility === false || element.export === false)
        continue;
    const parentBone = bonesById.get(parentId);

    if (!parentBone)
        throw new Error(`No source bone found for Vixen element ${element.name}`);

    if (element.type === "cube") {
        parentBone.cubes.push(convertCube(element));
    } else if (element.type === "mesh") {
        for (const face of Object.values(element.faces ?? {}))
            parentBone.cubes.push(convertPlanarMeshFace(element, face));
    } else {
        throw new Error(`Unsupported Blockbench element type: ${element.type}`);
    }
}

const geo = {
    format_version: "1.12.0",
    "minecraft:geometry": [{
        description: {
            identifier: "geometry.lumifox.vixen",
            texture_width: model.resolution.width,
            texture_height: model.resolution.height,
            visible_bounds_width: 3.0,
            visible_bounds_height: 3.0,
            visible_bounds_offset: [0, 1.1, 0]
        },
        bones: groupOrder.map(groupId => {
            const bone = bonesById.get(groupId);
            if (!bone.cubes.length)
                delete bone.cubes;
            return bone;
        })
    }]
};

function vectorFromDataPoint(point) {
    return ["x", "y", "z"].map(axis => {
        const value = Number.parseFloat(point?.[axis] ?? "0");
        return Number.isFinite(value) ? value : 0;
    });
}

const animationFile = { format_version: "1.8.0", animations: {} };

for (const animation of model.animations ?? []) {
    const output = {};
    output.loop = animation.loop === "loop" ? true
        : animation.loop === "hold" ? "hold_on_last_frame" : false;

    if (animation.override)
        output.override_previous_animation = true;

    const bones = {};
    let maxTime = 0;

    for (const [groupId, animator] of Object.entries(animation.animators ?? {})) {
        const group = groups.get(groupId);
        if (!group || !animator.keyframes?.length)
            continue;

        const channels = {};

        for (const keyframe of animator.keyframes) {
            if (!["rotation", "position", "scale"].includes(keyframe.channel))
                continue;

            const point = keyframe.data_points?.[0];
            if (!point)
                continue;

            const time = Number(keyframe.time) || 0;
            maxTime = Math.max(maxTime, time);
            const value = vectorFromDataPoint(point);
            const interpolation = keyframe.interpolation === "bezier" ||
                keyframe.interpolation === "catmullrom" ? "catmullrom" : "linear";

            channels[keyframe.channel] ??= {};
            channels[keyframe.channel][String(Number(time.toFixed(5)))] =
                interpolation === "linear" ? value : {
                    lerp_mode: interpolation,
                    pre: value,
                    post: value
                };
        }

        if (Object.keys(channels).length)
            bones[group.name] = channels;
    }

    if (Object.keys(bones).length)
        output.bones = bones;

    const length = Math.max(Number(animation.length) || 0, maxTime);
    if (length > 0)
        output.animation_length = Number(length.toFixed(5));

    animationFile.animations[`animation.vixen.${animation.name}`] = output;
}

for (const outputPath of [geoPath, animationPath])
    mkdirSync(dirname(outputPath), { recursive: true });

writeFileSync(geoPath, JSON.stringify(geo, null, 2) + "\n");
writeFileSync(animationPath, JSON.stringify(animationFile, null, 2) + "\n");

console.log(`Generated ${geo["minecraft:geometry"][0].bones.length} bones, ${geo["minecraft:geometry"][0].bones.reduce((sum, bone) => sum + (bone.cubes?.length ?? 0), 0)} geo faces and ${Object.keys(animationFile.animations).length} animation clips.`);
