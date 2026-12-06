#!/usr/bin/env python3
"""Pixel-accurate UV diagnostic renderer for the Vixen Bedrock/GeckoLib asset.

Uses a small CPU triangle rasterizer with a depth buffer and nearest-neighbour
texture lookup. It is an inspection aid, not a byte-for-byte GeckoLib renderer.
The source texture is read only.
"""
import argparse
import json
import math
from pathlib import Path

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
ASSET = ROOT / "src/main/resources/assets/lumifox"
GEO_FILE = ASSET / "geo/vixen.geo.json"
ANIM_FILE = ASSET / "animations/vixen.animation.json"
TEX_FILE = ASSET / "textures/entity/vixen_rebecca.png"
OUT = ROOT / "build/vixen-visual-inspection"
W, H = 480, 560
BG = np.array([18, 25, 39, 255], dtype=np.uint8)
VIEWS = {
    "front": (0.0, 0.0),
    "back": (180.0, 0.0),
    "left": (-90.0, 0.0),
    "right": (90.0, 0.0),
    "three_quarter": (-35.0, 12.0),
    "top": (-35.0, 78.0),
}
FACE_NAMES = ("north", "south", "west", "east", "up", "down")
# Cube corners: x/y/z bits, with y increasing upwards.
FACE_VERTS = {
    "north": (0, 3, 7, 4), "south": (1, 5, 6, 2),
    "west": (0, 4, 5, 1), "east": (3, 2, 6, 7),
    "up": (4, 7, 6, 5), "down": (0, 1, 2, 3),
}

def mat_translate(v):
    m = np.eye(4); m[:3, 3] = np.asarray(v, dtype=float); return m

def mat_scale(v):
    m = np.eye(4); m[0,0], m[1,1], m[2,2] = [float(x) for x in v]; return m

def mat_rotate(deg):
    x, y, z = np.radians(np.asarray(deg, dtype=float))
    cx,sx,cy,sy,cz,sz = np.cos(x),np.sin(x),np.cos(y),np.sin(y),np.cos(z),np.sin(z)
    rx=np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
    ry=np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])
    rz=np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
    m=np.eye(4); m[:3,:3]=rz@ry@rx; return m

def bone_local(b, pose):
    pivot=np.array(b.get("pivot",[0,0,0]),float)
    p=pose.get(b["name"],{})
    pos=np.array(p.get("position",[0,0,0]),float)
    rot=np.array(b.get("rotation",[0,0,0]),float)+np.array(p.get("rotation",[0,0,0]),float)
    scale=np.array(p.get("scale",[1,1,1]),float)
    return mat_translate(pivot+pos) @ mat_rotate(rot) @ mat_scale(scale) @ mat_translate(-pivot)

def safe_vec(value, fallback):
    if isinstance(value, dict):
        value=value.get("post", value.get("pre", fallback))
    if isinstance(value, str):
        return np.asarray(fallback, dtype=float), "molang"
    try:
        a=np.asarray(value,dtype=float)
        if a.shape == (3,) and np.all(np.isfinite(a)): return a, None
    except (TypeError, ValueError):
        pass
    return np.asarray(fallback,dtype=float), "unsupported"

def key_value(v, fallback):
    if isinstance(v, dict):
        return safe_vec(v.get("post",v.get("pre",fallback)),fallback)
    return safe_vec(v,fallback)

def sample_track(track, t, fallback):
    pairs=[]
    for stamp, raw in track.items():
        try: ts=float(stamp)
        except (TypeError,ValueError): continue
        val, warning=key_value(raw,fallback)
        if warning: continue
        pairs.append((ts,val))
    pairs.sort(key=lambda x:x[0])
    if not pairs: return np.asarray(fallback,dtype=float), "no_numeric_keyframes"
    if t<=pairs[0][0]: return pairs[0][1], None
    if t>=pairs[-1][0]: return pairs[-1][1], None
    for (ta,a),(tb,b) in zip(pairs,pairs[1:]):
        if ta<=t<=tb:
            f=(t-ta)/(tb-ta) if tb>ta else 0.0
            return a+(b-a)*f, None
    return pairs[-1][1], None

