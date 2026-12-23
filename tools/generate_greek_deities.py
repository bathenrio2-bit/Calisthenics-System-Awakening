#!/usr/bin/env python3
"""Generate twelve Greek deities with separate anatomical recipes (no shared body template)."""
from pathlib import Path
import math
import numpy as np
import trimesh

OUT = Path("app/src/main/assets/models/deities/greek")
OUT.mkdir(parents=True, exist_ok=True)
M = {
 "gold":[.88,.62,.16,1],"ivory":[.88,.82,.68,1],"bronze":[.48,.25,.10,1],
 "blue":[.08,.30,.68,1],"sea":[.03,.42,.55,1],"white":[.9,.92,.95,1],
 "red":[.62,.06,.08,1],"black":[.055,.065,.09,1],"purple":[.32,.10,.46,1],
 "green":[.13,.37,.18,1],"silver":[.62,.70,.78,1],"fire":[.98,.25,.035,1],
 "brown":[.24,.12,.055,1],"skin":[.72,.48,.32,1],"stone":[.34,.34,.36,1]
}
def mat(scene,name,mesh,color,metal=.35):
    mesh.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(baseColorFactor=M[color],metallicFactor=metal,roughnessFactor=.42))
    scene.add_geometry(mesh,geom_name=name,node_name=name)
def ell(s,n,p,scale,c,metal=.25):
    q=trimesh.creation.icosphere(subdivisions=2,radius=1);q.apply_scale(scale);q.apply_translation(p);mat(s,n,q,c,metal)
def rod(s,n,a,b,r,c,metal=.5):
    a=np.asarray(a,float);b=np.asarray(b,float);d=b-a
    q=trimesh.creation.cylinder(radius=r,height=np.linalg.norm(d),sections=12)
    q.apply_transform(trimesh.geometry.align_vectors([0,0,1],d));q.apply_translation((a+b)/2);mat(s,n,q,c,metal)
def cone(s,n,a,b,r,c):
    a=np.asarray(a,float);b=np.asarray(b,float);d=b-a
    q=trimesh.creation.cone(radius=r,height=np.linalg.norm(d),sections=12)
    q.apply_transform(trimesh.geometry.align_vectors([0,0,1],d));q.apply_translation((a+b)/2);mat(s,n,q,c,.55)
def box(s,n,p,size,c,metal=.4):
    q=trimesh.creation.box(extents=size);q.apply_translation(p);mat(s,n,q,c,metal)
def torus(s,n,p,R,r,c,axis="y"):
    q=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=24,minor_sections=8)
    if axis=="y": q.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]))
    if axis=="z": q.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[0,1,0]))
    q.apply_translation(p);mat(s,n,q,c,.7)
def head(s,c="skin",y=2.5):
    ell(s,"cranium",(0,y,0),(.25,.31,.23),c)
    ell(s,"jaw",(0,y-.20,.045),(.19,.16,.19),c)
    for x in [-.09,.09]: ell(s,"eye",(x,y+.015,.205),(.035,.025,.018),"white")
def plinth(s,c):
    torus(s,"deity_footing",(0,.035,0),.68,.035,c)
# Zeus: monumental thunder sovereign, human torso over four storm-cloud limbs.
def zeus(s):
    ell(s,"cloud_pelvis",(0,1.05,0),(.55,.38,.43),"white")
    ell(s,"king_torso",(0,1.72,0),(.62,.72,.34),"ivory")
    ell(s,"thunder_chest",(0,1.85,.29),(.48,.35,.10),"gold",.8)
    head(s,"ivory",2.55)
    for x in [-.42,.42]:
        ell(s,"shoulder",(x,2.02,0),(.28,.28,.28),"ivory")
        rod(s,"arm",(x,1.95,0),(x*1.7,1.32,.05),.16,"ivory")
        ell(s,"fist",(x*1.7,1.25,.05),(.18,.16,.17),"gold")
    for x in [-.30,.30]:
        ell(s,"cloud_thigh",(x,.68,0),(.24,.42,.25),"white")
        rod(s,"cloud_shin",(x,.42,0),(x*1.3,.12,.12),.17,"white")
    torus(s,"solar_crown",(0,2.98,0),.32,.06,"gold")
    for a in np.linspace(0,2*math.pi,10,endpoint=False):
        cone(s,"crown_ray",(.35*math.cos(a),2.98,.35*math.sin(a)),(.58*math.cos(a),3.35,.58*math.sin(a)),.055,"gold")
    pts=[(.82,2.4,0),(1.05,2.05,0),(.84,2.05,0),(1.12,1.60,0),(.68,1.90,0),(.88,1.90,0)]
    for a,b in zip(pts,pts[1:]): rod(s,"lightning_bolt",a,b,.065,"fire")
    plinth(s,"gold")
