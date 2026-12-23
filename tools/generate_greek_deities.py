#!/usr/bin/env python3
"""Build twelve distinct Greek deity GLB sculpts for SceneView/Filament."""
from pathlib import Path
import math
import numpy as np
import trimesh

OUT = Path("app/src/main/assets/models/deities/greek")
OUT.mkdir(parents=True, exist_ok=True)
C = {
 "gold":[.88,.62,.16,1],"ivory":[.88,.82,.68,1],"bronze":[.48,.25,.10,1],
 "blue":[.08,.30,.68,1],"sea":[.03,.42,.55,1],"white":[.9,.92,.95,1],
 "red":[.62,.06,.08,1],"black":[.055,.065,.09,1],"purple":[.32,.10,.46,1],
 "green":[.13,.37,.18,1],"silver":[.62,.70,.78,1],"fire":[.98,.25,.035,1],
 "brown":[.24,.12,.055,1]
}
def add(s,n,m,c,metal=.35,rough=.42):
 m.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(
  baseColorFactor=C[c],metallicFactor=metal,roughnessFactor=rough))
 s.add_geometry(m,geom_name=n,node_name=n)
def ball(s,n,p,scale,c,metal=.25):
 m=trimesh.creation.icosphere(subdivisions=2,radius=1);m.apply_scale(scale);m.apply_translation(p);add(s,n,m,c,metal)
def rod(s,n,a,b,r,c,metal=.5):
 a=np.array(a,float);b=np.array(b,float);d=b-a
 m=trimesh.creation.cylinder(radius=r,height=np.linalg.norm(d),sections=12)
 m.apply_transform(trimesh.geometry.align_vectors([0,0,1],d));m.apply_translation((a+b)/2);add(s,n,m,c,metal)
def spike(s,n,a,b,r,c):
 a=np.array(a,float);b=np.array(b,float);d=b-a
 m=trimesh.creation.cone(radius=r,height=np.linalg.norm(d),sections=12)
 m.apply_transform(trimesh.geometry.align_vectors([0,0,1],d));m.apply_translation((a+b)/2);add(s,n,m,c,.5)
def block(s,n,p,sz,c,metal=.4):
 m=trimesh.creation.box(extents=sz);m.apply_translation(p);add(s,n,m,c,metal)
def ring(s,n,p,R,r,c,axis="y"):
 m=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=24,minor_sections=8)
 if axis=="y":m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]))
 if axis=="z":m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[0,1,0]))
 m.apply_translation(p);add(s,n,m,c,.65)
def body(s,skin,cloth,metal,build="athletic"):
 w={"athletic":.46,"broad":.58,"slim":.37,"stocky":.58,"regal":.42}[build]
 ball(s,"torso",(0,1.52,0),(w,.63,.27),cloth)
 ball(s,"breastplate",(0,1.76,.22),(w*.82,.30,.10),metal,.75)
 ball(s,"belt",(0,1.02,0),(w,.20,.27),metal,.7)
 for x in [-1,1]:
  x*=w*.48
  ball(s,"thigh",(x,.67,0),(.18,.39,.19),skin)
  ball(s,"greave",(x,.30,.04),(.16,.27,.18),metal,.7)
  ball(s,"foot",(x,.10,.12),(.18,.12,.28),metal)
  ball(s,"pauldron",(x*2,1.98,0),(.24,.22,.23),metal,.7)
  ball(s,"arm",(x*2.08,1.60,0),(.15,.42,.16),skin)
  ball(s,"bracer",(x*2.1,1.22,.04),(.14,.31,.15),metal,.7)
  ball(s,"hand",(x*2.1,.96,.04),(.12,.13,.12),skin)
 ball(s,"neck",(0,2.18,0),(.13,.18,.13),skin)
 ball(s,"head",(0,2.48,0),(.24,.30,.22),skin)
 ball(s,"hair",(0,2.70,-.02),(.26,.16,.24),metal)
 for x in [-.085,.085]:ball(s,"eye",(x,2.52,.20),(.03,.022,.015),"white")
def staff(s,x,y0,y1,c="gold",r=.045):
 rod(s,"staff",(x,y0,0),(x,y1,0),r,c,.75)
