#!/usr/bin/env python3
"""Twelve bespoke Slavic deity sculpts with distinct anatomy and mythic symbols."""
from pathlib import Path
import math
import numpy as np
import trimesh

OUT = Path("app/src/main/assets/models/deities/slavic")
OUT.mkdir(parents=True, exist_ok=True)
for old in OUT.glob("*.glb"):
    old.unlink()

PALETTE = {
    "iron":[.12,.16,.19,1], "silver":[.72,.79,.82,1], "gold":[.88,.62,.16,1],
    "wood":[.27,.13,.055,1], "bark":[.12,.22,.11,1], "red":[.55,.035,.025,1],
    "ice":[.48,.78,.9,1], "bone":[.82,.77,.62,1], "shadow":[.025,.018,.045,1],
    "flame":[.98,.24,.025,1], "earth":[.34,.22,.1,1], "blue":[.035,.18,.32,1],
    "white":[.9,.9,.82,1], "green":[.12,.36,.18,1]
}
def mat(mesh, color, metal=.35):
    mesh.visual = trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(
        baseColorFactor=PALETTE[color], metallicFactor=metal, roughnessFactor=.43))
def put(scene, name, mesh, color, metal=.35):
    mat(mesh,color,metal); scene.add_geometry(mesh,geom_name=name,node_name=name)
def ball(s,n,p,scale,c):
    m=trimesh.creation.icosphere(subdivisions=2);m.apply_scale(scale);m.apply_translation(p);put(s,n,m,c)
def rod(s,n,a,b,r,c):
    a=np.array(a,float);b=np.array(b,float);v=b-a
    m=trimesh.creation.cylinder(radius=r,height=np.linalg.norm(v),sections=12)
    m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);put(s,n,m,c,.6)
def cone(s,n,a,b,r,c):
    a=np.array(a,float);b=np.array(b,float);v=b-a
    m=trimesh.creation.cone(radius=r,height=np.linalg.norm(v),sections=12)
    m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);put(s,n,m,c,.55)
def ring(s,n,p,R,r,c):
    m=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=24,minor_sections=8)
    m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]));m.apply_translation(p);put(s,n,m,c,.7)
def box(s,n,p,scale,c):
    m=trimesh.creation.box(extents=scale);m.apply_translation(p);put(s,n,m,c,.55)
def humanoid(s,skin="bone",torso="iron",head_y=2.48):
    ball(s,"torso",(0,1.65,0),(.4,.58,.25),torso);ball(s,"head",(0,head_y,0),(.25,.3,.23),skin)
    for x in (-1,1):
        rod(s,"arm",(x*.32,2,0),(x*.62,1.18,.03),.12,skin)
        rod(s,"leg",(x*.18,1.1,0),(x*.24,.12,0),.14,torso)
def base(s,c="iron"):
    ring(s,"carved_stone_plinth",(0,.04,0),.68,.045,c)
def save(s,name):
    p=OUT/(name+".glb");s.export(p)
    if not p.is_file() or p.stat().st_size<2500: raise RuntimeError("Invalid Slavic GLB: "+name)

def perun():
    s=trimesh.Scene();humanoid(s,"bone","iron")
    # Storm lord: antlered thunder crown, double-headed axe and lightning forks.
    for side in (-1,1):
        cone(s,"storm_antler",(side*.13,2.68,0),(side*.42,3.18,0),.09,"gold")
        for j in range(2):cone(s,"antler_branch",(side*.32,2.95+j*.1,0),(side*(.62+j*.08),3.12+j*.12,0),.045,"gold")
    rod(s,"oak_haft",(.85,.2,0),(.85,2.45,0),.065,"wood")
    for z in (-.12,.12):box(s,"axe_blade",(1.0,2.25,z),(.36,.34,.1),"silver")
    for side in (-1,1):
        cone(s,"lightning_bolt",(side*.55,2.4,.15),(side*.85,1.7,.15),.08,"flame")
    ring(s,"thunder_halo",(0,2.7,-.3),.72,.05,"gold");base(s);save(s,"perun")
