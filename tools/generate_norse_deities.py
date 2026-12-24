#!/usr/bin/env python3
"""Twelve bespoke Norse deity sculpts. Each recipe has its own anatomy and silhouette."""
from pathlib import Path
import math
import numpy as np
import trimesh

OUT=Path("app/src/main/assets/models/deities/norse")
OUT.mkdir(parents=True,exist_ok=True)
COL={
 "ice":[.48,.72,.82,1],"silver":[.65,.72,.82,1],"gold":[.88,.62,.18,1],
 "iron":[.12,.16,.22,1],"leather":[.25,.12,.07,1],"brown":[.28,.13,.055,1],"skin":[.72,.48,.32,1],
 "blue":[.06,.20,.42,1],"green":[.08,.32,.20,1],"purple":[.25,.12,.32,1],
 "bone":[.78,.72,.58,1],"fire":[.92,.20,.035,1],"red":[.55,.035,.045,1],
 "white":[.9,.88,.78,1],"black":[.025,.03,.05,1],"sea":[.025,.36,.48,1],
 "amber":[.95,.48,.04,1],
 "ivory":[.92,.88,.72,1]
}
def add(s,n,m,c,metal=.5):
 m.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(baseColorFactor=COL[c],metallicFactor=metal,roughnessFactor=.4))
 s.add_geometry(m,geom_name=n,node_name=n)
def ball(s,n,p,sc,c):
 m=trimesh.creation.icosphere(subdivisions=2,radius=1);m.apply_scale(sc);m.apply_translation(p);add(s,n,m,c)
def rod(s,n,a,b,r,c):
 a=np.array(a,float);b=np.array(b,float);v=b-a
 m=trimesh.creation.cylinder(radius=r,height=np.linalg.norm(v),sections=12)
 m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);add(s,n,m,c,.65)
def cone(s,n,a,b,r,c):
 a=np.array(a,float);b=np.array(b,float);v=b-a
 m=trimesh.creation.cone(radius=r,height=np.linalg.norm(v),sections=12)
 m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);add(s,n,m,c,.6)
def box(s,n,p,sc,c):
 m=trimesh.creation.box(extents=sc);m.apply_translation(p);add(s,n,m,c,.7)
def ring(s,n,p,R,r,c):
 m=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=28,minor_sections=9)
 m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]));m.apply_translation(p);add(s,n,m,c,.8)
def head(s,c="skin",y=2.45):
 ball(s,"skull",(0,y,0),(.25,.31,.23),c)
 ball(s,"jaw",(0,y-.20,.045),(.19,.16,.19),c)
 for x in (-.09,.09): ball(s,"eye",(x,y+.01,.205),(.035,.025,.018),"amber")
def base(s,c="iron"):
 ring(s,"carved_rune_plinth",(0,.035,0),.7,.035,c)
def save(s,name):
 p=OUT/(name+".glb");s.export(p)
 if not p.exists() or p.stat().st_size<2500: raise RuntimeError("Invalid Norse model "+name)

def odin():
 s=trimesh.Scene()
 ball(s,"cloak_body",(0,1.35,-.12),(.58,.95,.25),"purple")
 ball(s,"leather_torso",(0,1.78,.08),(.39,.55,.27),"leather");head(s,"skin",2.5)
 ball(s,"eye_patch",( -.09,2.52,.23),(.07,.06,.025),"black")
 for x in (-.35,.35): rod(s,"cloak_arm",(x,1.98,0),(x*1.9,1.12,.08),.13,"purple")
 for x in (-.25,.25): rod(s,"leg",(x,.85,0),(x*1.3,.12,.08),.14,"iron")
 # Raven mantle and Huginn/Muninn perched silhouettes
 for x in (-.62,.62):
  ball(s,"raven_body",(x,2.05,-.2),(.22,.14,.12),"black")
  cone(s,"raven_beak",(x,2.04,-.08),(x,1.96,.08),.055,"gold")
  for j in range(4): cone(s,"raven_feather",(x,2.08-j*.05,-.22),(x*1.55,2.35-j*.08,-.24),.045,"black")
 rod(s,"gungnir",( .82,.25,0),(.82,2.95,0),.045,"silver")
 cone(s,"spearhead",(.82,2.86,0),(.82,3.28,0),.11,"silver")
 ring(s,"wide_hat_brim",(0,2.78,0),.42,.045,"leather")
 cone(s,"wide_hat",(0,2.78,0),(0,3.22,-.05),.28,"purple")
 base(s);save(s,"odin")