def sample_pose(anim, t, warnings):
    pose={}
    for bone, channels in anim.get("bones",{}).items():
        pose[bone]={}
        for channel, track in channels.items():
            fallback=[1,1,1] if channel=="scale" else [0,0,0]
            val, warning=sample_track(track,t,fallback)
            pose[bone][channel]=val
            if warning: warnings.add(f"{bone}.{channel}:{warning}")
    return pose

def hierarchy_matrices(bones, pose):
    by_name={b["name"]:b for b in bones}
    cache={}
    def get(name, stack=()):
        if name in cache: return cache[name]
        if name in stack: raise ValueError("Bone parent cycle: "+" -> ".join(stack+(name,)))
        b=by_name[name]
        local=bone_local(b,pose)
        parent=b.get("parent")
        cache[name]=get(parent,stack+(name,))@local if parent in by_name else local
        return cache[name]
    for name in by_name: get(name)
    return cache

def cube_vertices(cube):
    o=np.asarray(cube["origin"],float); s=np.asarray(cube["size"],float)
    return np.array([[o[0]+x*s[0],o[1]+y*s[1],o[2]+z*s[2],1.0]
        for x,y,z in [(0,0,0),(1,0,0),(1,1,0),(0,1,0),
                      (0,0,1),(1,0,1),(1,1,1),(0,1,1)]])

def camera_basis(yaw, pitch):
    ya,pi=np.radians(yaw),np.radians(pitch)
    direction=np.array([math.sin(ya)*math.cos(pi), math.sin(pi),
                        -math.cos(ya)*math.cos(pi)])
    direction/=np.linalg.norm(direction)
    right=np.cross(direction,np.array([0.,1.,0.]))
    if np.linalg.norm(right)<1e-6: right=np.array([1.,0.,0.])
    right/=np.linalg.norm(right)
    up=np.cross(right,direction); up/=np.linalg.norm(up)
    return direction,right,up

def project(points, yaw, pitch, target, scale):
    direction,right,up=camera_basis(yaw,pitch)
    rel=points-np.asarray(target,float)
    sx=(rel@right)*scale+W/2
    sy=H/2-(rel@up)*scale
    depth=rel@direction
    return np.stack([sx,sy,depth],axis=1)

def uv_for_face(cube, face, corner_index, tw, th):
    entry=cube.get("uv",{})
    if isinstance(entry,list) or face not in entry:
        return None
    uv=entry[face].get("uv",[0,0]); size=entry[face].get("uv_size",[1,1])
    # Keep signed uv_size: negative dimensions intentionally mirror a face.
    corners=((0,0),(1,0),(1,1),(0,1))
    a,b=corners[corner_index]
    u=float(uv[0])+float(size[0])*a
    v=float(uv[1])+float(size[1])*b
    return np.array([u/tw, 1.0-v/th],dtype=float)

def raster_triangle(canvas, zbuf, tri, uvs, texture):
    h,w=canvas.shape[:2]
    p=tri[:,:2]
    minx=max(0,int(math.floor(np.min(p[:,0])))); maxx=min(w-1,int(math.ceil(np.max(p[:,0]))))
    miny=max(0,int(math.floor(np.min(p[:,1])))); maxy=min(h-1,int(math.ceil(np.max(p[:,1]))))
    if minx>maxx or miny>maxy: return
    a,b,c=p
    denom=(b[1]-c[1])*(a[0]-c[0])+(c[0]-b[0])*(a[1]-c[1])
    if abs(denom)<1e-9: return
    xs=np.arange(minx,maxx+1); ys=np.arange(miny,maxy+1)
    xx,yy=np.meshgrid(xs+0.5,ys+0.5)
    wa=((b[1]-c[1])*(xx-c[0])+(c[0]-b[0])*(yy-c[1]))/denom
    wb=((c[1]-a[1])*(xx-c[0])+(a[0]-c[0])*(yy-c[1]))/denom
    wc=1.0-wa-wb
    inside=(wa>=-1e-6)&(wb>=-1e-6)&(wc>=-1e-6)
    if not np.any(inside): return
    depths=wa*tri[0,2]+wb*tri[1,2]+wc*tri[2,2]
    region=zbuf[miny:maxy+1,minx:maxx+1]
    visible=inside&(depths>region)
    if not np.any(visible): return
    tuv=(wa[...,None]*uvs[0]+wb[...,None]*uvs[1]+wc[...,None]*uvs[2])
    tx=np.clip(np.floor(tuv[...,0]*texture.shape[1]).astype(int),0,texture.shape[1]-1)
    ty=np.clip(np.floor((1.0-tuv[...,1])*texture.shape[0]).astype(int),0,texture.shape[0]-1)
    pixels=texture[ty,tx]
    visible &= pixels[...,3]>0
    region[visible]=depths[visible]
    canvas_region=canvas[miny:maxy+1,minx:maxx+1]
    # Composite the original RGBA texel over the background instead of
    # averaging transparent pixels or leaving partially transparent output.
    alpha=pixels[...,3:4].astype(np.float32)/255.0
    blended=(pixels[...,:3].astype(np.float32)*alpha
             +canvas_region[...,:3].astype(np.float32)*(1.0-alpha))
    canvas_region[visible,:3]=np.clip(blended[visible],0,255).astype(np.uint8)
    canvas_region[visible,3]=255

