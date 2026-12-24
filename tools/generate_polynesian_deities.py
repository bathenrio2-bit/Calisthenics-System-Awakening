#!/usr/bin/env python3
"""Twelve bespoke Polynesian deity and culture-hero GLB sculpts."""
from pathlib import Path
import math
import numpy as np
import trimesh
OUT=Path("app/src/main/assets/models/deities/polynesia")
OUT.mkdir(parents=True,exist_ok=True)
for old in OUT.glob("*.glb"): old.unlink()
P={"ocean":[.015,.25,.42,1],"lagoon":[.02,.52,.56,1],"foam":[.82,.91,.86,1],"coral":[.78,.19,.12,1],"lava":[.58,.045,.012,1],"basalt":[.09,.105,.12,1],"obsidian":[.018,.02,.025,1],"sand":[.67,.49,.28,1],"bark":[.27,.12,.055,1],"leaf":[.12,.36,.13,1],"fern":[.32,.53,.19,1],"gold":[.88,.61,.18,1],"bone":[.84,.77,.62,1],"pearl":[.76,.83,.84,1],"sky":[.18,.38,.68,1],"storm":[.23,.27,.39,1],"white":[.92,.9,.81,1],"red":[.62,.035,.025,1],"amber":[.75,.34,.045,1],"wood":[.39,.22,.1,1]}
def add(s,n,m,c):
 m.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(baseColorFactor=P[c],metallicFactor=.36,roughnessFactor=.52));s.add_geometry(m,geom_name=n,node_name=n)
def ball(s,n,p,sc,c,sub=2):
 m=trimesh.creation.icosphere(subdivisions=sub);m.apply_scale(sc);m.apply_translation(p);add(s,n,m,c)
def rod(s,n,a,b,r,c):
 a=np.array(a,float);b=np.array(b,float);v=b-a;m=trimesh.creation.cylinder(radius=r,height=np.linalg.norm(v),sections=12);m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);add(s,n,m,c)
def cone(s,n,a,b,r,c):
 a=np.array(a,float);b=np.array(b,float);v=b-a;m=trimesh.creation.cone(radius=r,height=np.linalg.norm(v),sections=12);m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);add(s,n,m,c)
def ring(s,n,p,R,r,c,axis="z"):
 m=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=24,minor_sections=8)
 if axis=="y":m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]))
 m.apply_translation(p);add(s,n,m,c)
def base(s,c="basalt"):
 m=trimesh.creation.cylinder(radius=.78,height=.14,sections=24);m.apply_translation((0,-.08,0));add(s,"volcanic_rock_pedestal",m,c);ring(s,"shell_inlay",(0,0,0),.66,.025,"pearl")
def face(s,y,c="bone"):
 ball(s,"ancestral_face",(0,y,.12),(.3,.34,.24),c)
 for side in [-1,1]:ball(s,"deep_set_eye",(side*.13,y+.035,.33),(.055,.06,.035),"obsidian",1)
def save(s,n):
 p=OUT/(n+".glb");s.export(p);assert p.is_file() and p.stat().st_size>1800,(n,p.stat().st_size)

def tangaroa():
 s=trimesh.Scene();ball(s,"leviathan_body",(0,.72,0),(.9,.48,.5),"ocean");rod(s,"serpent_neck",(0,.85,0),(0,1.92,.04),.2,"lagoon");ball(s,"dragon_fish_head",(0,2.12,.08),(.38,.3,.3),"ocean")
 for side in [-1,1]:
  cone(s,"coral_horn",(side*.2,2.25,0),(side*.5,2.62,0),.1,"coral");cone(s,"great_fin",(side*.45,.85,0),(side*.95,1.35,-.08),.2,"lagoon");rod(s,"whisker",(side*.25,2.02,.3),(side*.62,1.85,.38),.035,"pearl")
 for i in range(6):
  a=math.tau*i/6;ball(s,"scale_plate",(.55*math.cos(a),.78,.3*math.sin(a)),(.14,.12,.07),"pearl")
 ring(s,"ocean_crown",(0,2.48,-.18),.62,.055,"gold");base(s,"ocean");save(s,"tangaroa")