def thor():
 s=trimesh.Scene()
 ball(s,"massive_chest",(0,1.78,0),(.68,.72,.43),"red")
 ball(s,"belted_waist",(0,1.12,0),(.57,.34,.36),"iron")
 head(s,"skin",2.55);ball(s,"beard",(0,2.28,.19),(.25,.24,.17),"red")
 for x in (-.48,.48):
  ball(s,"storm_pauldron",(x,2.12,0),(.32,.28,.32),"iron")
  rod(s,"thick_arm",(x,1.98,0),(x*1.8,1.18,.05),.21,"skin")
  ball(s,"gauntlet",(x*1.8,1.1,.05),(.22,.18,.2),"iron")
 for x in (-.32,.32):
  rod(s,"thunder_thigh",(x,1.0,0),(x,.48,0),.23,"red")
  rod(s,"greave",(x,.48,0),(x*1.1,.1,.08),.18,"iron")
 rod(s,"mjolnir_handle",(.9,.35,0),(.9,2.15,0),.10,"leather")
 box(s,"mjolnir_head",(.9,2.3,0),(.62,.42,.48),"silver")
 for z in (-.18,0,.18): box(s,"hammer_rune",(.9,2.3,z+.24),(.08,.14,.025),"blue")
 for x in (-1.0,1.0):
  for j in range(3): cone(s,"lightning",(x,1.2+j*.45,-.1),(x*.78,1.45+j*.45,-.1),.07,"ice")
 base(s);save(s,"thor")

def loki():
 s=trimesh.Scene()
 # Long serpentine lower body, narrow trickster torso, asymmetrical horns.
 for j in range(6):
  a=j*.34
  ball(s,"serpent_coil",(0,1.05-j*.12,-.12-j*.17),(.38-j*.025,.22,.25),"green")
 ball(s,"slender_torso",(0,1.95,.02),(.31,.53,.22),"green");head(s,"skin",2.62)
 for x in (-.22,.22):
  rod(s,"long_arm",(x,2.12,0),(x*2.2,1.38,.05),.085,"skin")
  ball(s,"gold_cuff",(x*2.2,1.38,.05),(.12,.12,.1),"gold")
 cone(s,"curved_horn",(-.16,2.83,0),(-.42,3.32,-.05),.09,"gold")
 cone(s,"curved_horn",(.16,2.83,0),(.42,3.12,-.05),.09,"gold")
 for side in (-1,1):
  ball(s,"serpent_eye",(side*.13,2.65,.2),(.04,.04,.025),"amber")
 rod(s,"serpent_staff",(.82,.35,0),(.82,2.55,0),.04,"gold")
 for j in range(3):
  ring(s,"snake_coil",(.82,1.55+j*.25,0),.15,.025,"green")
 ball(s,"snake_head",(.82,2.63,0),(.13,.10,.12),"green")
 base(s,"green");save(s,"loki")