def render_model(geo, texture, pose, view, title, labels=True):
    bones=geo["bones"]; mats=hierarchy_matrices(bones,pose)
    all_points=[]
    for b in bones:
        for c in b.get("cubes",[]):
            pts=cube_vertices(c)
            if "rotation" in c:
                pivot=np.asarray(c.get("pivot",np.asarray(c["origin"])+np.asarray(c["size"])/2),float)
                r=mat_translate(pivot)@mat_rotate(c["rotation"])@mat_translate(-pivot)
                pts=(r@pts.T).T
            pts=(mats[b["name"]]@pts.T).T[:,:3]
            all_points.extend(pts)
    if not all_points: all_points=[[0,0,0]]
    points=np.asarray(all_points)
    target=(points.min(axis=0)+points.max(axis=0))/2
    direction,right,up=camera_basis(*view)
    projected_extent=max(np.ptp(points@right),np.ptp(points@up),1)
    scale=min((W-70)/projected_extent,(H-90)/projected_extent)
    canvas=np.zeros((H,W,4),dtype=np.uint8); canvas[:]=BG
    zbuf=np.full((H,W),-np.inf,dtype=np.float32)
    tw,th=geo["description"]["texture_width"],geo["description"]["texture_height"]
    for b in bones:
        for cube in b.get("cubes",[]):
            pts=cube_vertices(cube)
            if "rotation" in cube:
                pivot=np.asarray(cube.get("pivot",np.asarray(cube["origin"])+np.asarray(cube["size"])/2),float)
                pts=(mat_translate(pivot)@mat_rotate(cube["rotation"])@mat_translate(-pivot)@pts.T).T
            pts=(mats[b["name"]]@pts.T).T[:,:3]
            screen=project(pts,*view,target,scale)
            for face,indices in FACE_VERTS.items():
                face_uv=[uv_for_face(cube,face,i,tw,th) for i in range(4)]
                if any(u is None for u in face_uv): continue
                # Split each quad along a stable diagonal. UVs follow the same corners.
                for tri_ids in ((0,1,2),(0,2,3)):
                    ids=[indices[i] for i in tri_ids]
                    raster_triangle(canvas,zbuf,screen[ids],np.asarray([face_uv[i] for i in tri_ids]),texture)
    image=Image.fromarray(canvas,"RGBA")
    draw=ImageDraw.Draw(image)
    if labels:
        # Draw pivot markers and bone names in projected screen coordinates.
        for b in bones:
            pivot=np.array([*b.get("pivot",[0,0,0]),1.0])
            world=(mats[b["name"]]@pivot)[:3]
            q=project(np.asarray([world]),*view,target,scale)[0]
            x,y=int(q[0]),int(q[1])
            if -5<x<W+5 and -5<y<H+5:
                is_helper=b["name"].lower() in ("actual","target")
                color=(255,75,75,255) if is_helper else (90,210,255,255)
                r=5 if is_helper else 3
                draw.ellipse((x-r,y-r,x+r,y+r),fill=color)
                draw.text((x+6,y-8),b["name"],fill=color)
    draw.rectangle((0,0,W,28),fill=(8,13,24,235))
    draw.text((10,8),title,fill=(245,247,255,255))
    return image