# Hera: regal avian queen, peacock lower body and fan tail.
def hera(s):
    ell(s,"peacock_body",(0,1.12,-.12),(.48,.65,.42),"blue")
    ell(s,"royal_torso",(0,1.88,.02),(.43,.58,.28),"purple")
    head(s,"ivory",2.56)
    for x in [-.25,.25]:
        rod(s,"neck_feather",(x,.9,-.15),(x*1.8,.22,-.35),.12,"green")
        ell(s,"wing_shoulder",(x,1.95,-.12),(.22,.38,.18),"green")
        for j in range(4): cone(s,"wing_quill",(x*1.4,1.9-j*.12,-.2),(x*2.0,2.15-j*.18,-.25),.07,"blue")
    for i in range(9):
        a=math.pi*(.12+i*.095);x=.78*math.cos(a);y=1.05+.9*math.sin(a)
        rod(s,"fan_stem",(0,1.15,-.52),(x,y,-.55),.025,"gold")
        ell(s,"peacock_eye",(x,y,-.55),(.12,.18,.06),"green")
        ell(s,"eye_core",(x,y+.015,-.60),(.055,.085,.025),"blue")
    torus(s,"queen_diadem",(0,2.92,0),.31,.05,"gold")
    ell(s,"sceptre",(0,1.0,.48),(.09,.09,.09),"gold")
    plinth(s,"purple")
# Poseidon: centaur-like upper man fused to a powerful fish tail.
def poseidon(s):
    ell(s,"pelagic_trunk",(0,1.0,-.08),(.52,.56,.78),"sea")
    ell(s,"scaled_flank",(0,.9,-.55),(.43,.38,.60),"blue")
    cone(s,"tail_fin",(0,.85,-1.05),(0,1.05,-1.85),.42,"sea")
    for side in [-1,1]:
        ell(s,"pectoral_fin",(side*.48,1.18,-.15),(.34,.10,.40),"blue")
        for j in range(4): cone(s,"fin_ray",(side*.45,1.2,-.1-j*.12),(side*(.95+j*.05),1.35-j*.12,-.25-j*.13),.06,"silver")
    ell(s,"human_torso",(0,1.82,.12),(.46,.60,.30),"sea")
    head(s,"ivory",2.55)
    ell(s,"sea_beard",(0,2.27,.20),(.24,.24,.14),"white")
    for x in [-.38,.38]: rod(s,"arm",(x,2.0,0),(x*1.8,1.35,.1),.14,"sea")
    rod(s,"trident_shaft",(.88,.4,0),(.88,2.75,0),.055,"gold")
    for x in [.65,.88,1.11]:
        cone(s,"trident_fork",(x,2.65,0),(x,3.18 if x==.88 else 3.02,0),.07,"silver")
    plinth(s,"sea")
# Athena: owl-headed armored goddess with broad feathered wings.
def athena(s):
    ell(s,"owl_body",(0,1.48,-.04),(.43,.68,.34),"brown")
    ell(s,"breast",(0,1.55,.25),(.34,.46,.13),"ivory")
    for x in [-.18,.18]:
        ell(s,"owl_eye_ridge",(x,2.48,.08),(.18,.20,.16),"gold")
        ell(s,"owl_eye",(x,2.48,.22),(.09,.09,.05),"white")
        ell(s,"owl_pupil",(x,2.48,.27),(.04,.05,.025),"black")
        cone(s,"ear_tuft",(x,2.63,0),(x*1.5,2.98,0),.09,"brown")
        for j in range(5): cone(s,"wing_feather",(x*1.7,1.95-j*.12,-.12),(x*3.0,2.25-j*.19,-.18),.07,"ivory")
    cone(s,"beak",(0,2.36,.24),(0,2.12,.43),.12,"gold")
    box(s,"aegis_shield",(-.78,1.48,.08),(.16,.72,.64),"blue",.8)
    for i in range(5): ell(s,"shield_snake",(-.78+(i-2)*.08,1.76,.42),(.05,.13,.04),"green")
    rod(s,"spear",(.82,.25,0),(.82,3.0,0),.045,"silver")
    cone(s,"spear_point",(.82,2.9,0),(.82,3.3,0),.11,"gold")
    plinth(s,"gold")