def freyja():
 s=trimesh.Scene()
 ball(s,"valkyrie_armor",(0,1.62,0),(.42,.64,.27),"gold")
 ball(s,"breastplate",(0,1.72,.24),(.34,.38,.09),"silver");head(s,"skin",2.45)
 for x in (-.3,.3):
  rod(s,"arm",(x,1.98,0),(x*1.9,1.12,.05),.11,"skin")
  ball(s,"bracer",(x*1.9,1.18,.05),(.14,.20,.14),"gold")
  rod(s,"leg",(x*.65,.98,0),(x*.8,.12,.04),.13,"iron")
 # falcon cloak opens as two broad wings, not a humanoid cape
 for side in (-1,1):
  ball(s,"wing_root",(side*.38,1.95,-.1),(.24,.25,.16),"brown")
  for j in range(6):
   cone(s,"falcon_primary_feather",(side*.45,1.95-j*.10,-.1),(side*(.95+j*.12),2.25-j*.15,-.14),.095-j*.008,"brown")
 ring(s,"brisingamen",(0,1.55,.34),.22,.055,"gold")
 ring(s,"winged_diadem",(0,2.82,0),.34,.05,"gold")
 for side in (-1,1): cone(s,"diadem_wing",(side*.25,2.82,0),(side*.7,3.08,-.04),.07,"white")
 base(s,"gold");save(s,"freyja")

def freyr():
 s=trimesh.Scene()
 # Boar-headed fertility god with broad animal torso and branching antler crown.
 ball(s,"boar_barrel",(0,1.05,0),(.64,.48,.42),"brown")
 ball(s,"boar_neck",(0,1.48,.16),(.38,.42,.34),"brown")
 ball(s,"boar_head",(0,1.82,.33),(.34,.30,.34),"brown")
 ball(s,"snout",(0,1.72,.62),(.22,.14,.17),"skin")
 for x in (-.16,.16):
  cone(s,"tusk",(x,1.76,.55),(x*1.5,2.08,.63),.07,"ivory")
  ball(s,"boar_eye",(x,1.92,.56),(.045,.045,.03),"amber")
 for x in (-.42,.42):
  rod(s,"sturdy_leg",(x,.92,0),(x*1.1,.12,.08),.16,"brown")
  cone(s,"hoof",(x*1.1,.16,.08),(x*1.1,.05,.22),.12,"iron")
 for side in (-1,1):
  cone(s,"antler",(side*.18,2.0,.2),(side*.42,2.72,.12),.07,"gold")
  for j in range(3): cone(s,"antler_tine",(side*(.3+j*.05),2.35+j*.12,.12),(side*(.58+j*.1),2.55+j*.13,.08),.04,"gold")
 ball(s,"sun_disc",(0,2.5,-.28),(.35,.35,.08),"gold")
 base(s,"green");save(s,"freyr")

def tyr():
 s=trimesh.Scene()
 ball(s,"war_torso",(0,1.72,0),(.48,.68,.3),"iron");head(s,"skin",2.5)
 box(s,"single_shoulder_guard",(-.42,2.05,0),(.42,.34,.38),"silver")
 # One arm only: missing right hand is a defining silhouette, not an accidental omission.
 rod(s,"left_arm",(-.4,1.98,0),(-.88,1.15,.05),.14,"skin")
 ball(s,"left_gauntlet",(-.88,1.1,.05),(.16,.18,.15),"silver")
 for x in (-.27,.27):
  rod(s,"armored_leg",(x,.98,0),(x,.12,.04),.17,"iron")
 box(s,"rune_belt",(0,1.18,.29),(.72,.18,.08),"red")
 rod(s,"oath_sword",(.82,.3,0),(.82,2.5,0),.06,"silver")
 cone(s,"sword_tip",(.82,2.4,0),(.82,3.0,0),.12,"silver")
 rod(s,"crossguard",(.52,2.0,0),(1.12,2.0,0),.07,"gold")
 ring(s,"oath_ring",(0,2.88,0),.30,.04,"gold")
 base(s);save(s,"tyr")

