#!/usr/bin/env python3
"""Twelve Celtic deities: bespoke silhouettes, anatomy and mythic regalia."""
from pathlib import Path
import math
import numpy as np
import trimesh
OUT=Path("app/src/main/assets/models/deities/celtic")
OUT.mkdir(parents=True,exist_ok=True)
for p in OUT.glob("*.glb"):p.unlink()
P={"jade":[.08,.38,.25,1],"ivory":[.9,.85,.7,1],"cinnabar":[.65,.045,.055,1],"silver":[.65,.74,.8,1],"gold":[.9,.63,.16,1],"black":[.025,.035,.04,1],"earth":[.24,.17,.09,1],"blue":[.035,.2,.34,1],"fire":[.95,.25,.025,1],"bone":[.76,.7,.56,1],"white":[.9,.9,.82,1],"green":[.13,.3,.16,1]}
def add(s,n,m,c,metal=.5):
 m.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(baseColorFactor=P[c],metallicFactor=metal,roughnessFactor=.42));s.add_geometry(m,geom_name=n,node_name=n)
def ball(s,n,p,sc,c):
 m=trimesh.creation.icosphere(subdivisions=2);m.apply_scale(sc);m.apply_translation(p);add(s,n,m,c)
def rod(s,n,a,b,r,c):
 a=np.array(a,float);b=np.array(b,float);v=b-a;m=trimesh.creation.cylinder(radius=r,height=np.linalg.norm(v),sections=12);m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);add(s,n,m,c,.65)
def cone(s,n,a,b,r,c):
 a=np.array(a,float);b=np.array(b,float);v=b-a;m=trimesh.creation.cone(radius=r,height=np.linalg.norm(v),sections=12);m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);add(s,n,m,c,.6)
def ring(s,n,p,R,r,c):
 m=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=24,minor_sections=8);m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]));m.apply_translation(p);add(s,n,m,c,.7)
def box(s,n,p,sc,c):
 m=trimesh.creation.box(extents=sc);m.apply_translation(p);add(s,n,m,c,.65)
def head(s,c="ivory",y=2.4):
 ball(s,"sculpted_head",(0,y,0),(.27,.32,.24),c)
 ball(s,"jaw",(0,y-.18,.06),(.19,.15,.17),c)
 for x in (-.1,.1):ball(s,"eyes",(x,y+.01,.22),(.035,.025,.02),"gold")
def base(s,c="earth"):ring(s,"carved_stone_base",(0,.05,0),.7,.045,c)
def save(s,n):
 p=OUT/(n+".glb");s.export(p)
 if not p.is_file() or p.stat().st_size<2500:raise RuntimeError("Bad Celtic GLB "+n)
def dagda():
 s=trimesh.Scene()
 # Massive druid, oversized belly and shoulders, with a club cut from an oak trunk.
 ball(s,"great_druid_belly",(0,1.45,0),(.66,.65,.43),"earth");ball(s,"mantled_chest",(0,1.98,0),(.48,.45,.34),"jade");head(s,"ivory",2.55)
 for x in (-.42,.42):
  rod(s,"thick_arm",(x,2,.0),(x*1.85,1.05,.08),.2,"earth");ball(s,"hand",(x*1.85,.98,.08),(.22,.2,.2),"ivory")
  rod(s,"short_leg",(x*.4,.95,0),(x*.48,.12,0),.2,"green")
 rod(s,"gnarled_oak_club",(.95,.12,0),(.8,2.7,0),.18,"earth")
 for y in (2.1,2.35,2.55):ball(s,"club_knot",(.8,y,0),(.23,.18,.2),"jade")
 ring(s,"oak_leaf_halo",(0,2.5,-.35),.75,.05,"gold");base(s);save(s,"dagda")
