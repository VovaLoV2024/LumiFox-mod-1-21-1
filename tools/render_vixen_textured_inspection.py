#!/usr/bin/env python3
"""Vixen visual inspector: textured multi-view renders and animation contact sheets.

The texture is read-only. Face colors are sampled from the original Rebecca atlas
using the per-face UV rectangles in vixen.geo.json. This is a diagnostic renderer,
not a replacement for Minecraft/GeckoLib's runtime renderer.
"""
import argparse, json, math
from pathlib import Path
import numpy as np
from PIL import Image
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from mpl_toolkits.mplot3d.art3d import Poly3DCollection

ROOT = Path(__file__).resolve().parents[1]
ASSET = ROOT / "src/main/resources/assets/lumifox"
OUT = ROOT / "build/vixen-visual-inspection"
FACE_NAMES = ["north", "south", "west", "east", "up", "down"]
FACE_INDEX = [(0,1,2,3),(4,7,6,5),(0,4,5,1),(3,2,6,7),(0,3,7,4),(1,5,6,2)]
VIEWS = {"front": (12,-90), "back": (12,90), "left": (12,0),
         "right": (12,180), "three_quarter": (15,-55), "top": (80,-55)}

def translation(v):
    m=np.eye(4); m[:3,3]=v; return m

def rotation_xyz(deg):
    x,y,z=np.radians(deg); cx,sx=np.cos(x),np.sin(x); cy,sy=np.cos(y),np.sin(y); cz,sz=np.cos(z)
    rx=np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
    ry=np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])
    rz=np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
    return rz@ry@rx

def transform(pivot, rot, pos):
    return translation(np.array(pivot)+np.array(pos)) @ np.block([[rotation_xyz(rot),np.zeros((3,1))],[np.zeros((1,3)),np.ones((1,1))]]) @ translation(-np.array(pivot))

def track_value(track,t):
    pairs=[]
    for ts,val in track.items():
        v=val if isinstance(val,list) else val.get("post",val.get("pre",[0,0,0]))
        pairs.append((float(ts),np.asarray(v,dtype=float)))
    pairs.sort(key=lambda x:x[0])
    if not pairs:return np.zeros(3)
    if t<=pairs[0][0]:return pairs[0][1]
    if t>=pairs[-1][0]:return pairs[-1][1]
    for (ta,a),(tb,b) in zip(pairs,pairs[1:]):
        if ta<=t<=tb:
            f=(t-ta)/(tb-ta) if tb!=ta else 0
            return a+(b-a)*f
    return pairs[-1][1]