def tane():
 s=trimesh.Scene();rod(s,"ancient_trunk",(0,.55,0),(0,2,0),.28,"bark");ball(s,"rooted_pelvis",(0,.72,0),(.48,.4,.38),"wood");ball(s,"leaf_crowned_head",(0,2.18,0),(.3,.32,.25),"fern")
 for side in [-1,1]:
  rod(s,"branch_arm",(side*.2,1.7,0),(side*.72,1.35,0),.14,"bark")
  for j in range(4):cone(s,"leaf_finger",(side*.72,1.35,0),(side*(.95+j*.08),1.65-j*.16,.04),.075,"leaf")
  cone(s,"branch_antler",(side*.16,2.35,0),(side*.55,2.82,.02),.1,"wood")
 for i in range(7):
  a=math.tau*i/7;cone(s,"crown_leaf",(0,2.35,0),(.55*math.cos(a),2.85,.55*math.sin(a)),.09,"fern")
 for x in [-.28,.28]:rod(s,"deep_root",(x,.55,0),(x*1.6,.08,.15),.13,"bark")
 ball(s,"forest_heart",(0,1.4,.28),(.16,.18,.08),"gold");base(s,"wood");save(s,"tane")
def tu():
 s=trimesh.Scene();ball(s,"warrior_chest",(0,1.45,0),(.55,.65,.36),"basalt");ball(s,"armoured_waist",(0,.82,0),(.48,.36,.34),"red");face(s,2.15)
 for side in [-1,1]:
  ball(s,"shoulder_plate",(side*.48,1.78,0),(.25,.28,.3),"obsidian");rod(s,"warrior_arm",(side*.48,1.68,0),(side*.82,1.12,.12),.15,"basalt");ball(s,"fist",(side*.84,1.08,.14),(.14,.14,.12),"red");rod(s,"greave",(side*.25,.72,0),(side*.32,.12,.08),.16,"basalt")
 rod(s,"patu_handle",(.9,.2,0),(.9,1.95,0),.075,"wood");ball(s,"patu_head",(.9,2.05,0),(.2,.3,.13),"obsidian")
 for i in range(5):cone(s,"war_crest",(-.28+i*.14,2.35,0),(-.38+i*.19,2.75,0),.07,"red")
 ring(s,"warrior_halo",(0,2.4,-.25),.48,.04,"gold");base(s);save(s,"tu")
def rongo():
 s=trimesh.Scene();ball(s,"fertile_earth_body",(0,1,0),(.62,.7,.42),"sand");ball(s,"harvest_mantle",(0,1.55,0),(.55,.32,.38),"leaf");face(s,2.12)
 for side in [-1,1]:
  rod(s,"gentle_arm",(side*.4,1.55,0),(side*.7,1.12,.15),.11,"wood");cone(s,"taro_leaf",(side*.3,1.55,0),(side*.8,2.1,-.05),.16,"fern")
 for i in range(6):ball(s,"kumara_tuber",(-.38+i*.15,.62,.34),(.1,.18,.09),"amber")
 ring(s,"peace_circlet",(0,2.48,0),.42,.05,"gold");rod(s,"planting_staff",(.88,.15,0),(.88,2.25,0),.055,"wood");ball(s,"taro_staff_emblem",(.88,2.3,0),(.18,.22,.08),"leaf");base(s,"sand");save(s,"rongo")