def heimdall():
 s=trimesh.Scene()
 ball(s,"watcher_torso",(0,1.62,0),(.4,.62,.27),"white");head(s,"skin",2.42)
 for x in (-.32,.32):
  rod(s,"arm",(x,1.95,0),(x*1.8,1.2,.04),.11,"white")
  rod(s,"leg",(x*.55,.98,0),(x*.7,.12,.04),.13,"silver")
 # Rainbow arc is an architectural back halo with seven colored segments.
 colors=["red","fire","gold","green","ice","blue","purple"]
 for i,c in enumerate(colors):
  a1=math.pi*i/7;a2=math.pi*(i+1)/7
  p1=(.68*math.cos(a1),1.85+.68*math.sin(a1),-.28)
  p2=(.68*math.cos(a2),1.85+.68*math.sin(a2),-.28)
  rod(s,"bifrost_arc",p1,p2,.055,c)
 rod(s,"gjallarhorn",( .78,.45,0),(.78,2.3,0),.08,"gold")
 cone(s,"horn_bell",(.78,2.15,0),(.78,2.65,0),.22,"gold")
 ring(s,"watcher_crown",(0,2.8,0),.32,.045,"silver")
 base(s,"ice");save(s,"heimdall")

def frigg():
 s=trimesh.Scene()
 ball(s,"royal_gown",(0,1.25,-.08),(.58,.9,.28),"blue")
 ball(s,"queen_torso",(0,1.92,.02),(.4,.52,.25),"purple");head(s,"skin",2.55)
 for x in (-.34,.34):
  rod(s,"sleeved_arm",(x,2.05,0),(x*1.8,1.38,.08),.14,"blue")
  ball(s,"gold_cuff",(x*1.8,1.38,.08),(.15,.13,.13),"gold")
 # Spindle and thread are clearly readable props.
 rod(s,"spindle",( .82,.65,0),(.82,2.48,0),.035,"gold")
 cone(s,"spindle_tip",(.82,2.4,0),(.82,2.78,0),.07,"gold")
 for j in range(5): rod(s,"golden_thread",(.82,1.0+j*.22,.05),(.45,1.15+j*.22,.05),.012,"amber")
 ring(s,"queen_crown",(0,3.0,0),.37,.06,"gold")
 for x in (-.22,0,.22): cone(s,"crown_point",(x,3.0,0),(x,3.42+(0.1 if x==0 else 0),0),.06,"gold")
 base(s,"purple");save(s,"frigg")

def baldr():
 s=trimesh.Scene()
 ball(s,"radiant_torso",(0,1.65,0),(.38,.62,.25),"white");head(s,"skin",2.45)
 for x in (-.28,.28):
  rod(s,"arm",(x,1.95,0),(x*1.9,1.15,.05),.10,"white")
  rod(s,"leg",(x*.55,.98,0),(x*.7,.12,.04),.12,"white")
 ring(s,"solar_aureole",(0,2.55,-.34),.68,.06,"gold")
 for i in range(16):
  a=math.tau*i/16
  cone(s,"sunray",(.68*math.cos(a),2.55+.68*math.sin(a),-.34),
       (.93*math.cos(a),2.55+.93*math.sin(a),-.34),.05,"gold")
 rod(s,"sun_blade",(.82,.35,0),(.82,2.4,0),.045,"gold")
 cone(s,"blade",( .82,2.28,0),(.82,3.02,0),.10,"white")
 base(s,"gold");save(s,"baldr")

def hel():
 s=trimesh.Scene()
 # Vertical split: living flesh on one side, exposed bone and underworld veil on the other.
 ball(s,"living_half",(-.16,1.55,0),(.27,.72,.28),"skin")
 ball(s,"dead_half",(.17,1.55,0),(.27,.72,.28),"bone")
 ball(s,"split_skull",(0,2.38,0),(.27,.30,.23),"bone")
 ball(s,"living_cheek",(-.12,2.33,.18),(.13,.14,.07),"skin")
 ball(s,"empty_socket",(.12,2.42,.20),(.07,.07,.03),"black")
 for y in (1.35,1.52,1.69,1.86): rod(s,"exposed_rib",(0,y,.24),(.28,y,.20),.035,"bone")
 for x in (-.35,.35):
  rod(s,"arm",(x,1.92,0),(x*1.9,1.08,.05),.10,"bone")
  rod(s,"leg",(x*.45,.95,0),(x*.5,.12,.04),.14,"black")
 ball(s,"veil_left",(-.48,1.35,-.24),(.23,.95,.07),"purple")
 ball(s,"veil_right",(.48,1.35,-.24),(.23,.95,.07),"black")
 ring(s,"underworld_crown",(0,2.85,0),.33,.05,"silver")
 for x in (-.2,0,.2): cone(s,"crown_spike",(x,2.85,0),(x,3.34,0),.07,"silver")
 base(s,"black");save(s,"hel")