# Ares: heavy four-armed war brute, asymmetric armor and horned helm.
def ares(s):
    ell(s,"war_pelvis",(0,1.0,0),(.62,.45,.38),"bronze")
    ell(s,"armored_torso",(0,1.72,0),(.64,.72,.38),"red")
    box(s,"chest_plate",(0,1.82,.32),(.78,.56,.16),"black",.8)
    head(s,"bronze",2.55)
    for x in [-.24,.24]: cone(s,"helm_horn",(x,2.72,0),(x*2,3.38,-.04),.13,"ivory")
    for x in [-.48,.48]:
        ell(s,"pauldron",(x,2.05,0),(.34,.29,.34),"black",.8)
        rod(s,"upper_arm",(x,1.9,0),(x*1.6,1.4,.05),.20,"bronze")
        ell(s,"gauntlet",(x*1.6,1.32,.05),(.22,.20,.22),"black")
        rod(s,"second_arm",(x*.7,1.65,-.1),(x*1.9,1.08,-.1),.14,"red")
    for x in [-.34,.34]:
        ell(s,"thigh",(x,.67,0),(.27,.42,.25),"bronze")
        rod(s,"greave",(x,.45,0),(x*1.15,.12,.10),.18,"black")
    ell(s,"war_cape",(0,1.45,-.4),(.58,.8,.08),"red")
    rod(s,"spear",(.95,.3,0),(.95,2.8,0),.06,"black")
    cone(s,"spearhead",(.95,2.7,0),(.95,3.25,0),.13,"silver")
    plinth(s,"black")
# Apollo: slender radiant archer with lyre and solar halo.
def apollo(s):
    ell(s,"laurel_hips",(0,1.0,0),(.30,.30,.25),"ivory")
    ell(s,"slender_torso",(0,1.68,0),(.34,.62,.23),"ivory")
    head(s,"ivory",2.48)
    for x in [-.25,.25]:
        rod(s,"long_arm",(x,1.98,0),(x*1.8,1.12,.05),.095,"ivory")
        ell(s,"hand",(x*1.8,1.08,.05),(.10,.12,.10),"skin")
        ell(s,"leg_thigh",(x*.55,.72,0),(.14,.38,.15),"ivory")
        rod(s,"leg_shin",(x*.55,.42,0),(x*.7,.08,.08),.09,"ivory")
    torus(s,"sun_ring",(0,2.57,-.38),.62,.055,"gold")
    for a in np.linspace(0,2*math.pi,16,endpoint=False):
        cone(s,"sun_ray",(.62*math.cos(a),2.57+.62*math.sin(a),-.38),(.84*math.cos(a),2.57+.84*math.sin(a),-.38),.045,"gold")
    box(s,"lyre_frame",(-.72,1.5,.1),(.12,.55,.10),"gold")
    for y in np.linspace(1.28,1.75,6): rod(s,"lyre_string",(-.82,y,.18),(-.57,y,.18),.012,"silver")
    torus(s,"bow",(.82,1.65,0),.42,.025,"gold","z")
    plinth(s,"gold")
# Artemis: deer-legged huntress, antlers, bow and quiver.
def artemis(s):
    ell(s,"deer_barrel",(0,1.18,-.05),(.48,.46,.65),"brown")
    ell(s,"huntress_torso",(0,1.83,.08),(.33,.48,.24),"green")
    head(s,"ivory",2.46)
    for x in [-.22,.22]:
        rod(s,"deer_neck_leg",(x,.95,0),(x*1.15,.35,.02),.12,"brown")
        rod(s,"hoof",(x*1.15,.35,.02),(x*1.2,.08,.15),.09,"black")
        cone(s,"antler",(x,2.62,0),(x*2.0,3.35,0),.055,"gold")
        for j in range(3): cone(s,"antler_tine",(x*(1+j*.2),2.9+j*.10,0),(x*(1.7+j*.2),3.15+j*.12,0),.035,"gold")
    torus(s,"crescent_crown",(0,2.94,-.08),.32,.055,"silver")
    torus(s,"bow",(.78,1.62,0),.52,.035,"silver","z")
    box(s,"quiver",(-.48,1.9,-.2),(.20,.58,.22),"brown")
    for i in range(5): cone(s,"arrow",(-.55+i*.04,2.05,-.2),(-.55+i*.04,2.52,-.2),.018,"gold")
    plinth(s,"green")