def contact_sheet(images, columns, cell=(W,H), padding=12, title=None):
    rows=math.ceil(len(images)/columns)
    head=32 if title else 0
    sheet=Image.new("RGBA",(columns*cell[0]+(columns+1)*padding,
        rows*cell[1]+(rows+1)*padding+head),(10,15,25,255))
    d=ImageDraw.Draw(sheet)
    if title: d.text((padding,8),title,fill="white")
    for i,img in enumerate(images):
        x=padding+(i%columns)*(cell[0]+padding)
        y=padding+head+(i//columns)*(cell[1]+padding)
        sheet.alpha_composite(img.convert("RGBA"),(x,y))
    return sheet

def main():
    ap=argparse.ArgumentParser()
    ap.add_argument("--samples",type=int,default=5)
    ap.add_argument("--animation",help="Optional animation name suffix")
    args=ap.parse_args()
    OUT.mkdir(parents=True,exist_ok=True)
    geo_doc=json.loads(GEO_FILE.read_text(encoding="utf-8"))
    geo=geo_doc["minecraft:geometry"][0]
    animations=json.loads(ANIM_FILE.read_text(encoding="utf-8"))["animations"]
    texture=Image.open(TEX_FILE).convert("RGBA")
    tex=np.asarray(texture)
    warnings=set()
    report={"renderer":"cpu_uv_zbuffer_nearest","texture":"vixen_rebecca.png",
        "texture_size":list(texture.size),"bone_count":len(geo["bones"]),
        "cube_count":sum(len(b.get("cubes",[])) for b in geo["bones"]),
        "notes":["CPU rasterizer with per-pixel UV sampling, alpha test and depth buffer.",
                 "Animation interpolation is linear between numeric post/pre values; Molang expressions are skipped and listed in warnings.",
                 "Bedrock-to-GeckoLib runtime parity is diagnostic, not guaranteed."],
        "animations":{},"warnings":[]}
    neutral={}
    model_imgs=[]
    for name,angles in VIEWS.items():
        img=render_model(geo,tex,neutral,angles,"Vixen / neutral / "+name)
        model_imgs.append(img)
    contact_sheet(model_imgs,3,title="Vixen — six orthographic inspection views").save(OUT/"model_contact_sheet.png")
    selected={k:v for k,v in animations.items() if not args.animation or k.split(".")[-1]==args.animation}
    if not selected: raise SystemExit("No animation matched --animation="+args.animation)
    for full,anim in selected.items():
        name=full.split(".")[-1]
        times_seen=[]
        for channels in anim.get("bones",{}).values():
            for track in channels.values():
                for ts in track:
                    try: times_seen.append(float(ts))
                    except (TypeError,ValueError): pass
        length=float(anim.get("animation_length",max(times_seen,default=0)) or max(times_seen,default=0))
        count=max(1,args.samples)
        times=np.linspace(0,length,count) if length>0 else [0.0]
        frames=[]
        for i,t in enumerate(times):
            pose=sample_pose(anim,float(t),warnings)
            frames.append(render_model(geo,tex,pose,VIEWS["three_quarter"],
                f"{name} / {t:.2f}s"))
        cols=min(3,len(frames))
        contact_sheet(frames,cols,title=f"Animation: {name}  |  {length:.2f}s").save(OUT/f"animation_{name}.png")
        report["animations"][name]={"length":length,"sample_times":[float(t) for t in times],
            "animated_bones":sorted(anim.get("bones",{}))}
    report["warnings"]=sorted(warnings)
    (OUT/"report.json").write_text(json.dumps(report,indent=2),encoding="utf-8")
    print(f"Rendered model contact sheet and {len(selected)} animation contact sheets.")
    print(f"Output directory: {OUT}")

if __name__=="__main__":
    main()
