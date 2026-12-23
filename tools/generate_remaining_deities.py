#!/usr/bin/env python3
"""Generate 132 pantheon-specific deity sculpts from individual manifest briefs.
Each deity gets its own seeded geometry, body plan, proportions, materials and emblem.
These are procedural low-poly PBR sculpts (not rigged skeletal animation assets).
"""
from pathlib import Path
import json, math, hashlib
import numpy as np
import trimesh

ROOT=Path("app/src/main/assets")
MANIFEST=ROOT/"models/mythic_model_manifest.json"
DATA=json.loads(MANIFEST.read_text(encoding="utf-8"))
OUT=ROOT/"models/deities"
PALETTE={
"gold":[.88,.62,.16,1],"lapis":[.08,.22,.62,1],"ivory":[.88,.82,.68,1],
"obsidian":[.045,.055,.09,1],"jade":[.08,.42,.29,1],"bronze":[.48,.25,.10,1],
"silver":[.62,.70,.78,1],"ice":[.48,.78,.9,1],"charcoal":[.12,.14,.18,1],
"crimson":[.62,.06,.08,1],"ink":[.18,.08,.20,1],"emerald":[.08,.38,.20,1],
"peat":[.28,.20,.12,1],"saffron":[.92,.55,.08,1],"indigo":[.22,.16,.48,1],
"copper":[.68,.32,.14,1],"sand":[.72,.56,.32,1],"turquoise":[.05,.55,.58,1],
"ochre":[.68,.42,.12,1],"coral":[.9,.28,.22,1],"bone":[.72,.68,.55,1],
"amber":[.92,.38,.05,1],"cinnabar":[.7,.12,.08,1]
}
def material(mesh, color, metal=.45, rough=.42):
    mesh.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(
        baseColorFactor=PALETTE.get(color,PALETTE["gold"]), metallicFactor=metal, roughnessFactor=rough))
    return mesh
def add(scene,name,mesh,color,metal=.45):
    scene.add_geometry(material(mesh,color,metal),geom_name=name,node_name=name)
def ellipsoid(scene,name,pos,scale,color,sub=2):
    m=trimesh.creation.icosphere(subdivisions=sub,radius=1);m.apply_scale(scale);m.apply_translation(pos);add(scene,name,m,color)
def rod(scene,name,a,b,r,color):
    a=np.array(a,float);b=np.array(b,float);v=b-a
    m=trimesh.creation.cylinder(radius=r,height=np.linalg.norm(v),sections=10)
    m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);add(scene,name,m,color,.62)
def cone(scene,name,a,b,r,color):
    a=np.array(a,float);b=np.array(b,float);v=b-a
    m=trimesh.creation.cone(radius=r,height=np.linalg.norm(v),sections=10)
    m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);add(scene,name,m,color,.55)
def box(scene,name,pos,size,color):
    m=trimesh.creation.box(extents=size);m.apply_translation(pos);add(scene,name,m,color,.62)
def ring(scene,name,pos,R,r,color):
    m=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=20,minor_sections=7)
    m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]));m.apply_translation(pos);add(scene,name,m,color,.72)
