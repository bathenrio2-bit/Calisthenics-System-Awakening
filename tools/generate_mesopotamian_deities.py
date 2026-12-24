#!/usr/bin/env python3
"""Twelve original Mesopotamian deity sculpts; deliberately varied body plans."""
from pathlib import Path
import math
import numpy as np
import trimesh

OUT = Path("app/src/main/assets/models/deities/mesopotamia")
OUT.mkdir(parents=True, exist_ok=True)
for old in OUT.glob("*.glb"):
    old.unlink()

P = {
    "gold":[.88,.59,.16,1], "saffron":[.72,.31,.055,1],
    "indigo":[.075,.09,.28,1], "lapis":[.035,.19,.48,1],
    "ivory":[.88,.79,.59,1], "black":[.025,.022,.035,1],
    "bronze":[.39,.19,.075,1], "copper":[.62,.24,.09,1],
    "turquoise":[.02,.43,.48,1], "jade":[.08,.34,.25,1],
    "bone":[.72,.68,.53,1], "red":[.52,.035,.035,1],
    "silver":[.68,.74,.79,1], "sand":[.48,.34,.19,1], "stone":[.34,.31,.28,1],
    "white":[.9,.88,.77,1]
}

def add(scene, name, mesh, mat):
    mesh.visual = trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(
        baseColorFactor=P[mat], metallicFactor=.48, roughnessFactor=.4))
    scene.add_geometry(mesh, geom_name=name, node_name=name)

def ball(scene, name, pos, scale, mat, sub=2):
    m=trimesh.creation.icosphere(subdivisions=sub)
    m.apply_scale(scale); m.apply_translation(pos); add(scene,name,m,mat)

def rod(scene,name,a,b,r,mat,sections=12):
    a=np.array(a,float); b=np.array(b,float); v=b-a
    m=trimesh.creation.cylinder(radius=r,height=np.linalg.norm(v),sections=sections)
    m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v))
    m.apply_translation((a+b)/2); add(scene,name,m,mat)

def spike(scene,name,a,b,r,mat):
    a=np.array(a,float); b=np.array(b,float); v=b-a
    m=trimesh.creation.cone(radius=r,height=np.linalg.norm(v),sections=12)
    m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v))
    m.apply_translation((a+b)/2); add(scene,name,m,mat)

def ring(scene,name,pos,R,r,mat,axis="z"):
    m=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=28,minor_sections=9)
    if axis=="y": m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]))
    elif axis=="x": m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[0,1,0]))
    m.apply_translation(pos); add(scene,name,m,mat)

def plinth(scene,mat="sand"):
    m=trimesh.creation.cylinder(radius=.78,height=.14,sections=32); m.apply_translation((0,-.02,0)); add(scene,"carved_ziggurat_base",m,mat)
    ring(scene,"cuneiform_band",(0,.06,0),.67,.035,"gold")

def crown_horns(scene,y=2.8,mat="gold"):
    for x in [-.24,-.08,.08,.24]:
        spike(scene,"horned_tiara",(x,y,0),(x*1.35,y+.48,0),.085,mat)