def morrigan():
 s=trimesh.Scene()
 ball(s,"war_sorceress_torso",(0,1.65,0),(.38,.6,.25),"black");head(s,"ivory",2.45)
 ball(s,"raven_beak",(0,2.4,.24),(.09,.12,.16),"black")
 for side in (-1,1):
  # Broad layered raven wings form a wide black silhouette.
  for j in range(5):
   cone(s,"raven_flight_feather",(side*.28,2-j*.17,-.05),(side*(.8+j*.12),2.65-j*.22,-.12),.13-j*.012,"black")
  rod(s,"arm",(side*.32,1.95,0),(side*.7,1.15,.04),.1,"ivory")
  rod(s,"leg",(side*.18,.98,0),(side*.22,.12,0),.12,"black")
 ring(s,"battlefield_omen_halo",(0,2.5,-.35),.82,.05,"cinnabar")
 for x in (-.22,.22):ball(s,"blood_red_eye",(x,2.48,.2),(.045,.04,.025),"cinnabar")
 base(s,"black");save(s,"morrigan")
def lugh():
 s=trimesh.Scene()
 ball(s,"radiant_warrior_torso",(0,1.65,0),(.43,.62,.27),"cinnabar");head(s,"ivory",2.48)
 for x in (-.34,.34):
  rod(s,"arm",(x,2,0),(x*1.9,1.2,.03),.12,"ivory")
  rod(s,"leg",(x*.5,.98,0),(x*.6,.12,0),.14,"jade")
 # Solar spear and layered rays, Lugh's defining weapon.
 rod(s,"spear_shaft",(.85,.2,0),(.85,2.65,0),.055,"silver")
 cone(s,"spear_of_light",(.85,2.45,0),(.85,3.2,0),.15,"gold")
 for i in range(8):
  a=math.tau*i/8;cone(s,"sun_ray",(.85+.12*math.cos(a),2.9,.12*math.sin(a)),(.85+.45*math.cos(a),2.9+.45*math.sin(a),.12*math.sin(a)),.045,"fire")
 ring(s,"solar_circlet",(0,2.65,-.3),.55,.045,"gold");base(s,"cinnabar");save(s,"lugh")
def brigid():
 s=trimesh.Scene()
 # A triple spiral of water and flame surrounds a slender hearth goddess.
 ball(s,"hearth_goddess_body",(0,1.65,0),(.34,.58,.23),"ivory");head(s,"ivory",2.45)
 ball(s,"flame_crown",(0,2.78,0),(.3,.18,.2),"fire")
 for x in (-.3,.3):
  rod(s,"arm",(x,2,0),(x*1.8,1.3,.04),.1,"ivory")
  for j in range(3):cone(s,"flame_mantle",(x*1.2,1.65+j*.18,-.08),(x*1.8,1.9+j*.18,-.1),.1,"fire")
  rod(s,"leg",(x*.45,.98,0),(x*.55,.12,0),.1,"jade")
 for i in range(3):
  a=math.tau*i/3;ring(s,"triple_sacred_spiral",(.45*math.cos(a),1.6,.45*math.sin(a)),.22,.035,"gold")
 ball(s,"eternal_hearth",(0,.55,0),(.34,.18,.3),"fire");base(s,"jade");save(s,"brigid")
def cernunnos():
 s=trimesh.Scene()
 # Antlered lord: digitigrade legs, hoof feet, and branching antlers.
 ball(s,"wildwood_ribcage",(0,1.65,0),(.42,.55,.27),"earth");head(s,"bone",2.42)
 for side in (-1,1):
  rod(s,"digitigrade_thigh",(side*.2,1.1,0),(side*.34,.55,-.03),.14,"earth")
  rod(s,"hock",(side*.34,.55,-.03),(side*.38,.15,.05),.09,"bone")
  ball(s,"cloven_hoof",(side*.38,.1,.1),(.15,.12,.22),"black")
  rod(s,"antler_trunk",(side*.14,2.62,0),(side*.36,3.05,-.02),.075,"bone")
  for j in range(3):
   cone(s,"antler_tine",(side*(.3+j*.04),2.9+j*.05,-.02),(side*(.45+j*.13),3.22+j*.04,-.02),.045,"bone")
 ring(s,"serpent_torque",(0,1.85,.3),.34,.055,"gold")
 ball(s,"sacred_serpent",(0,1.1,.38),(.4,.1,.1),"jade");base(s,"earth");save(s,"cernunnos")