# Demeter: ancient tree-bodied earth mother with roots instead of legs.
def demeter(s):
    ell(s,"tree_trunk",(0,1.15,0),(.45,.86,.40),"brown")
    ell(s,"bark_shoulders",(0,1.85,0),(.52,.38,.38),"green")
    for x in [-.35,-.12,.12,.35]:
        rod(s,"root_leg",(x*.4,.65,0),(x*2,.08,.10),.13,"brown")
        cone(s,"root_tip",(x*1.3,.25,.08),(x*2.4,.03,.12),.12,"brown")
    for x in [-.42,.42]:
        rod(s,"branch_arm",(x*.5,1.95,0),(x*1.8,1.25,.05),.12,"brown")
        for j in range(4): ell(s,"leaf",(x*(1.5+j*.12),1.45+j*.14,.08),(.14,.08,.04),"green")
    head(s,"ivory",2.48)
    for i in range(7):
        x=(i-3)*.14
        rod(s,"wheat_stalk",(x,2.65,0),(x*1.2,3.12,.02),.025,"gold")
        for j in range(3): ell(s,"grain",(x*1.2,2.95+j*.07,.04),(.045,.07,.04),"gold")
    ell(s,"cornucopia",(0,1.0,.48),(.25,.35,.18),"gold")
    for i,c in enumerate(["red","green","fire"]): ell(s,"fruit",(.12+i*.13,1.22,.55),(.10,.10,.10),c)
    plinth(s,"green")
# Aphrodite: shell-born sea goddess, mermaid tail and nacre shell mantle.
def aphrodite(s):
    ell(s,"shell_pelvis",(0,1.05,0),(.46,.42,.38),"sea")
    ell(s,"fish_tail",(0,.58,-.12),(.28,.55,.52),"blue")
    cone(s,"tail_fin",(0,.22,-.48),(0,.05,-1.05),.34,"sea")
    ell(s,"upper_body",(0,1.78,.02),(.34,.55,.24),"ivory")
    head(s,"ivory",2.47)
    for x in [-.30,.30]:
        rod(s,"arm",(x,1.95,0),(x*2,1.25,.1),.10,"ivory")
        ell(s,"shell_cuff",(x*2,1.25,.1),(.14,.16,.12),"sea")
    ell(s,"scallop_mantle",(0,1.35,-.3),(.66,.62,.12),"ivory")
    for i in range(9):
        x=(i-4)*.13
        cone(s,"shell_ridge",(x,1.0,-.39),(x*1.2,1.9,-.4),.025,"gold")
    torus(s,"love_halo",(0,2.85,0),.38,.045,"gold")
    ell(s,"mirror",( .75,1.7,0),(.08,.30,.25),"gold")
    ell(s,"mirror_face",(.80,1.7,.04),(.025,.22,.18),"blue")
    plinth(s,"sea")
# Hermes: lean winged messenger, digitigrade legs and winged shoulders.
def hermes(s):
    ell(s,"runner_pelvis",(0,1.0,0),(.30,.30,.23),"skin")
    ell(s,"runner_torso",(0,1.68,0),(.34,.55,.22),"blue")
    head(s,"skin",2.46)
    for x in [-.22,.22]:
        rod(s,"runner_arm",(x,1.9,0),(x*1.9,1.2,.05),.09,"skin")
        ell(s,"wing_shoulder",(x*1.2,2.0,-.12),(.18,.20,.12),"white")
        for j in range(3): cone(s,"shoulder_feather",(x*1.2,2.0-j*.08,-.15),(x*2.2,2.22-j*.12,-.2),.045,"white")
        rod(s,"digitigrade_thigh",(x*.55,.82,0),(x*.8,.38,-.10),.11,"skin")
        rod(s,"hock",(x*.8,.38,-.1),(x*1.1,.20,.1),.07,"skin")
        ell(s,"winged_sandal",(x*1.1,.16,.12),(.18,.08,.24),"gold")
        cone(s,"sandal_wing",(x*1.1,.20,-.02),(x*1.8,.48,-.1),.07,"white")
        cone(s,"cap_wing",(x*.5,2.68,0),(x*1.8,3.05,0),.07,"white")
    rod(s,"caduceus",(.72,.35,0),(.72,2.55,0),.035,"gold")
    for y in [1.15,1.48,1.81]: torus(s,"serpent_coil",(.72,y,0),.13,.025,"green","z")
    ell(s,"serpent_head_left",(.60,2.0,0),(.07,.08,.07),"green")
    ell(s,"serpent_head_right",(.84,2.0,0),(.07,.08,.07),"green")
    plinth(s,"gold")