def build_renderer():
    geo=json.loads((ASSET/"geo/vixen.geo.json").read_text())["minecraft:geometry"][0]
    animations=json.loads((ASSET/"animations/vixen.animation.json").read_text())["animations"]
    tex_path=ASSET/"textures/entity/vixen_rebecca.png"
    texture=np.asarray(Image.open(tex_path).convert("RGBA"))
    bones={b["name"]:b for b in geo["bones"]}
    tw,th=geo["description"]["texture_width"],geo["description"]["texture_height"]
    def face_color(cube,face):
        uv=cube.get("uv",{})
        if isinstance(uv,list):
            u,v=uv
            # Legacy box UV fallback: neutral sample only when face map is unavailable.
            return (0.82,0.42,0.25,1)
        item=uv.get(face)
        if not item:return (0.82,0.42,0.25,1)
        u,v=item.get("uv",[0,0]); du,dv=item.get("uv_size",[1,1])
        x0=max(0,min(texture.shape[1]-1,int(math.floor(min(u,u+du)))))
        x1=max(x0+1,min(texture.shape[1],int(math.ceil(max(u,u+du)))))
        y0=max(0,min(texture.shape[0]-1,int(math.floor(min(v,v+dv)))))
        y1=max(y0+1,min(texture.shape[0],int(math.ceil(max(v,v+dv)))))
        crop=texture[y0:y1,x0:x1]
        if crop.size==0:return (0.82,0.42,0.25,1)
        rgba=np.mean(crop.reshape(-1,4),axis=0)/255
        return tuple(rgba)
    def pose_matrices(pose):
        cache={}
        def get(name):
            if name in cache:return cache[name]
            b=bones[name]; p=pose.get(name,{})
            pivot=np.array(b.get("pivot",[0,0,0]),float)
            rot=np.array(b.get("rotation",[0,0,0]),float)+p.get("rotation",np.zeros(3))
            pos=p.get("position",np.zeros(3))
            local=transform(pivot,rot,pos)
            parent=b.get("parent")
            cache[name]=get(parent)@local if parent in bones else local
            return cache[name]
        for name in bones:get(name)
        return cache
    def render(pose,title,path,view):
        worlds=pose_matrices(pose)
        fig=plt.figure(figsize=(5,6),facecolor="#101827")
        ax=fig.add_subplot(111,projection="3d",facecolor="#101827")
        polys=[]; colors=[]
        for bn,b in bones.items():
            for cube in b.get("cubes",[]):
                o=np.array(cube["origin"],float); s=np.array(cube["size"],float)
                pts=np.array([[o[0]+dx*s[0],o[1]+dy*s[1],o[2]+dz*s[2],1] for dx,dy,dz in
                    [(0,0,0),(1,0,0),(1,1,0),(0,1,0),(0,0,1),(1,0,1),(1,1,1),(0,1,1)]])
                if "rotation" in cube:
                    pivot=np.array(cube.get("pivot",o+s/2),float)
                    r=rotation_xyz(cube["rotation"])
                    pts3=(translation(pivot)[:3,:3]@np.eye(3)) if False else None
                    pts[:,:3]=(pivot+(r@(pts[:,:3]-pivot).T).T)
                pts=(worlds[bn]@pts.T).T[:,:3][:,[0,2,1]]
                for fi,inds in enumerate(FACE_INDEX):
                    polys.append([pts[i] for i in inds])
                    colors.append(face_color(cube,FACE_NAMES[fi]))
        collection=Poly3DCollection(polys,facecolors=colors,edgecolors="#332b2b",linewidths=.28)
        ax.add_collection3d(collection)
        ax.set_xlim(-14,14); ax.set_ylim(-14,14); ax.set_zlim(-1,43)
        ax.set_box_aspect((1,1,1.65))
        elev,azim=VIEWS[view]; ax.view_init(elev=elev,azim=azim)
        ax.set_axis_off(); ax.set_title(title,color="white",fontsize=10,pad=2)
        fig.tight_layout(pad=0.1); fig.savefig(path,dpi=150,facecolor=fig.get_facecolor()); plt.close(fig)
    def pose_for(anim,t):
        pose={}
        for bn,channels in anim.get("bones",{}).items():
            pose[bn]={ch:track_value(track,t) for ch,track in channels.items()}
        return pose
    return geo,animations,bones,render,pose_for

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--animation",help="Render a single animation clip (default: all clips)")
    parser.add_argument("--samples",type=int,default=5,help="Number of evenly spaced animation samples")
    args=parser.parse_args()
    OUT.mkdir(parents=True,exist_ok=True)
    geo,animations,bones,render,pose_for=build_renderer()
    selected={k:v for k,v in animations.items() if not args.animation or k.split(".")[-1]==args.animation}
    if not selected:raise SystemExit(f"Animation not found: {args.animation}")
    report={"bone_count":len(bones),"cube_count":sum(len(b.get("cubes",[])) for b in bones.values()),"texture":"vixen_rebecca.png","animations":{}}
    # Neutral multi-angle set.
    neutral={}
    for view in VIEWS:
        p=OUT/f"model_{view}.png"; render(neutral,"Vixen / neutral / "+view,p,view)
    for full,anim in selected.items():
        name=full.split(".")[-1]
        key_times=[float(ts) for channels in anim.get("bones",{}).values() for track in channels.values() for ts in track.keys()]
        length=float(anim.get("animation_length",max(key_times,default=0)) or max(key_times,default=0))
        times=np.linspace(0,length,max(1,args.samples)) if length>0 else [0]
        frames=[]
        for i,t in enumerate(times):
            pose=pose_for(anim,float(t))
            for view in ("front","three_quarter","side" if "side" in VIEWS else "right"):
                p=OUT/f"{name}_{i}_{view}.png"
                render(pose,f"{name} / {t:.2f}s / {view}",p,view)
                frames.append(p.name)
        report["animations"][name]={"length":length,"frames":frames,"animated_bones":sorted(anim.get("bones",{}))}
    (OUT/"report.json").write_text(json.dumps(report,indent=2))
    print(f"Rendered {len(VIEWS)} model views and {len(selected)} animation clips.")
    print(f"Output: {OUT}")

if __name__=="__main__":main()