def nuada():
 s=trimesh.Scene()
 ball(s,"silver_king_cuirass",(0,1.65,0),(.43,.62,.27),"cinnabar");head(s,"ivory",2.48)
 for x in (-.34,.34):
  rod(s,"arm",(x,2,0),(x*1.8,1.2,.05),.12,"ivory")
  rod(s,"leg",(x*.5,.98,0),(x*.6,.12,0),.14,"earth")
 # One unmistakable articulated silver prosthetic hand.
 rod(s,"silver_forearm",(-.5,1.65,.05),(-.78,1.15,.05),.12,"silver")
 ball(s,"silver_palm",(-.8,1.1,.08),(.15,.13,.09),"silver")
 for i in range(5):
  a=(i-2)*.22;rod(s,"silver_finger",(-.8+a,1.08,.12),(-.82+a*1.3,.82,.12),.035,"silver")
 rod(s,"royal_sword",(.82,.2,0),(.82,2.6,0),.055,"silver")
 cone(s,"sword_tip",(.82,2.4,0),(.82,3.05,0),.13,"silver")
 ring(s,"kingly_torque",(0,2.65,-.3),.58,.05,"gold");base(s,"cinnabar");save(s,"nuada")
def manannan():
 s=trimesh.Scene()
 # Sea lord with flowing cloak, fish-tail lower body and trident.
 ball(s,"oceanic_torso",(0,1.8,0),(.4,.5,.26),"blue");head(s,"ivory",2.5)
 ball(s,"sea_crown",(0,2.82,0),(.36,.14,.24),"silver")
 for side in (-1,1):
  for j in range(4):
   cone(s,"sea_cloak_streamer",(side*.25,2.15-j*.2,-.08),(side*(.65+j*.12),1.9-j*.18,-.22),.12,"jade")
  rod(s,"arm",(side*.3,2,0),(side*.75,1.2,.05),.11,"ivory")
 # Lower half is a spiralling fish tail rather than legs.
 for j in range(5):ball(s,"fish_tail_segment",(.12*math.sin(j),1.25-j*.17,-.12-j*.12),(.25,.17,.24),"blue")
 cone(s,"tail_fin",(0,.48,-.62),(-.3,.12,-.95),.2,"jade")
 rod(s,"sea_trident",(.9,.2,0),(.9,2.6,0),.055,"silver")
 for x in (-.18,0,.18):cone(s,"trident_prong",(.9+x,2.45,0),(.9+x*1.5,2.95-(abs(x)*1.5),0),.06,"silver")
 base(s,"blue");save(s,"manannan")
def aengus():
 s=trimesh.Scene()
 ball(s,"dreaming_youth",(0,1.7,0),(.32,.53,.2),"ivory");head(s,"ivory",2.5)
 # Floating doves and harp make the dream deity distinct.
 for side in (-1,1):
  for j in range(3):
   ball(s,"dove_body",(side*(.65+j*.18),2.1+j*.2,-.1),(.18,.09,.08),"white")
   cone(s,"dove_wing",(side*(.65+j*.18),2.13+j*.2,-.05),(side*(.85+j*.18),2.35+j*.2,-.08),.06,"white")
 rod(s,"harp_pillar",(.75,.55,0),(.75,2.2,0),.055,"gold")
 rod(s,"harp_arch",(.75,2.2,0),(1.2,1.8,0),.06,"gold")
 for j in range(6):rod(s,"harp_string",(.78+j*.045,.65,.05),(1.12-j*.045,1.95,.05),.012,"silver")
 ring(s,"dream_halo",(0,2.7,-.3),.52,.04,"gold")
 base(s,"ivory");save(s,"aengus")
def danu():
 s=trimesh.Scene()
 # Primordial mother as a colossal earth-dragon with mountain ridges.
 ball(s,"earth_dragon_core",(0,1.35,0),(.68,.62,.42),"earth")
 for j in range(6):
  ball(s,"mountain_back_spine",(0,1.75-j*.12,-.15-j*.1),(.22,.22,.24),"jade")
 ball(s,"dragon_neck",(0,2.0,.12),(.3,.5,.28),"cinnabar")
 ball(s,"dragon_head",(0,2.4,.25),(.32,.25,.3),"jade")
 for side in (-1,1):
  cone(s,"earth_horn",(side*.18,2.55,.15),(side*.48,2.95,.08),.1,"gold")
  rod(s,"forelimb",(side*.42,1.65,0),(side*.8,.85,.05),.16,"earth")
  ball(s,"claw",(side*.8,.82,.05),(.18,.14,.17),"ivory")
 ring(s,"mother_earth_crown",(0,2.65,-.3),.75,.06,"gold")
 base(s,"earth");save(s,"danu")
