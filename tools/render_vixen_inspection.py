#!/usr/bin/env python3
"""Headless Vixen GeckoLib pose inspector. Renders actual exported GeoModel cubes and sampled animation poses."""
import json, math, os
from pathlib import Path
import numpy as np
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from mpl_toolkits.mplot3d.art3d import Poly3DCollection

ROOT=Path(__file__).resolve().parents[1]
ASSET=ROOT/"src/main/resources/assets/lumifox"
OUT=ROOT/"build/vixen-visual-inspection"
OUT.mkdir(parents=True,exist_ok=True)
geo=json.loads((ASSET/"geo/vixen.geo.json").read_text())["minecraft:geometry"][0]
anims=json.loads((ASSET/"animations/vixen.animation.json").read_text())["animations"]
bones={b["name"]:b for b in geo["bones"]}
def mat_translate(v): 
    m=np.eye(4); m[:3,3]=v; return m
def rot_xyz(deg):
    x,y,z=np.radians(deg); cx,sx=np.cos(x),np.sin(x); cy,sy=np.cos(y),np.sin(y); cz,sz=np.cos(z),np.sin(z)
    rx=np.array([[1,0,0],[0,cx,-sx],[0,sx,cx]])
    ry=np.array([[cy,0,sy],[0,1,0],[-sy,0,cy]])
    rz=np.array([[cz,-sz,0],[sz,cz,0],[0,0,1]])
    return rz@ry@rx
def transform(pivot,rot,pos):
    m=np.eye(4); m[:3,:3]=rot_xyz(rot)
    return mat_translate(np.array(pivot)+np.array(pos))@m@mat_translate(-np.array(pivot))
def sample_track(track,t):
    pairs=[]
    for ts,val in track.items():
        v=val if isinstance(val,list) else val.get("post",val.get("pre",[0,0,0]))
        pairs.append((float(ts),np.array(v,dtype=float)))
    pairs.sort(key=lambda p:p[0])
    if not pairs:return np.zeros(3)
    if t<=pairs[0][0]:return pairs[0][1]
    if t>=pairs[-1][0]:return pairs[-1][1]
    for (ta,a),(tb,b) in zip(pairs,pairs[1:]):
        if ta<=t<=tb:
            f=(t-ta)/(tb-ta) if tb!=ta else 0
            return a+(b-a)*f
    return pairs[-1][1]
def pose_for(anim,t):
    pose={}
    for bn,channels in anim.get("bones",{}).items():
        pose[bn]={ch:sample_track(track,t) for ch,track in channels.items()}
    return pose
def world_matrices(pose):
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
# Bedrock model coordinates: x horizontal, y vertical, z depth. Display as x,z,y for intuitive camera.
def cube_vertices(cube,world):
    o=np.array(cube["origin"],float); s=np.array(cube["size"],float)
    pts=np.array([[o[0]+dx*s[0],o[1]+dy*s[1],o[2]+dz*s[2],1] for dx,dy,dz in
      [(0,0,0),(1,0,0),(1,1,0),(0,1,0),(0,0,1),(1,0,1),(1,1,1),(0,1,1)]])
    if "rotation" in cube:
        pivot=np.array(cube.get("pivot",bones.get("_",{}).get("pivot",o+s/2)),float)
        r=np.eye(4);r[:3,:3]=rot_xyz(cube["rotation"])
        pts=(mat_translate(pivot)@r@mat_translate(-pivot)@pts.T).T
    pts=(world@pts.T).T[:,:3]
    # reorder coordinates to (x, depth, height)
    return pts[:,[0,2,1]]
faces_idx=[(0,1,2,3),(4,7,6,5),(0,4,5,1),(3,2,6,7),(0,3,7,4),(1,5,6,2)]
def render_frame(anim_name,anim,t,filename):
    pose=pose_for(anim,t); worlds=world_matrices(pose)
    fig=plt.figure(figsize=(5,5),facecolor="#101827"); ax=fig.add_subplot(111,projection="3d",facecolor="#101827")
    polys=[]
    for bn,b in bones.items():
        for cube in b.get("cubes",[]):
            v=cube_vertices(cube,worlds[bn])
            polys.extend([[v[i] for i in f] for f in faces_idx])
    collection=Poly3DCollection(polys,facecolors="#d96b43",edgecolors="#ffd0ad",linewidths=.35,alpha=1)
    ax.add_collection3d(collection)
    ax.set_xlim(-12,12); ax.set_ylim(-12,12); ax.set_zlim(0,42)
    ax.set_box_aspect((1,1,1.75)); ax.view_init(elev=12,azim=-55)
    ax.set_axis_off(); ax.set_title(f"{anim_name}\nt={t:.3f}s",color="white",fontsize=10,pad=0)
    fig.tight_layout(pad=0.1); fig.savefig(filename,dpi=130,facecolor=fig.get_facecolor()); plt.close(fig)
def main():
    report={"animations":{},"bone_count":len(bones),"cube_count":sum(len(b.get("cubes",[])) for b in bones.values())}
    # Sample every clip at 0, 25, 50, 75, 100 percent; zero-length clips use t=0.
    for full,a in anims.items():
        name=full.split(".")[-1]
        key_times=[float(ts) for channels in a.get("bones",{}).values() for track in channels.values() for ts in track.keys()]
        # Some original clips omit animation_length; infer it from their final keyframe.
        length=float(a.get("animation_length",max(key_times,default=0)) or max(key_times,default=0))
        times=[length*x for x in (0,.25,.5,.75,1)] if length>0 else [0]
        safe=name.replace("/","_")
        files=[]
        for i,t in enumerate(times):
            path=OUT/f"{safe}_{i}.png"; render_frame(name,a,t,path); files.append(path.name)
        report["animations"][name]={"length":length,"loop":a.get("loop"),"frames":files,
          "animated_bones":sorted(a.get("bones",{}).keys())}
    (OUT/"report.json").write_text(json.dumps(report,indent=2))
    # Contact sheets, one image per animation, for fast visual triage.
    for name,data in report["animations"].items():
        imgs=[plt.imread(OUT/f) for f in data["frames"]]
        fig,axs=plt.subplots(1,len(imgs),figsize=(3.0*len(imgs),3.3),facecolor="#101827")
        if len(imgs)==1:axs=[axs]
        for i,(ax,img) in enumerate(zip(axs,imgs)):
            ax.imshow(img);ax.axis("off");ax.set_title(f"{i*25 if len(imgs)>1 else 0}%",color="white")
        fig.suptitle(f"Vixen / {name}",color="white")
        fig.tight_layout();fig.savefig(OUT/f"{name}_strip.png",dpi=110,facecolor=fig.get_facecolor());plt.close(fig)
    print(f"Rendered {len(report['animations'])} animations; {report['bone_count']} bones; {report['cube_count']} cubes.")
if __name__=="__main__":main()