def humanoid(scene,skin,cloth,height=1.0,extra_arms=0):
    ball(scene,"ribbed_torso",(0,1.58,0),(.39*height,.58*height,.26),cloth)
    ball(scene,"head",(0,2.38*height,0),(.25,.3,.22),skin)
    for side in [-1,1]:
        rod(scene,"thigh",(side*.17,.25,0),(side*.2,1.15,0),.13,cloth)
        rod(scene,"shin",(side*.2,1.15,0),(side*.18,1.5,0),.105,skin)
        rod(scene,"upper_arm",(side*.32,1.95,0),(side*.58,1.55,.02),.105,skin)
        rod(scene,"forearm",(side*.58,1.55,.02),(side*.72,1.25,.12),.075,skin)
    for i in range(extra_arms):
        side=-1 if i%2==0 else 1
        y=1.82-(i//2)*.28
        rod(scene,"ritual_extra_arm",(side*.3,y,0),(side*.78,y+.22,.08),.075,skin)

def wing(scene,side,mat,span=1.0):
    # Layered feather blades create a recognizable stepped silhouette.
    root=(side*.28,2.0,-.08)
    for i in range(7):
        x=side*(.42+i*.105)*span
        y=2.18+math.sin(i/6*math.pi)*.38-i*.105
        rod(scene,"wing_bone",root,(x,y,-.12),.055,mat)
        spike(scene,"feather",(x,y,-.12),(x+side*.12,y-.32,-.1),.105,mat)

def save(scene,name):
    path=OUT/(name+".glb"); scene.export(path)
    assert path.is_file() and path.stat().st_size>1800, name

def anu():
    s=trimesh.Scene(); humanoid(s,"ivory","indigo")
    ball(s,"lapis_beard",(0,2.12,.15),(.22,.2,.13),"lapis")
    crown_horns(s,2.72)
    ring(s,"star_diadem",(0,2.86,-.02),.52,.055,"gold")
    for i in range(8):
        a=math.tau*i/8; spike(s,"eight_rayed_star",(.62*math.cos(a),2.35,.62*math.sin(a)),(.9*math.cos(a),2.35,.9*math.sin(a)),.055,"gold")
    rod(s,"sky_sceptre",(.82,.25,0),(.82,2.7,0),.06,"gold")
    ring(s,"heavenly_halo",(0,2.45,-.42),.82,.045,"saffron")
    plinth(s); save(s,"anu")

def enlil():
    s=trimesh.Scene()
    # Long coiling storm-serpent, not a humanoid base.
    ball(s,"serpent_coil",(0,.72,0),(.72,.42,.48),"indigo")
    for i in range(5):
        a=math.pi*(.12+i*.19)
        ball(s,"segmented_scale",(0.55*math.cos(a),.75+.3*math.sin(a),.36),(.19,.16,.12),"lapis")
    rod(s,"raised_neck",(0,.85,0),(0,1.95,0),.24,"indigo")
    ball(s,"storm_serpent_head",(0,2.12,.06),(.38,.27,.3),"lapis")
    for side in [-1,1]:
        spike(s,"fang",(side*.2,2.02,.28),(side*.24,1.82,.4),.065,"ivory")
        wing(s,side,"saffron",.85)
        spike(s,"storm_horn",(side*.2,2.28,0),(side*.52,2.7,-.02),.12,"gold")
    for i in range(6):
        x=-.55+i*.22; rod(s,"wind_ribbon",(x,1.25,-.45),(x+.18,1.6,-.55),.025,"turquoise")
    plinth(s); save(s,"enlil")

def enki():
    s=trimesh.Scene()
    # Goat-fish hybrid with flowing twin water streams.
    ball(s,"fish_body",(0,.85,0),(.72,.34,.34),"turquoise")
    spike(s,"fish_tail",(0,.85,-.22),(-.38,1.18,-.22),.3,"lapis")
    spike(s,"fish_tail_lower",(0,.85,-.22),(-.38,.52,-.22),.3,"lapis")
    ball(s,"goat_chest",(0,1.42,.02),(.4,.48,.3),"ivory")
    ball(s,"goat_head",(0,2.05,.08),(.3,.28,.25),"saffron")
    for side in [-1,1]:
        spike(s,"curved_goat_horn",(side*.18,2.2,0),(side*.42,2.62,-.04),.11,"gold")
        rod(s,"foreleg",(side*.22,1.35,.08),(side*.28,.55,.18),.09,"ivory")
        rod(s,"water_stream",(side*.42,1.25,-.05),(side*.8,.55,-.05),.06,"turquoise")
        for j in range(3):
            ball(s,"water_drop",(side*(.58+j*.12),.42+j*.2,-.08),(.07,.1,.07),"lapis")
    ball(s,"sacred_vessel",(0,2.5,.18),(.22,.27,.18),"gold")
    ring(s,"water_crown",(0,2.48,0),.48,.045,"turquoise")
    plinth(s); save(s,"enki")

def inanna():
    s=trimesh.Scene()
    # Lioness-bodied war goddess with a separate star aureole.
    ball(s,"lioness_ribcage",(0,1.05,0),(.78,.48,.36),"saffron")
    ball(s,"lioness_mane",(0,1.55,.12),(.48,.48,.4),"gold")
    ball(s,"lioness_face",(0,1.83,.22),(.31,.28,.25),"saffron")
    for side in [-1,1]:
        ball(s,"lion_ear",(side*.24,2.03,.15),(.12,.15,.1),"indigo")
        rod(s,"foreleg",(side*.48,1.1,.05),(side*.56,.18,.1),.13,"saffron")
        rod(s,"hindleg",(side*.48,.95,-.1),(side*.62,.18,-.1),.15,"gold")
        wing(s,side,"indigo",.95)
        spike(s,"claw",(side*.56,.22,.1),(side*.56,.05,.22),.07,"ivory")
    rod(s,"lion_tail",(.62,1.15,-.1),(.98,1.55,-.1),.06,"saffron")
    ball(s,"tail_tuft",(1,1.6,-.1),(.15,.12,.12),"indigo")
    ring(s,"eight_point_star",(0,2.45,-.38),.62,.07,"gold")
    for i in range(8):
        a=math.tau*i/8
        spike(s,"star_ray",(.62*math.cos(a),2.45+.62*math.sin(a),-.38),(1.0*math.cos(a),2.45+1.0*math.sin(a),-.38),.075,"saffron")
    plinth(s); save(s,"inanna")

def ereshkigal():
    s=trimesh.Scene(); humanoid(s,"bone","indigo",1.25,2)
    ball(s,"underworld_mantle",(0,1.65,-.12),(.72,.85,.32),"black")
    for side in [-1,1]:
        spike(s,"crown_talon",(side*.2,2.72,0),(side*.52,3.35,-.04),.17,"gold")
        for j in range(4):
            rod(s,"mantle_chain",(side*.45,1.9-j*.18,.28),(side*(.7+j*.04),1.72-j*.18,.3),.035,"bronze")
    ball(s,"obsidian_face",(0,2.4,.18),(.3,.34,.2),"black")
    ring(s,"underworld_diadem",(0,2.82,-.1),.63,.085,"gold")
    rod(s,"gate_key",(.9,.2,0),(.9,2.75,0),.08,"bronze")
    ring(s,"key_loop",(.9,2.75,0),.25,.055,"gold")
    plinth(s,"black"); save(s,"ereshkigal")

def nanna():
    s=trimesh.Scene(); humanoid(s,"lapis","ivory",1.0,4)
    ring(s,"crescent_crown",(0,2.9,-.08),.42,.09,"gold")
    # Crescent tips.
    spike(s,"moon_tip",(-.38,2.88,0),(-.62,3.25,0),.11,"ivory")
    spike(s,"moon_tip",(.38,2.88,0),(.62,3.25,0),.11,"ivory")
    for side in [-1,1]:
        rod(s,"moon_sickle",(side*.9,.7,0),(side*1.12,1.65,.08),.055,"silver")
        ring(s,"lunar_orbit",(side*.65,2.1,-.28),.3,.035,"lapis")
    ball(s,"bull_moon_emblem",(0,1.35,.34),(.28,.2,.08),"gold")
    plinth(s); save(s,"nanna")

def utu():
    s=trimesh.Scene(); humanoid(s,"saffron","gold")
    wing(s,-1,"ivory",1.2); wing(s,1,"ivory",1.2)
    ring(s,"solar_disc",(0,2.42,-.42),.72,.1,"gold")
    for i in range(16):
        a=math.tau*i/16
        spike(s,"solar_ray",(.72*math.cos(a),2.42+.72*math.sin(a),-.42),(1.02*math.cos(a),2.42+1.02*math.sin(a),-.42),.065,"saffron")
    for side in [-1,1]:
        rod(s,"saw_blade",(side*.82,1.05,.1),(side*1.02,1.9,.1),.08,"bronze")
    plinth(s); save(s,"utu")

def ninhursag():
    s=trimesh.Scene()
    # A mountain spirit: exposed bone frame emerging from a rocky mantle.
    ball(s,"mountain_skirt",(0,.85,0),(.88,.7,.52),"sand")
    for i in range(9):
        x=-.7+i*.175
        spike(s,"mountain_peak",(x,.95,-.1),(x*1.12,1.55+(.25 if i%2 else 0),-.1),.13,"stone")
    ball(s,"skeletal_ribcage",(0,1.72,.08),(.32,.45,.2),"bone")
    rod(s,"spine",(0,1.2,.1),(0,2.25,.1),.075,"ivory")
    for y in [1.45,1.62,1.79,1.96]:
        rod(s,"rib_left",(0,y,.1),(-.36,y+.08,.12),.045,"bone")
        rod(s,"rib_right",(0,y,.1),(.36,y+.08,.12),.045,"bone")
    ball(s,"stone_mask",(0,2.42,.1),(.27,.3,.22),"ivory")
    for side in [-1,1]:
        rod(s,"root_arm",(side*.3,1.95,0),(side*.72,1.35,.05),.085,"bone")
        for j in range(3): spike(s,"root_finger",(side*.72,1.35,.05),(side*(.82+j*.08),1.15,.12),.035,"jade")
    ring(s,"fertility_halo",(0,2.55,-.3),.62,.05,"jade")
    plinth(s); save(s,"ninhursag")

def nergal():
    s=trimesh.Scene()
    # Centaur war god, with lion-like forequarters and four horse legs.
    ball(s,"horse_barrel",(0,1.0,0),(.78,.48,.38),"saffron")
    ball(s,"lion_chest",(0,1.62,.08),(.48,.52,.34),"gold")
    ball(s,"lion_head",(0,2.15,.12),(.34,.32,.28),"saffron")
    ball(s,"mane",(0,2.28,-.08),(.4,.4,.3),"indigo")
    for side in [-1,1]:
        rod(s,"horse_front_leg",(side*.42,1.0,.08),(side*.5,.12,.08),.13,"saffron")
        rod(s,"horse_rear_leg",(side*.48,.95,-.2),(side*.55,.12,-.2),.14,"gold")
        rod(s,"warrior_arm",(side*.35,1.85,0),(side*.75,1.35,.05),.11,"saffron")
        spike(s,"mane_spike",(side*.22,2.42,-.05),(side*.4,2.8,-.08),.12,"gold")
    ball(s,"warrior_face",(0,2.3,.32),(.23,.22,.12),"ivory")
    rod(s,"lion_mace",(1,.25,0),(1,2.35,0),.075,"bronze")
    ball(s,"mace_head",(1,2.45,0),(.23,.2,.2),"gold")
    rod(s,"horse_tail",(.72,1,-.2),(1.02,1.35,-.2),.055,"indigo")
    plinth(s); save(s,"nergal")

def marduk():
    s=trimesh.Scene()
    # Musussu-inspired dragon: four legs, long neck, horned head and scaly back.
    ball(s,"dragon_body",(0,1.0,0),(.82,.45,.38),"indigo")
    rod(s,"long_neck",(0,1.2,.12),(0,2.05,.18),.2,"saffron")
    ball(s,"dragon_head",(0,2.18,.2),(.35,.25,.3),"lapis")
    for side in [-1,1]:
        rod(s,"dragon_leg",(side*.48,.95,.08),(side*.58,.15,.08),.12,"saffron")
        spike(s,"horn",(side*.2,2.3,.1),(side*.42,2.7,.04),.1,"gold")
        spike(s,"jaw_fang",(side*.18,2.02,.42),(side*.22,1.82,.48),.06,"ivory")
        wing(s,side,"gold",.8)
    for i in range(8):
        x=-.65+i*.18
        spike(s,"back_scale",(x,1.38,.02),(x,1.72,.02),.08,"saffron")
    rod(s,"dragon_tail",(.7,.95,-.08),(1.25,.55,-.08),.1,"indigo")
    spike(s,"tail_blade",(1.25,.55,-.08),(1.58,.72,-.08),.14,"gold")
    ring(s,"royal_dragon_aura",(0,2.25,-.42),.76,.045,"saffron")
    plinth(s); save(s,"marduk")

def tiamat():
    s=trimesh.Scene()
    # Primordial sea dragon: broad serpentine coil and three distinct heads.
    ball(s,"abyssal_core",(0,.82,0),(.8,.5,.55),"indigo")
    for i in range(3):
        side=i-1
        rod(s,"serpent_neck",(side*.35,.95,0),(side*.62,1.95,.05),.18,"turquoise")
        ball(s,"dragon_head",(side*.65,2.08,.08),(.28,.24,.25),"lapis")
        spike(s,"sea_horn",(side*.78,2.2,.02),(side*.98,2.55,-.02),.1,"gold")
        spike(s,"sea_fang",(side*.62,1.96,.28),(side*.62,1.78,.34),.055,"ivory")
    for side in [-1,1]:
        wing(s,side,"turquoise",1.25)
    for i in range(12):
        a=math.tau*i/12
        ball(s,"scale",(0.65*math.cos(a),.8+.35*math.sin(a),.43),(.12,.1,.06),"lapis")
    ring(s,"primordial_tide_ring",(0,1.2,-.55),1.05,.07,"turquoise")
    plinth(s,"indigo"); save(s,"tiamat")

def ashur():
    s=trimesh.Scene(); humanoid(s,"ivory","gold")
    wing(s,-1,"lapis",1.25); wing(s,1,"lapis",1.25)
    ball(s,"eagle_mask",(0,2.35,.18),(.28,.27,.2),"gold")
    spike(s,"eagle_beak",(0,2.3,.36),(0,2.08,.62),.13,"ivory")
    for side in [-1,1]:
        spike(s,"eagle_talon",(side*.48,.25,.05),(side*.55,.02,.22),.12,"gold")
        ring(s,"wing_armlet",(side*.72,1.65,0),.17,.045,"bronze","x")
    ring(s,"solar_wing_halo",(0,2.55,-.4),.88,.05,"saffron")
    rod(s,"royal_bow",(1,.5,0),(1,2.65,0),.055,"bronze")
    plinth(s); save(s,"ashur")

BUILDERS=[anu,enlil,enki,inanna,ereshkigal,nanna,utu,ninhursag,nergal,marduk,tiamat,ashur]
NAMES=["anu","enlil","enki","inanna","ereshkigal","nanna","utu","ninhursag","nergal","marduk","tiamat","ashur"]
assert len(BUILDERS)==12
for build in BUILDERS:
    build()
generated={p.stem for p in OUT.glob("*.glb")}
assert generated==set(NAMES), f"Expected 12 unique Mesopotamian models, got {sorted(generated)}"
print("Validated 12 bespoke Mesopotamian deity GLB sculpts.")