def epona():
 s=trimesh.Scene()
 # Equine goddess: full horse body, four legs and a crowned human upper torso.
 ball(s,"mare_barrel",(0,.95,-.1),(.72,.38,.38),"ivory")
 ball(s,"horse_neck",(0,1.4,.18),(.28,.55,.28),"ivory");ball(s,"mare_head",(0,1.85,.25),(.24,.28,.23),"ivory")
 for side in (-1,1):
  for x in (-.48,.48):rod(s,"horse_leg",(x,.92,-.05),(x*1.1,.12,.03),.095,"cinnabar")
 ball(s,"goddess_torso",(0,2.05,-.05),(.34,.42,.23),"jade");head(s,"ivory",2.55)
 for x in (-.28,.28):rod(s,"arm",(x,2.18,0),(x*1.9,1.75,.05),.09,"ivory")
 for j in range(5):cone(s,"mane",(0,1.8+j*.13,.43),(0,1.95+j*.13,.58),.07,"cinnabar")
 ring(s,"bridle_halo",(0,2.65,-.3),.55,.04,"gold")
 base(s,"ivory");save(s,"epona")
def belenos():
 s=trimesh.Scene()
 # Sun wheel deity: a long coiling serpent with solar wheel emerging from its chest.
 for j in range(7):
  a=j*.55;ball(s,"solar_serpent_coil",(.38*math.sin(a),1.35-j*.12,-.15-j*.08),(.34,.19,.23),"ivory")
 ball(s,"serpent_head",(0,2.25,.12),(.32,.25,.25),"cinnabar")
 for side in (-1,1):cone(s,"serpent_horn",(side*.15,2.4,.1),(side*.42,2.8,.08),.07,"gold")
 ring(s,"great_sun_wheel",(0,1.6,.28),.72,.09,"gold")
 for i in range(12):
  a=math.tau*i/12;rod(s,"wheel_spoke",(.72*math.cos(a),1.6+.72*math.sin(a),.28),(.25*math.cos(a),1.6+.25*math.sin(a),.28),.035,"cinnabar")
 ball(s,"solar_core",(0,1.6,.3),(.22,.22,.1),"fire")
 base(s,"gold");save(s,"belenos")
def balor():
 s=trimesh.Scene()
 # Fomorian giant with a sealed, oversized destructive eye.
 ball(s,"fomorian_hunch",(0,1.55,0),(.68,.72,.42),"cinnabar")
 ball(s,"cyclopean_skull",(0,2.4,.04),(.43,.38,.34),"earth")
 ball(s,"single_evil_eye",(0,2.42,.34),(.23,.18,.1),"fire")
 ring(s,"eyelid_iron_ring",(0,2.42,.38),.29,.055,"silver")
 for side in (-1,1):
  rod(s,"massive_arm",(side*.52,1.95,0),(side*1.0,1.0,.04),.23,"earth")
  ball(s,"fist",(side*1.0,.92,.04),(.26,.24,.22),"cinnabar")
  rod(s,"uneven_leg",(side*.3,.98,0),(side*.4,.12,0),.25,"earth")
 # Broken crown and stone spikes create a jagged, asymmetrical outline.
 for i in range(7):
  x=(i-3)*.13;cone(s,"broken_crown_spike",(x,2.68,0),(x+(i%2)*.12,3.2-(i%3)*.12,-.04),.08,"bone")
 ring(s,"eye_seal",(0,2.42,-.3),.65,.04,"gold")
 base(s,"earth");save(s,"balor")
RECIPES=[dagda,morrigan,lugh,brigid,cernunnos,nuada,manannan,aengus,danu,epona,belenos,balor]
if len(RECIPES)!=12:raise RuntimeError("Expected 12 Celtic deity recipes")
for f in RECIPES:f()
if len(list(OUT.glob("*.glb")))!=12:raise RuntimeError("Expected exactly 12 Celtic GLBs")
print("Generated 12 individually sculpted Celtic deity models.")