# Hephaestus: powerful smith with one shorter forged leg, soot and hammer.
def hephaistos(s):
    ell(s,"smith_hips",(0,1.0,0),(.52,.38,.35),"bronze")
    ell(s,"smith_torso",(0,1.68,0),(.55,.60,.34),"brown")
    box(s,"forge_apron",(0,1.38,.29),(.62,.58,.12),"black")
    head(s,"bronze",2.42)
    ell(s,"beard",(0,2.18,.17),(.23,.18,.13),"black")
    rod(s,"strong_arm",(-.42,1.9,0),(-.88,1.08,.05),.19,"bronze")
    ell(s,"hammer_fist",(-.88,1.03,.05),(.16,.17,.16),"bronze")
    rod(s,"prosthetic_arm",(.42,1.9,0),(.82,1.12,.05),.12,"silver",.85)
    ell(s,"mechanical_hand",(.82,1.08,.05),(.14,.12,.12),"silver",.85)
    rod(s,"sound_leg",(-.25,.75,0),(-.25,.10,.05),.18,"bronze")
    ell(s,"short_leg",( .30,.45,0),(.17,.30,.18),"bronze")
    rod(s,"forged_support",( .30,.22,0),(.30,.08,.12),.10,"silver",.9)
    box(s,"anvil",(.98,.85,0),(.56,.22,.38),"silver",.9)
    rod(s,"hammer_handle",(-1.0,.9,0),(-1.0,2.12,0),.075,"brown")
    box(s,"hammer_head",(-1.0,2.2,0),(.52,.28,.30),"silver",.9)
    for i in range(8): ell(s,"forge_spark",(.98+i*.06,1.35+i*.12,.2),(.045,.045,.045),"fire")
    plinth(s,"bronze")
# Hades: skeletal underworld monarch wrapped in a vast shadow mantle.
def hades(s):
    ell(s,"shadow_base",(0,1.0,-.08),(.60,.62,.42),"black")
    ell(s,"ribcage",(0,1.78,0),(.38,.56,.24),"ivory")
    for y in [1.48,1.64,1.80,1.96,2.12]:
        torus(s,"rib_bone",(0,y,.19),.30,.035,"ivory","z")
    head(s,"ivory",2.48)
    ell(s,"empty_eye_left",(-.09,2.50,.22),(.05,.06,.025),"black")
    ell(s,"empty_eye_right",(.09,2.50,.22),(.05,.06,.025),"black")
    for x in [-.34,.34]:
        rod(s,"bone_arm",(x,1.95,0),(x*2,1.18,.04),.09,"ivory")
        ell(s,"claw_hand",(x*2,1.12,.04),(.13,.16,.12),"ivory")
    ell(s,"cloak_left",(-.42,1.25,-.28),(.35,.90,.10),"purple")
    ell(s,"cloak_right",(.42,1.25,-.28),(.35,.90,.10),"black")
    torus(s,"obsidian_crown",(0,2.91,0),.33,.06,"silver")
    for x in [-.22,0,.22]: cone(s,"crown_prong",(x,2.9,0),(x,3.48,0),.075,"silver")
    rod(s,"bident",(.88,.28,0),(.88,2.65,0),.05,"silver")
    for x in [.70,1.06]: cone(s,"bident_fork",(x,2.48,0),(x,3.10,0),.08,"purple")
    for i in range(4): torus(s,"soul_ring",(0,.55+i*.42,-.50),.56+i*.13,.022,"purple")
    plinth(s,"silver")

RECIPES = [
 ("zeus",zeus),("hera",hera),("poseidon",poseidon),("athena",athena),
 ("ares",ares),("apollon",apollo),("artemis",artemis),("demeter",demeter),
 ("aphrodite",aphrodite),("hermes",hermes),("hephaistos",hephaistos),("hades",hades)
]
for name,build in RECIPES:
    scene=trimesh.Scene()
    build(scene)
    path=OUT/(name+".glb")
    scene.export(path)
    if not path.exists() or path.stat().st_size < 5000:
        raise RuntimeError(f"Invalid Greek deity model: {path}")
if len(list(OUT.glob("*.glb"))) != 12:
    raise RuntimeError("Expected exactly twelve bespoke Greek deity GLBs")
print("Generated 12 individually sculpted Greek deity models.")