def njord():
 s=trimesh.Scene()
 # Fish-tailed sea lord with broad fins and layered wave mantle.
 ball(s,"pelagic_tail",(0,.88,-.18),(.43,.58,.68),"sea")
 cone(s,"tail_fin",(0,.65,-.65),(0,.48,-1.45),.38,"ice")
 for side in (-1,1):
  ball(s,"pectoral_fin",(side*.52,1.18,-.16),(.38,.12,.42),"blue")
  for j in range(4): cone(s,"fin_ray",(side*.5,1.2,-.12-j*.1),(side*(.95+j*.06),1.35-j*.12,-.25-j*.1),.045,"silver")
 ball(s,"sea_torso",(0,1.75,.05),(.44,.55,.28),"sea");head(s,"skin",2.48)
 ball(s,"sea_beard",(0,2.24,.2),(.24,.23,.14),"white")
 for x in (-.35,.35): rod(s,"arm",(x,1.98,0),(x*1.8,1.3,.05),.12,"sea")
 rod(s,"anchor_shaft",(.9,.3,0),(.9,2.15,0),.07,"iron")
 for x in (.58,.9,1.22): cone(s,"anchor_fluke",(x,2.12,0),(x,1.72,.02),.10,"silver")
 rod(s,"anchor_crossbar",(.62,2.05,0),(1.18,2.05,0),.07,"iron")
 ring(s,"tidal_crown",(0,2.85,0),.38,.05,"silver")
 base(s,"sea");save(s,"njord")

def surtr():
 s=trimesh.Scene()
 # Towering fire giant with volcanic plates, molten fissures and flame crest.
 ball(s,"lava_core",(0,1.65,0),(.68,.82,.42),"red")
 ball(s,"obsidian_chest",(0,1.85,.22),(.48,.50,.23),"black")
 head(s,"fire",2.75)
 for x in (-.52,.52):
  ball(s,"volcanic_pauldron",(x,2.18,0),(.34,.32,.34),"iron")
  rod(s,"giant_arm",(x,1.98,0),(x*1.7,1.08,.05),.22,"fire")
  ball(s,"molten_fist",(x*1.7,1.0,.05),(.24,.22,.22),"amber")
  rod(s,"colossus_leg",(x*.35,.98,0),(x*.42,.10,.04),.26,"black")
 for i in range(9):
  x=(i-4)*.13
  cone(s,"flame_crown",(x,2.95,0),(x*1.35,3.55+(.2 if i%2 else 0),-.04),.10,"fire")
 for x in (-.3,0,.3):
  cone(s,"lava_spine",(x,2.3,-.25),(x*1.4,2.9,-.35),.08,"amber")
 rod(s,"flame_greatsword",(.98,.25,0),(.98,2.65,0),.12,"iron")
 cone(s,"burning_blade",(.98,2.4,0),(.98,3.45,0),.26,"fire")
 for i in range(5): ball(s,"molten_rune",((i-2)*.18,1.55,.43),(.05,.07,.025),"amber")
 base(s,"fire");save(s,"surtr")

RECIPES=[odin,thor,loki,freyja,freyr,tyr,heimdall,frigg,baldr,hel,njord,surtr]
if __name__=="__main__":
 for build in RECIPES: build()
 if len(list(OUT.glob("*.glb")))!=12: raise RuntimeError("Expected 12 unique Norse GLBs")
 print("Generated 12 individually sculpted Norse deity models.")