def veles():
    s=trimesh.Scene()
    # Chthonic horned serpent-bull: no human legs, long coiled body and bull skull.
    for j in range(8):
        a=j*.48;ball(s,"serpent_coil",(0.42*math.sin(a),1.25-j*.1,-.2-j*.08),(.38,.22,.26),"earth")
    ball(s,"bull_neck",(0,1.9,.12),(.42,.48,.35),"wood");ball(s,"bull_skull",(0,2.32,.22),(.38,.3,.32),"bone")
    for side in (-1,1):
        cone(s,"curved_bull_horn",(side*.22,2.48,.2),(side*.62,2.95,.1),.13,"gold")
        cone(s,"lower_tusk",(side*.18,2.2,.43),(side*.25,1.95,.55),.07,"white")
    ball(s,"underworld_eye",(0,2.35,.49),(.1,.08,.04),"green")
    base(s,"earth");save(s,"veles")
def mokosh():
    s=trimesh.Scene();humanoid(s,"bone","earth")
    # Earth mother with enormous woven mantle and spindle-wheel.
    for side in (-1,1):
        cone(s,"woven_shawl",(side*.25,2.0,0),(side*.85,.65,-.08),.3,"red")
        for j in range(5):rod(s,"woven_thread",(side*(.35+j*.05),1.95, .18),(side*(.75+j*.04),.72,.18),.018,"gold")
    ring(s,"loom_wheel",(0,1.6,.38),.62,.06,"gold")
    rod(s,"spindle",(0,.5,.5),(0,2.8,.5),.035,"wood")
    for y in (.9,1.2,1.5,1.8,2.1):rod(s,"spindle_thread",(-.28,y,.5),(.28,y,.5),.012,"white")
    ring(s,"grain_crown",(0,2.8,-.25),.48,.055,"green");base(s,"earth");save(s,"mokosh")
def svarog():
    s=trimesh.Scene()
    # Forge giant: broad hunched shoulders, furnace chest, hammer and anvil.
    ball(s,"smith_barrel",(0,1.55,0),(.72,.72,.48),"iron")
    ball(s,"furnace_core",(0,1.65,.43),(.34,.38,.16),"flame")
    ball(s,"iron_brow",(0,2.42,0),(.38,.32,.3),"iron")
    for side in (-1,1):
        rod(s,"massive_arm",(side*.52,1.95,0),(side*.92,1.05,.05),.24,"iron")
        ball(s,"fist",(side*.92,.95,.05),(.22,.2,.2),"silver")
        rod(s,"short_iron_leg",(side*.32,.98,0),(side*.38,.12,0),.25,"iron")
    box(s,"anvil_block",(.9,.35,0),(.72,.35,.48),"silver")
    rod(s,"hammer_handle",(-.95,.35,0),(-.95,2.3,0),.08,"wood")
    box(s,"hammer_head",(-.95,2.35,0),(.55,.32,.42),"silver")
    for i in range(7):
        a=math.tau*i/7;cone(s,"forge_flame",(0,1.7,.4),( .45*math.cos(a),2.0+.45*math.sin(a),.4),.06,"flame")
    base(s);save(s,"svarog")
def dazhbog():
    s=trimesh.Scene();humanoid(s,"gold","red")
    # Solar charioteer enclosed by a great radial sun disk.
    ring(s,"solar_disc",(0,2.0,-.35),1.05,.12,"gold")
    for i in range(16):
        a=math.tau*i/16
        cone(s,"sun_ray",(.98*math.cos(a),2+.98*math.sin(a),-.35),(1.38*math.cos(a),2+1.38*math.sin(a),-.35),.075,"flame")
    ball(s,"sun_heart",(0,2.0,-.3),(.48,.48,.16),"gold")
    rod(s,"solar_scepter",(.8,.25,0),(.8,2.8,0),.05,"gold")
    base(s,"red");save(s,"dazhbog")
def stribog():
    s=trimesh.Scene()
    # Wind spirit: elongated floating body, no legs, multiple spiral streamers.
    ball(s,"wind_core",(0,1.7,0),(.27,.58,.22),"blue")
    ball(s,"wind_mask",(0,2.42,.02),(.24,.25,.2),"silver")
    for side in (-1,1):
        for j in range(4):
            cone(s,"wind_ribbon",(side*.12,2.15-j*.25,0),(side*(.75+j*.16),2.75-j*.45,-.12),.09-j*.012,"white")
        ring(s,"air_vortex",(side*.45,1.45,-.15),.42,.045,"silver")
    for y in (.65,1.0,1.35):
        ring(s,"lower_wind_coil",(0,y,-.15),.34+(1.35-y)*.25,.04,"blue")
    base(s,"blue");save(s,"stribog")