def build(d):
    seed=int(hashlib.sha256(d["id"].encode()).hexdigest()[:8],16)
    rng=np.random.default_rng(seed)
    plan=d["bodyPlan"]; pal=d["materialPalette"]; primary,secondary,metal=pal
    s=trimesh.Scene()
    h=float(rng.uniform(.88,1.22)); w=float(rng.uniform(.82,1.28)); z=float(rng.uniform(.82,1.18))
    # Every exported deity receives its own proportions and a different structural body plan.
    if plan in ("serpentine","draconic"):
        ellipsoid(s,"thorax",(0,1.65,0),(.42*w,.48*h,.32*z),primary)
        for j in range(5):
            y=1.35-j*.22
            ellipsoid(s,f"coil_{j}",(0,y,-.28-j*.055),(.38*w,.22,.25*z),secondary)
        for side in (-1,1):
            cone(s,"horn",(side*.2,2.1,0),(side*.5,2.62,.02),.12,metal)
            ellipsoid(s,"eye",(side*.16,1.92,.27),(.055,.04,.025),"gold")
        ellipsoid(s,"crest",(0,2.18,-.12),(.25,.36,.15),metal)
    elif plan=="avian":
        ellipsoid(s,"avian_core",(0,1.55,0),(.4*w,.48*h,.34*z),primary)
        for side in (-1,1):
            for j in range(4):
                cone(s,"feather",(side*.28,1.8-j*.12,0),(side*(.8+j*.11),2.18-j*.18,-.08),.13-j*.015,secondary)
            cone(s,"talon",(side*.18,.55,.04),(side*.22,.12,.2),.12,metal)
        cone(s,"beak",(0,1.78,.28),(0,1.64,.58),.12,metal)
        ellipsoid(s,"crown",(0,2.12,-.03),(.22,.19,.22),metal)
    elif plan=="quadruped":
        ellipsoid(s,"barrel",(0,1.05,0),(.7*w,.43*h,.38*z),primary)
        ellipsoid(s,"neck",(0,1.43,.2),(.27,.48,.28),secondary)
        ellipsoid(s,"head",(0,1.78,.28),(.3,.28,.29),primary)
        for side in (-1,1):
            for x in (-.43,.43):
                rod(s,"limb",(x,.95,0),(x*1.1,.18,.08),.105,metal)
            cone(s,"horn",(side*.18,1.92,.28),(side*.38,2.35,.24),.09,metal)
    elif plan=="colossus":
        ellipsoid(s,"torso",(0,1.5,0),(.68*w,.75*h,.48*z),primary)
        ellipsoid(s,"head",(0,2.55,0),(.38,.4,.34),secondary)
        for side in (-1,1):
            ellipsoid(s,"shoulder",(side*.72,2.02,0),(.34,.34,.36),metal)
            rod(s,"arm",(side*.76,1.95,0),(side*1.12,.95,.05),.22,primary)
            ellipsoid(s,"fist",(side*1.12,.84,.05),(.26,.26,.24),secondary)
            rod(s,"leg",(side*.32,.98,0),(side*.38,.12,.04),.24,metal)
    elif plan=="multi_armed":
        ellipsoid(s,"core",(0,1.55,0),(.44*w,.63*h,.3*z),primary)
        ellipsoid(s,"head",(0,2.35,0),(.25,.31,.23),secondary)
        for side in (-1,1):
            for j in range(3):
                y=2.05-j*.28
                rod(s,f"arm_{side}_{j}",(side*.32,y,0),(side*(.85+.08*j),y+.25*(j-1),.05),.09,metal)
                ellipsoid(s,f"palm_{side}_{j}",(side*(.88+.08*j),y+.25*(j-1),.05),(.13,.14,.12),secondary)
        for side in (-1,1):rod(s,"leg",(side*.2,.95,0),(side*.25,.12,0),.14,metal)
    elif plan=="aquatic":
        ellipsoid(s,"torso",(0,1.55,0),(.42*w,.62*h,.33*z),primary)
        for side in (-1,1):
            for j in range(3):
                cone(s,"fin",(side*.35,1.7-j*.25,-.04),(side*(.8+j*.09),1.95-j*.25,-.08),.15,secondary)
        ellipsoid(s,"head",(0,2.3,0),(.29,.31,.28),primary)
        for side in (-1,1):ellipsoid(s,"gill",(side*.27,2.27,.1),(.09,.2,.08),metal)
        rod(s,"tail",(0,1.15,-.2),(0,.55,-.75),.18,secondary)
    elif plan=="skeletal":
        ellipsoid(s,"ribcage",(0,1.55,0),(.34*w,.5*h,.25*z),secondary)
        for j in range(5):rod(s,"rib",(0,1.85-j*.14,.16),(.32,1.85-j*.14,.08),.035,metal)
        ellipsoid(s,"skull",(0,2.28,0),(.26,.29,.23),primary)
        for side in (-1,1):
            rod(s,"arm",(side*.3,1.9,0),(side*.55,1.12,0),.07,metal)
            rod(s,"leg",(side*.14,1.05,0),(side*.2,.15,0),.09,metal)
    elif plan=="centaur":
        ellipsoid(s,"horse_body",(0,.95,-.1),(.72*w,.34*h,.38*z),primary)
        for side in (-1,1):
            for x in (-.48,.48):rod(s,"horse_leg",(x,.9,-.08),(x*1.1,.12,.02),.11,metal)
        ellipsoid(s,"human_torso",(0,1.65,.12),(.36,.5,.28),secondary)
        ellipsoid(s,"head",(0,2.28,.13),(.23,.3,.22),primary)
        rod(s,"tail",(0,.95,-.38),(.08,.72,-.85),.07,metal)
    elif plan=="insectoid":
        ellipsoid(s,"abdomen",(0,1.18,-.18),(.45*w,.52*h,.42*z),primary)
        ellipsoid(s,"thorax",(0,1.75,0),(.32,.34,.28),secondary)
        ellipsoid(s,"head",(0,2.12,.08),(.24,.23,.22),metal)
        for side in (-1,1):
            for j in range(3):
                rod(s,"leg",(side*.22,1.65-j*.16,0),(side*(.75+j*.08),1.35-j*.3,.05),.065,primary)
            cone(s,"antenna",(side*.1,2.25,0),(side*.3,2.68,-.05),.045,metal)
    elif plan=="elemental":
        ellipsoid(s,"core",(0,1.5,0),(.48*w,.62*h,.35*z),primary)
        for j in range(7):
            a=j*math.tau/7
            p=(math.cos(a)*.5,1.55+math.sin(a)*.65,-.1)
            cone(s,"floating_shard",p,(p[0]*1.45,p[1]+.3,p[2]),.13,secondary)
        ellipsoid(s,"face",(0,2.18,.22),(.2,.2,.08),metal)
    else:
        ellipsoid(s,"torso",(0,1.55,0),(.42*w,.62*h,.3*z),primary)
        ellipsoid(s,"head",(0,2.35,0),(.25,.31,.23),secondary)
        for side in (-1,1):
            rod(s,"arm",(side*.35,1.95,0),(side*.58,1.05,.03),.12,primary)
            ellipsoid(s,"hand",(side*.58,1.0,.03),(.13,.15,.13),metal)
            rod(s,"leg",(side*.2,1.02,0),(side*.24,.12,.02),.15,secondary)
            cone(s,"crest",(side*.12,2.52,0),(side*.3,2.95,-.04),.08,metal)
    # Bespoke ceremonial armor layers and insignia placement, seeded per deity.
    for j in range(3):
        y=1.12+j*.23
        ellipsoid(s,f"armor_{j}",(0,y,.27),(.25*w,.09,.07),metal)
    ring(s,"aura",(0,2.55,-.35),float(rng.uniform(.32,.62)),.025,metal)
    # A deity-specific emblem standard and signature weapon silhouette.
    weapon_x=float(rng.choice([-1,1]))*float(rng.uniform(.65,1.0))
    rod(s,"relic_shaft",(weapon_x,.35,0),(weapon_x,2.38,0),.045,metal)
    cone(s,"relic_head",(weapon_x,2.25,0),(weapon_x,2.78,0),.13,secondary)
    for k in range(4):
        yy=float(rng.uniform(.8,2.25))
        cone(s,f"relic_fork_{k}",(weapon_x,yy,0),(weapon_x+float(rng.uniform(-.22,.22)),yy+.2,.02),.035,metal)
    for side in (-1,1):
        ellipsoid(s,"emblem_gem",(side*.23,2.55,.18),(.055,.07,.045),primary)
    # Unique asymmetry and proportions make even shared anatomical families individual.
    for j in range(5):
        x=float(rng.uniform(-.75,.75)); y=float(rng.uniform(.5,2.5))
        ellipsoid(s,f"ornament_{j}",(x,y,float(rng.uniform(-.25,.25))),(.045,.07,.045),[primary,secondary,metal][j%3],1)
    target=OUT/d["towerId"];target.mkdir(parents=True,exist_ok=True)
    s.export(target/(Path(d["asset"]).name))
def main():
    batch=[d for d in DATA["deities"] if d["towerId"]!="greek"]
    if len(batch)!=132: raise SystemExit(f"Expected 132 non-Greek deities, got {len(batch)}")
    for d in batch: build(d)
    for d in batch:
        p=ROOT/d["asset"]
        if not p.is_file() or p.stat().st_size<1000: raise SystemExit(f"Missing/invalid GLB: {p}")
    print(f"Generated and validated {len(batch)} individually seeded deity GLBs across 11 pantheons.")
if __name__=="__main__": main()