def deity(name,skin,cloth,metal,kind):
 s=trimesh.Scene()
 build={"zeus":"broad","hera":"regal","poseidon":"broad","athena":"athletic","ares":"broad","apollo":"slim","artemis":"slim","demeter":"regal","aphrodite":"slim","hermes":"slim","hephaistos":"stocky","hades":"broad"}[kind]
 body(s,skin,cloth,metal,build)
 if kind=="zeus":
  ring(s,"storm_crown",(0,2.88,0),.32,.06,"gold")
  for a in np.linspace(0,2*math.pi,8,endpoint=False):
   p=(.38*math.cos(a),2.88,.38*math.sin(a));spike(s,"crown_ray",p,(p[0]*1.35,3.32,p[2]*1.35),.06,"gold")
  pts=[(.70,2.25,0),(1.0,1.95,0),(.82,1.95,0),(1.10,1.48,0),(.64,1.82,0),(.83,1.82,0)]
  for a,b in zip(pts,pts[1:]):rod(s,"thunderbolt",a,b,.065,"fire")
  ring(s,"storm_aura",(0,2.55,-.4),.62,.035,"silver")
 elif kind=="hera":
  ball(s,"royal_train",(0,1.28,-.24),(.64,.86,.16),"purple")
  ring(s,"diadem",(0,2.88,0),.31,.055,"gold")
  for i in range(7):
   x=(i-3)*.17;ball(s,"peacock_plume",(x,2.02,-.48),(.10,.62,.045),"green")
   ball(s,"peacock_eye",(x,2.34,-.53),(.06,.08,.025),"blue")
  staff(s,.78,.55,2.25);ball(s,"sceptre_gem",(.78,2.30,0),(.14,.14,.14),"blue")
 elif kind=="poseidon":
  ball(s,"sea_beard",(0,2.25,.20),(.20,.24,.13),"white")
  for side in [-1,1]:
   for j in range(3):spike(s,"fin",(side*.5,1.5-j*.2,-.08),(side*(.92+j*.1),1.75-j*.22,-.1),.12,"sea")
  staff(s,.85,.25,2.68,"gold",.06)
  for x,y in [(.65,2.58),(.85,2.70),(1.05,2.58)]:
   rod(s,"trident_prong",(x,y,0),(x,3.03 if x==.85 else 2.92,0),.045,"gold")
   spike(s,"trident_tip",(x,2.92,0),(x,3.20 if x==.85 else 3.08,0),.06,"silver")
  ring(s,"tidal_halo",(0,2.9,-.2),.38,.05,"sea")
 elif kind=="athena":
  ball(s,"owl_helmet",(0,2.68,0),(.30,.22,.27),"gold",.8)
  spike(s,"helmet_crest",(0,2.8,-.04),(0,3.35,-.04),.13,"red")
  ring(s,"aegis_rim",(-.78,1.45,.04),.42,.065,"gold","z")
  ball(s,"aegis_shield",(-.78,1.45,.05),(.35,.35,.08),"blue",.7)
  ball(s,"owl_mask",(-.78,1.46,.14),(.18,.17,.04),"ivory")
  for x in [-.86,-.70]:ball(s,"owl_eye",(x,1.54,.19),(.05,.05,.02),"gold")
  staff(s,.82,.25,2.85,"silver");spike(s,"spearhead",(.82,2.72,0),(.82,3.18,0),.10,"silver")
 elif kind=="ares":
  ball(s,"war_mask",(0,2.48,.20),(.25,.27,.08),"black")
  for x in [-.23,.23]:spike(s,"helmet_horn",(x,2.68,0),(x*1.8,3.38,0),.13,"ivory")
  ball(s,"blood_cape",(0,1.4,-.38),(.62,.88,.08),"red")
  staff(s,.82,.25,2.7,"black",.065);spike(s,"war_spear",(.82,2.65,0),(.82,3.16,0),.12,"silver")
  for x in [-.62,.62]:spike(s,"armor_spike",(x,1.8,0),(x*1.45,2.25,0),.11,"black")
 elif kind=="apollo":
  ring(s,"solar_disc",(0,2.65,-.34),.56,.09,"gold")
  for a in np.linspace(0,2*math.pi,12,endpoint=False):
   rod(s,"sun_ray",(.62*math.cos(a),2.65+.62*math.sin(a),-.34),(.82*math.cos(a),2.65+.82*math.sin(a),-.34),.045,"gold")
  ring(s,"archers_bow",(.82,1.6,0),.50,.04,"gold","z")
  block(s,"lyre_body",(-.78,1.45,0),(.35,.42,.12),"gold")
  for y in [1.3,1.45,1.6,1.75,1.9]:rod(s,"lyre_string",(-.91,y,.08),(-.65,y,.08),.012,"silver")
 elif kind=="artemis":
  ring(s,"moon_circlet",(0,2.92,-.1),.34,.06,"silver")
  ball(s,"moon_shadow",(0,2.92,-.02),(.26,.28,.08),"black")
  staff(s,.78,.35,2.55,"silver",.04)
  for y in [1.1,1.35,1.6,1.85,2.1]:rod(s,"quiver_arrow",(.55,y,-.1),(.55,y+.28,-.1),.018,"gold")
  for side in [-1,1]:spike(s,"antler",(side*.20,2.64,0),(side*.58,3.28,0),.045,"gold")
 elif kind=="demeter":
  ball(s,"harvest_mantle",(0,1.3,-.25),(.66,.83,.17),"green")
  ring(s,"wheat_crown",(0,2.9,0),.29,.045,"gold")
  for x in [-.68,-.48,.48,.68]:
   rod(s,"wheat_stalk",(x,.8,.05),(x*1.15,2.28,.05),.025,"gold")
   for j in range(4):ball(s,"grain",(x*1.15+(j-1.5)*.045,1.83+j*.08,.05),(.04,.08,.035),"gold")
  rod(s,"cornucopia",(.72,.8,0),(1.05,1.85,0),.14,"gold")
  for i,c in enumerate(["red","green","fire"]):ball(s,"fruit",(1.0+i*.11,1.78+i*.06,.04),(.11,.11,.11),c)
 elif kind=="aphrodite":
  ball(s,"shell_mantle",(0,1.35,-.27),(.68,.82,.16),"sea")
  for x in np.linspace(-.58,.58,7):spike(s,"shell_ridge",(x,1.0,-.38),(x*1.15,2.0,-.4),.04,"ivory")
  ring(s,"beauty_halo",(0,2.84,0),.36,.045,"gold")
  ring(s,"mirror_frame",(.78,1.78,0),.28,.05,"gold","z")
  ball(s,"mirror_glass",(.78,1.78,.02),(.22,.22,.035),"blue",.15)
 elif kind=="hermes":
  for x in [-.28,.28]:
   ball(s,"winged_sandal",(x,.35,-.04),(.29,.08,.24),"white")
   spike(s,"sandal_feather",(x,.36,-.1),(x*2,.55,-.18),.07,"white")
  ball(s,"winged_cap",(0,2.72,0),(.27,.14,.23),"silver")
  for x in [-.22,.22]:spike(s,"cap_wing",(x,2.75,0),(x*2,3.18,0),.07,"white")
  staff(s,.76,.35,2.5,"gold")
  for y in [1.12,1.48,1.84]:ring(s,"caduceus_coil",(.76,y,0),.15,.025,"green","z")
  for side in [-1,1]:ball(s,"serpent_head",(.76+side*.13,2.0,0),(.08,.07,.07),"green")
 elif kind=="hephaistos":
  ball(s,"smith_apron",(0,1.32,.27),(.46,.64,.10),"red")
  block(s,"anvil",(.92,.93,0),(.52,.20,.32),"silver",.85)
  rod(s,"hammer_handle",(-.8,.85,0),(-.8,2.18,0),.075,"brown")
  block(s,"hammer_head",(-.8,2.25,0),(.55,.28,.32),"silver",.85)
  for i in range(6):ball(s,"forge_spark",(1.02+i*.06,1.45+i*.13,.18),(.07,.07,.07),"fire")
 elif kind=="hades":
  ball(s,"underworld_mantle",(0,1.4,-.28),(.70,.94,.14),"purple")
  ring(s,"obsidian_crown",(0,2.92,0),.34,.07,"silver")
  for x in [-.22,0,.22]:spike(s,"crown_spike",(x,2.9,0),(x,3.48,0),.085,"silver")
  staff(s,.82,.28,2.62,"silver",.05)
  for x in [.65,.99]:
   rod(s,"bident_fork",(x,2.55,0),(x,3.02,0),.05,"silver")
   spike(s,"bident_tip",(x,2.96,0),(x,3.25,0),.07,"purple")
  for i in range(3):ring(s,"soul_aura",(0,1.2+i*.42,-.48),.55+i*.12,.025,"purple")
 ring(s,"base_sig",(0,.025,0),.72,.035,metal)
 s.export(OUT/({"apollo":"apollon"}.get(kind,kind)+".glb"))
DEITIES=[
 ("Zeus","ivory","white","gold","zeus"),("Hera","ivory","purple","gold","hera"),
 ("Poseidon","sea","blue","silver","poseidon"),("Athena","ivory","blue","gold","athena"),
 ("Ares","bronze","red","black","ares"),("Apollo","ivory","white","gold","apollo"),
 ("Artemis","ivory","green","silver","artemis"),("Demeter","ivory","green","gold","demeter"),
 ("Aphrodite","ivory","white","gold","aphrodite"),("Hermes","ivory","blue","silver","hermes"),
 ("Hephaistos","bronze","black","bronze","hephaistos"),("Hades","black","black","silver","hades")]
for d in DEITIES: deity(*d)
print(f"Generated {len(DEITIES)} Greek deity GLB models in {OUT}")