def morana():
    s=trimesh.Scene()
    # Winter death queen: skeletal ice revenant, ragged cloak and frost scythe.
    ball(s,"frozen_ribcage",(0,1.55,0),(.32,.55,.2),"ice")
    for side in (-1,1):
        rod(s,"exposed_leg",(side*.16,1.05,0),(side*.22,.12,0),.075,"bone")
        for j in range(4):cone(s,"tattered_ice_cloak",(side*.2,2.0-j*.25,-.05),(side*(.72+j*.1),1.95-j*.32,-.1),.13,"blue")
    ball(s,"death_mask",(0,2.38,.05),(.28,.34,.22),"bone")
    for side in (-1,1):cone(s,"ice_crown_spike",(side*.12,2.62,0),(side*.28,3.08,-.05),.07,"ice")
    rod(s,"scythe_staff",(.82,.1,0),(.82,2.8,0),.055,"wood")
    for j in range(5):cone(s,"scythe_blade",(.82,2.65-j*.07,0),(1.25+j*.06,2.95-j*.13,0),.07,"ice")
    base(s,"ice");save(s,"morana")
def lada():
    s=trimesh.Scene();humanoid(s,"white","green")
    # Spring goddess with blossoming branch antlers and petal mantle.
    for side in (-1,1):
        rod(s,"flowering_branch",(side*.1,2.65,0),(side*.48,3.05,0),.045,"wood")
        for j in range(3):
            ball(s,"blossom",(side*(.3+j*.08),2.85+j*.1,.05),(.13,.13,.08),"red")
        cone(s,"petal_sash",(side*.25,1.9,0),(side*.75,1.2,.02),.18,"white")
    for i in range(8):
        a=math.tau*i/8;ball(s,"flower_circlet",(.42*math.cos(a),2.72,.1),(.1,.12,.08),"gold")
    ring(s,"spring_halo",(0,2.7,-.3),.62,.04,"green");base(s,"green");save(s,"lada")
def jarilo():
    s=trimesh.Scene()
    # Vernal horse-warrior: equine quadruped with youthful rider torso and grain spear.
    ball(s,"horse_barrel",(0,.95,-.05),(.72,.38,.38),"white")
    ball(s,"horse_neck",(0,1.35,.18),(.25,.48,.25),"white")
    ball(s,"horse_head",(0,1.78,.24),(.22,.25,.2),"white")
    for x in (-.48,.48):
        for z in (-.22,.22):rod(s,"horse_leg",(x,.95,z),(x*1.12,.12,z),.085,"green")
    ball(s,"young_warrior_torso",(0,2.02,-.05),(.3,.4,.22),"green")
    ball(s,"young_warrior_head",(0,2.48,0),(.23,.27,.2),"bone")
    for side in (-1,1):cone(s,"grain_antler",(side*.12,2.65,0),(side*.4,3.05,0),.055,"gold")
    rod(s,"grain_spear",(.82,.15,0),(.82,2.8,0),.045,"wood")
    for j in range(5):cone(s,"wheat_awns",(.82,2.4+j*.07,0),(.98,2.55+j*.07,0),.035,"gold")
    base(s,"green");save(s,"jarilo")
def triglav():
    s=trimesh.Scene();humanoid(s,"bone","iron")
    # Three-faced guardian: three separate heads looking in different directions.
    for i,angle in enumerate((0,2*math.pi/3,4*math.pi/3)):
        x=.32*math.sin(angle);z=.32*math.cos(angle)
        ball(s,"distinct_face_"+str(i),(x,2.48,z),(.22,.27,.2),"bone")
        ball(s,"face_eye_"+str(i),(x,2.5,z+.18),(.045,.04,.025),"gold")
    ring(s,"three_worlds_crown",(0,2.86,-.1),.72,.07,"silver")
    for i in range(3):
        a=math.tau*i/3;cone(s,"world_spike",(.5*math.cos(a),2.7,.5*math.sin(a)),(.8*math.cos(a),3.25,.8*math.sin(a)),.06,"iron")
    base(s);save(s,"triglav")
def chernobog():
    s=trimesh.Scene()
    # Black god as a towering skeletal raven: wings, talons and beaked skull.
    ball(s,"raven_sternum",(0,1.55,0),(.38,.62,.25),"shadow")
    ball(s,"raven_skull",(0,2.35,.08),(.32,.3,.28),"bone")
    cone(s," hooked_beak",(0,2.28,.3),(0,1.98,.55),.16,"iron")
    for side in (-1,1):
        for j in range(6):
            cone(s,"black_wing_feather",(side*.25,2.0-j*.12,0),(side*(.85+j*.12),2.85-j*.25,-.05),.12,"shadow")
        rod(s,"bird_talon",(side*.2,1.0,0),(side*.28,.35,.1),.09,"iron")
        for j in range(3):cone(s,"talon_claw",(side*.28,.35,.1),(side*(.4+j*.08),.1,.18),.045,"gold")
    ring(s,"eclipse_halo",(0,2.45,-.4),.85,.06,"shadow")
    base(s,"shadow");save(s,"chernobog")