def haumia():
 s=trimesh.Scene();ball(s,"wild_root_crawler",(0,.72,0),(.72,.38,.42),"bark");ball(s,"fern_spore_head",(0,1.65,.05),(.34,.38,.28),"fern")
 for side in [-1,1]:
  rod(s,"rooted_limb",(side*.35,.85,0),(side*.75,.18,.1),.13,"wood");cone(s,"fern_frond",(side*.2,1.55,0),(side*.72,2.15,.02),.16,"leaf")
 for i in range(8):
  a=math.tau*i/8;cone(s,"fern_crown",(0,1.85,0),(.62*math.cos(a),2.45,.62*math.sin(a)),.08,"fern")
 for i in range(5):ball(s,"seed_pod",(-.4+i*.2,.75,.35),(.07,.12,.06),"amber",1)
 rod(s,"wild_yam_vine",(.8,.2,0),(.8,2.2,0),.06,"leaf");base(s,"bark");save(s,"haumia")
def tawhirimatea():
 s=trimesh.Scene()
 for i in range(7):
  y=.3+i*.27;r=.7-i*.055;ring(s,"spiral_storm_band",(0,y,0),r,.07,"storm" if i%2 else "sky")
 ball(s,"wind_core",(0,1.45,0),(.28,.65,.25),"storm");face(s,2.22,"pearl")
 for side in [-1,1]:
  cone(s,"cloud_horn",(side*.18,2.4,0),(side*.62,2.8,0),.12,"foam")
  for j in range(3):cone(s,"gust_blade",(side*.35,1.5,0),(side*(.8+j*.08),1.8-j*.2,-.1),.07,"sky")
 for i in range(5):
  x=-.5+i*.25;cone(s,"lightning_bolt",(x,2.55,-.1),(x+.12,2.9,-.1),.045,"gold")
 base(s,"storm");save(s,"tawhirimatea")
def ruaumoko():
 s=trimesh.Scene();ball(s,"subterranean_magma_shell",(0,.75,0),(.72,.5,.5),"basalt");ball(s,"molten_core",(0,1.18,.1),(.38,.48,.34),"lava");face(s,1.95,"lava")
 for side in [-1,1]:
  rod(s,"rock_arm",(side*.4,1.35,0),(side*.82,.9,.12),.16,"basalt");cone(s,"magma_claw",(side*.82,.9,.12),(side*.95,.58,.2),.08,"lava")
 for i in range(8):
  a=math.tau*i/8;cone(s,"earthquake_spike",(.52*math.cos(a),.8,.52*math.sin(a)),(.78*math.cos(a),1.3,.78*math.sin(a)),.11,"basalt")
 ring(s,"tectonic_rift",(0,.4,0),.75,.06,"lava");base(s,"basalt");save(s,"ruaumoko")
def hina():
 s=trimesh.Scene();ball(s,"lunar_feminine_form",(0,1.2,0),(.38,.82,.28),"pearl");face(s,2.15,"white")
 for side in [-1,1]:
  rod(s,"flowing_arm",(side*.3,1.65,0),(side*.72,1.2,.12),.09,"white")
  cone(s,"moon_sash",(side*.2,1.2,-.05),(side*.8,.55,-.08),.07,"sky")
 ring(s,"full_moon_disc",(0,2.45,-.28),.72,.085,"pearl")
 for i in range(8):
  a=math.tau*i/8;ball(s,"moon_phase",( .5*math.cos(a),1.25+.5*math.sin(a),.25),(.08,.08,.04),"silver" if "silver" in P else "pearl",1)
 ball(s,"woven_tapa_cloth",(0,.62,0),(.46,.22,.34),"white");base(s,"pearl");save(s,"hina")
def pele():
 s=trimesh.Scene();ball(s,"volcanic_torso",(0,1.25,0),(.46,.68,.32),"lava");ball(s,"magma_skirt",(0,.68,0),(.62,.36,.4),"basalt");face(s,2.05,"coral")
 for side in [-1,1]:
  rod(s,"lava_arm",(side*.4,1.55,0),(side*.78,1.1,.12),.13,"lava");cone(s,"flame_finger",(side*.78,1.1,.12),(side*.92,1.55,.15),.07,"amber")
 for i in range(9):
  a=math.tau*i/9;cone(s,"eruption_flame",(0,1.8,0),(.68*math.cos(a),2.35+.15*math.sin(a),.1),.12,"red" if i%2 else "amber")
 ring(s,"lava_crown",(0,2.3,-.15),.55,.06,"gold");base(s,"lava");save(s,"pele")