def zorya():
    s=trimesh.Scene()
    # Dawn guardian: luminous winged celestial sentinel with twin star discs.
    humanoid(s,"white","gold")
    for side in (-1,1):
        for j in range(5):
            cone(s,"dawn_wing_feather",(side*.25,2.05-j*.12,-.05),(side*(.8+j*.1),2.75-j*.22,-.1),.11,"white")
        ring(s,"horizon_star",(side*.78,2.45,-.1),.25,.045,"flame")
    ring(s,"dawn_crown",(0,2.78,-.2),.62,.05,"gold")
    ball(s,"morning_star",(0,2.95,.1),(.14,.14,.12),"flame")
    base(s,"gold");save(s,"zorya")

def rod_deity():
    s=trimesh.Scene()
    # Primordial ancestor: a rooted, many-branched world-tree body.
    ball(s,"ancestral_trunk",(0,1.35,-.05),(.38,.82,.3),"bark")
    ball(s,"elder_face",(0,2.35,.04),(.25,.3,.22),"bone")
    for side in (-1,1):
        rod(s,"rooted_leg",(side*.2,.85,0),(side*.28,.12,.02),.17,"earth")
        rod(s,"branch_arm",(side*.32,1.95,0),(side*.88,2.35,-.05),.13,"bark")
        for j in range(3):
            cone(s,"ancestral_branch",(side*.72,2.2+j*.08,-.05),(side*(.95+j*.12),2.65+j*.12,-.05),.07,"green")
    for j in range(7):
        a=math.tau*j/7
        cone(s,"world_root",(0,.72,-.1),(.85*math.cos(a),.12,.85*math.sin(a)),.09,"earth")
    ring(s,"ancestral_halo",(0,2.55,-.35),.72,.05,"gold")
    rod(s,"lineage_staff",(.92,.2,0),(.92,2.65,0),.05,"wood")
    base(s,"bark");save(s,"rod")
def simargl():
    s=trimesh.Scene()
    # Winged fire-dog guardian: canine quadruped, feathered wings and ember mane.
    ball(s,"canine_barrel",(0,1.05,0),(.62,.34,.3),"flame")
    ball(s,"canine_neck",(0,1.42,.16),(.25,.38,.22),"red")
    ball(s,"wolf_head",(0,1.82,.22),(.27,.24,.22),"red")
    cone(s,"wolf_muzzle",(0,1.76,.38),(0,1.68,.65),.11,"bone")
    for side in (-1,1):
        cone(s,"wolf_ear",(side*.16,1.95,.05),(side*.28,2.28,.02),.07,"red")
        ball(s,"ember_eye",(side*.17,1.86,.39),(.04,.035,.025),"gold")
        for z in (-.18,.18):
            rod(s,"canine_leg",(side*.38,.98,z),(side*.48,.18,z),.09,"red")
        for j in range(6):
            cone(s,"fire_wing_feather",(side*.18,1.55-j*.08,-.05),(side*(.72+j*.09),2.35-j*.12,-.12),.10,"flame")
    for j in range(8):
        x=(j-3.5)*.11
        cone(s,"ember_mane",(x,1.9,.05),(x*1.25,2.48,.05),.065,"gold")
    cone(s,"flaming_tail",(0,.95,-.28),(.35,1.45,-.72),.11,"flame")
    ring(s,"guardian_halo",(0,2.2,-.4),.76,.045,"gold")
    base(s,"flame");save(s,"simargl")
RECIPES=[perun,veles,mokosh,svarog,dazhbog,stribog,morana,lada,jarilo,rod_deity,simargl,chernobog]
NAMES=["perun","veles","mokosh","svarog","dazhbog","stribog","morana","lada","jarilo","rod","simargl","chernobog"]
assert len(RECIPES)==12
for recipe in RECIPES: recipe()
files=list(OUT.glob("*.glb"))
assert len(files)==12, f"Expected 12 Slavic GLBs, found {len(files)}"
assert {p.stem for p in files}==set(NAMES)
print("Generated 12 individually sculpted Slavic deity models.")