def kanaloa():
 s=trimesh.Scene();ball(s,"octopus_mantle",(0,1.15,0),(.5,.42,.42),"ocean");ball(s,"abyssal_head",(0,1.95,.05),(.34,.35,.3),"lagoon")
 for i in range(8):
  a=math.tau*i/8;x=.42*math.cos(a);z=.42*math.sin(a);mid=(.82*math.cos(a),.85,.82*math.sin(a));end=(1.05*math.cos(a+.18),.18,1.05*math.sin(a+.18))
  rod(s,"cephalopod_tentacle", (x,1.05,z),mid,.095,"ocean");rod(s,"curling_tentacle",mid,end,.07,"lagoon")
  for j in range(3):ball(s,"suction_cup",(x+(mid[0]-x)*(j+1)/4,.96,z+(mid[2]-z)*(j+1)/4),(.045,.045,.045),"pearl",1)
 ring(s,"abyssal_orbit",(0,2.35,-.2),.58,.05,"gold");base(s,"ocean");save(s,"kanaloa")
def lono():
 s=trimesh.Scene();ball(s,"harvest_ritual_body",(0,1.05,0),(.55,.78,.38),"white");ball(s,"tapa_mantle",(0,1.45,-.04),(.66,.38,.4),"sand");face(s,2.12,"bone")
 for side in [-1,1]:
  rod(s,"ceremonial_arm",(side*.4,1.55,0),(side*.75,1.1,.15),.11,"white")
  ball(s,"hand",(side*.76,1.08,.16),(.12,.12,.1),"bone")
 ring(s,"crescent_crown",(0,2.55,-.05),.48,.065,"gold")
 rod(s,"harvest_staff",(.88,.15,0),(.88,2.45,0),.06,"wood")
 for i in range(5):cone(s,"gourd_rattle_leaf",(.88,1.1+i*.12,0),(.65,1.45+i*.12,.02),.06,"leaf")
 ball(s,"rain_gourd",(.88,2.5,0),(.18,.22,.16),"amber");base(s,"white");save(s,"lono")
def maui():
 s=trimesh.Scene();ball(s,"heroic_broad_torso",(0,1.35,0),(.52,.65,.36),"coral");ball(s,"strong_waist",(0,.78,0),(.48,.34,.32),"wood");face(s,2.08,"sand")
 for side in [-1,1]:
  rod(s,"hero_arm",(side*.42,1.65,0),(side*.8,1.15,.14),.15,"coral");ball(s,"grip",(side*.82,1.12,.15),(.13,.13,.12),"bone");rod(s,"bare_leg",(side*.22,.72,0),(side*.32,.12,.08),.14,"sand")
 rod(s,"jawbone_hook_handle",(.9,.2,0),(.9,1.65,0),.06,"wood");cone(s,"great_fishhook",(.9,1.6,0),(1.2,2.0,.02),.12,"bone");cone(s,"hook_tip",(1.2,2.0,.02),(.98,2.12,.02),.07,"bone")
 ring(s,"hero_manaia_circlet",(0,2.43,-.1),.42,.05,"gold")
 for i in range(5):ball(s,"tattoo_mark",(-.32+i*.16,1.45,.34),(.035,.12,.025),"obsidian",1)
 base(s,"wood");save(s,"maui")

BUILDERS=[tangaroa,tane,tu,rongo,haumia,tawhirimatea,ruaumoko,hina,pele,kanaloa,lono,maui]
for build in BUILDERS:build()
expected={"tangaroa","tane","tu","rongo","haumia","tawhirimatea","ruaumoko","hina","pele","kanaloa","lono","maui"}
actual={p.stem for p in OUT.glob("*.glb")}
assert actual==expected,(sorted(actual),sorted(expected))
print("Generated 12 bespoke Polynesian deity GLB models.")
