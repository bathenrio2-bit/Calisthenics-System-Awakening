#!/usr/bin/env python3
"""Twelve individually sculpted kami, yokai-shaped divinities and legendary figures."""
from pathlib import Path
import math
import numpy as np
import trimesh

OUT=Path("app/src/main/assets/models/deities/japan")
OUT.mkdir(parents=True,exist_ok=True)
# Remove earlier placeholder/duplicate exports so this generator owns exactly these 12 files.
for old_model in OUT.glob("*.glb"):
    old_model.unlink()
C={
"lacquer":[.12,.025,.035,1],"gold":[.9,.62,.12,1],"ivory":[.88,.82,.67,1],
"jade":[.08,.38,.28,1],"indigo":[.09,.12,.32,1],"white":[.9,.91,.86,1],
"red":[.68,.045,.055,1],"black":[.025,.03,.045,1],"silver":[.58,.68,.75,1],
"skin":[.72,.47,.32,1],"blue":[.035,.25,.52,1],"purple":[.32,.12,.42,1],
"orange":[.92,.28,.035,1],"teal":[.03,.43,.43,1],"wood":[.3,.14,.065,1],
"pink":[.82,.35,.47,1],"green":[.12,.34,.14,1],"smoke":[.3,.34,.39,1]
}
def add(s,n,m,c,metal=.5):
 m.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(baseColorFactor=C[c],metallicFactor=metal,roughnessFactor=.4))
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
 m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);add(s,n,m,c,.62)
def ring(s,n,p,R,r,c):
 m=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=28,minor_sections=9)
 m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]));m.apply_translation(p);add(s,n,m,c,.8)
def box(s,n,p,sc,c):
 m=trimesh.creation.box(extents=sc);m.apply_translation(p);add(s,n,m,c,.7)
def head(s,c="skin",y=2.42):
 ball(s,"face",(0,y,0),(.24,.30,.22),c)
 for x in (-.09,.09):ball(s,"eye",(x,y+.01,.195),(.035,.025,.02),"gold")
 ball(s,"chin",(0,y-.20,.04),(.16,.12,.16),c)
def base(s,c="black"):
 ring(s,"shrine_base",(0,.035,0),.68,.035,c)
def save(s,n):
 p=OUT/(n+".glb");s.export(p)
 if not p.exists() or p.stat().st_size<2500:raise RuntimeError("Bad sculpt "+n)

def amaterasu():
 s=trimesh.Scene()
 ball(s,"sun_robe",(0,1.35,-.1),(.54,.91,.28),"white")
 ball(s,"sun_cuirass",(0,1.85,.08),(.39,.48,.26),"gold");head(s,"skin",2.5)
 for x in (-.34,.34):
  rod(s,"sleeve",(x,2.0,0),(x*1.9,1.25,.04),.16,"white")
  ball(s,"sun_cuff",(x*1.9,1.25,.04),(.17,.13,.14),"gold")
 ring(s,"solar_mirror",(0,2.55,-.25),.56,.075,"gold")
 ball(s,"mirror_face",(0,2.55,-.18),(.37,.37,.06),"white")
 for i in range(16):
  a=math.tau*i/16
  cone(s,"sunray",(.56*math.cos(a),2.55+.56*math.sin(a),-.25),(.82*math.cos(a),2.55+.82*math.sin(a),-.25),.055,"gold")
 for x in (-.2,.2):rod(s,"leg",(x,.85,0),(x,.12,.02),.13,"white")
 base(s,"gold");save(s,"amaterasu")

def tsukuyomi():
 s=trimesh.Scene()
 ball(s,"mooncloak",(0,1.4,-.08),(.52,.9,.27),"indigo")
 ball(s,"moonarmor",(0,1.85,.06),(.39,.46,.24),"silver");head(s,"white",2.48)
 for x in (-.32,.32):
  rod(s,"sleeve",(x,2,0),(x*1.9,1.25,.05),.13,"indigo")
  rod(s,"leg",(x*.6,.9,0),(x*.7,.12,.03),.13,"black")
 ring(s,"crescent_frame",(0,2.72,-.25),.62,.06,"silver")
 # Dark disc with crescent overlay
 ball(s,"moon_disc",(0,2.72,-.2),(.38,.38,.07),"indigo")
 ball(s,"moon_glow",(.16,2.78,-.1),(.29,.31,.06),"white")
 ball(s,"eclipse_shadow",(.25,2.82,-.04),(.28,.31,.07),"indigo")
 rod(s,"moon_sword",(.82,.3,0),(.82,2.5,0),.045,"silver")
 cone(s,"moon_blade",(.82,2.4,0),(.82,3.0,0),.10,"white")
 base(s,"indigo");save(s,"tsukuyomi")

def susanoo():
 s=trimesh.Scene()
 ball(s,"storm_torso",(0,1.65,0),(.55,.69,.34),"blue")
 ball(s,"storm_chest",(0,1.85,.24),(.42,.42,.16),"silver");head(s,"skin",2.5)
 ball(s,"wild_hair",(0,2.78,-.02),(.42,.26,.28),"white")
 for side in (-1,1):
  rod(s,"muscular_arm",(side*.4,2,0),(side*.85,1.15,.05),.18,"skin")
  ball(s,"storm_fist",(side*.85,1.1,.05),(.2,.2,.18),"blue")
  rod(s,"leg",(side*.25,.98,0),(side*.3,.12,.03),.19,"black")
 # Eight branching storm streams and a curved dragon-like sword.
 for i in range(8):
  x=(i-3.5)*.11
  cone(s,"storm_spike",(x,2.35,-.2),(x*1.6,2.95+(.15 if i%2 else 0),-.22),.08,"blue")
 rod(s,"kusanagi_hilt",(.95,.3,0),(.95,2.05,0),.055,"lacquer")
 cone(s,"curved_sword",(.95,1.9,0),(1.15,2.85,.03),.13,"silver")
 ring(s,"storm_ring",(0,2.3,-.4),.72,.035,"blue")
 base(s,"blue");save(s,"susanoo")

def inari():
 s=trimesh.Scene()
 # Fox deity with digitigrade legs, muzzle, ears and multiple tails.
 ball(s,"fox_body",(0,1.28,0),(.43,.58,.29),"white")
 ball(s,"fox_neck",(0,1.85,.08),(.26,.34,.24),"white")
 ball(s,"fox_head",(0,2.22,.12),(.25,.24,.22),"white")
 cone(s,"fox_muzzle",(0,2.12,.26),(0,2.02,.52),.12,"white")
 for x in (-.17,.17):
  cone(s,"fox_ear",(x,2.35,.03),(x*1.4,2.83,.02),.10,"white")
  ball(s,"fox_eye",(x*.7,2.24,.30),(.035,.035,.025),"red")
  rod(s,"digitigrade_leg",(x*.6,1.0,0),(x*.8,.25,-.08),.10,"white")
  cone(s,"paw",(x*.8,.28,-.08),(x*.8,.1,.04),.09,"gold")
 for i in range(9):
  x=(i-4)*.13
  cone(s,"fox_tail",(x*.25,1.3,-.22),(x*1.8,2.15+(.12 if i%2 else 0),-.55),.13,"white")
 ball(s,"tail_flame",(0,2.22,-.55),(.38,.2,.12),"gold")
 ring(s,"torii_halo",(0,2.75,-.3),.4,.045,"red")
 rod(s,"inari_staff",(.85,.35,0),(.85,2.25,0),.04,"wood")
 cone(s,"sacred_key",(.85,2.15,0),(.85,2.55,0),.10,"gold")
 base(s,"red");save(s,"inari")

def hachiman():
 s=trimesh.Scene()
 ball(s,"samurai_cuirass",(0,1.65,0),(.47,.67,.3),"red")
 box(s,"lamellar_plate",(0,1.6,.27),(.68,.55,.09),"lacquer")
 head(s,"skin",2.48)
 # Kabuto helmet, crescent crest and layered shoulder guards.
 ball(s,"kabuto",(0,2.72,0),(.36,.20,.29),"black")
 cone(s,"maedate",(0,2.78,.05),(0,3.35,.05),.10,"gold")
 for x in (-.4,.4):
  ball(s,"sode",(x,2.05,0),(.28,.34,.27),"lacquer")
  rod(s,"arm",(x,1.95,0),(x*1.8,1.18,.05),.13,"red")
  rod(s,"greave",(x*.55,.95,0),(x*.65,.12,.04),.14,"black")
 # bow and quiver, distinct from a generic staff
 ring(s,"long_yumi",(.88,1.65,0),.66,.045,"wood")
 rod(s,"bowstring",(.88,1.0,0),(.88,2.3,0),.015,"silver")
 for j in range(4):rod(s,"arrow",(.55+j*.06,1.05,-.05),(.55+j*.06,2.25,-.05),.016,"silver")
 base(s,"red");save(s,"hachiman")

def raijin():
 s=trimesh.Scene()
 ball(s,"thunder_core",(0,1.65,0),(.48,.62,.34),"red")
 ball(s,"oni_head",(0,2.38,0),(.34,.32,.28),"red")
 for x in (-.16,.16):
  cone(s,"oni_horn",(x,2.55,0),(x*1.8,3.05,-.04),.09,"gold")
  ball(s,"fang",(x*.7,2.25,.22),(.06,.12,.05),"ivory")
 for side in (-1,1):
  rod(s,"arm",(side*.35,1.98,0),(side*.85,1.2,.05),.17,"red")
  ball(s,"fist",(side*.85,1.15,.05),(.2,.2,.2),"gold")
  rod(s,"leg",(side*.23,1.0,0),(side*.3,.12,.04),.17,"black")
 # Taiko drum halo: six individually mounted drums.
 ring(s,"drum_frame",(0,2.05,-.42),.78,.075,"wood")
 for i in range(6):
  a=math.tau*i/6
  p=(.72*math.cos(a),2.05+.72*math.sin(a),-.42)
  ball(s,"taiko_drum",p,(.20,.20,.12),"wood")
  ring(s,"drum_rim",p,.16,.025,"gold")
 rod(s,"drum_bachi",(.95,.55,0),(.95,2.1,0),.045,"wood")
 base(s,"red");save(s,"raijin")

def fujin():
 s=trimesh.Scene()
 ball(s,"wind_body",(0,1.6,0),(.36,.59,.26),"green")
 head(s,"green",2.38)
 # Long scarf-like wind sack arches over the shoulders.
 ring(s,"wind_sack_frame",(0,2.45,-.35),.78,.12,"green")
 ball(s,"wind_sack",(0,2.45,-.35),(.55,.34,.24),"green")
 for side in (-1,1):
  rod(s,"long_arm",(side*.3,1.95,0),(side*.85,1.15,.05),.11,"green")
  rod(s,"leg",(side*.18,1.0,0),(side*.25,.12,.03),.11,"green")
 for i in range(8):
  a=math.tau*i/8
  p=(.75*math.cos(a),2.45+.75*math.sin(a),-.35)
  q=(1.15*math.cos(a+.2),2.45+1.15*math.sin(a+.2),-.4)
  cone(s,"wind_ribbon",p,q,.055,"white")
 base(s,"green");save(s,"fujin")

def benzaiten():
 s=trimesh.Scene()
 ball(s,"silk_robe",(0,1.3,-.06),(.48,.86,.27),"pink")
 ball(s,"musician_torso",(0,1.88,.04),(.34,.46,.23),"white");head(s,"skin",2.48)
 for x in (-.28,.28):
  rod(s,"silk_sleeve",(x,2.0,0),(x*1.7,1.35,.05),.13,"pink")
  rod(s,"leg",(x*.5,.9,0),(x*.6,.12,.03),.12,"white")
 # Biwa lute with a pear-shaped body and fretted neck.
 ball(s,"biwa_body",(.62,1.2,.15),(.28,.39,.09),"wood")
 ball(s,"biwa_bowl",(.62,1.12,.16),(.32,.28,.08),"gold")
 rod(s,"biwa_neck",(.62,1.45,.15),(.62,2.55,.15),.07,"wood")
 for j in range(5):rod(s,"biwa_string",(.48+j*.07,1.05,.25),(.48+j*.07,2.5,.25),.012,"silver")
 for j in range(4):rod(s,"fret",(.48,1.65+j*.17,.25),(.76,1.65+j*.17,.25),.025,"gold")
 ring(s,"lotus_halo",(0,2.75,-.3),.48,.04,"gold")
 for i in range(8):
  a=math.tau*i/8
  ball(s,"lotus_petal",(.48*math.cos(a),2.75+.48*math.sin(a),-.3),(.13,.20,.05),"pink")
 base(s,"pink");save(s,"benzaiten")

def izanagi():
 s=trimesh.Scene()
 ball(s,"creator_armor",(0,1.65,0),(.44,.67,.29),"white")
 ball(s,"blue_sash",(0,1.25,.2),(.48,.18,.1),"blue");head(s,"skin",2.47)
 for x in (-.32,.32):
  rod(s,"arm",(x,1.98,0),(x*1.8,1.18,.05),.12,"white")
  rod(s,"leg",(x*.55,.98,0),(x*.65,.12,.03),.13,"silver")
 # Ame-no-nuboko: long jewelled spear with a dripping, spiral tip.
 rod(s,"heavenly_spear",(.82,.25,0),(.82,2.55,0),.05,"gold")
 cone(s,"jeweled_spearhead",(.82,2.4,0),(.82,3.15,0),.14,"silver")
 ring(s,"spear_gem",(.82,2.75,.02),.16,.04,"blue")
 for j in range(4):
  cone(s,"dripping_jewel",(.82,2.2-j*.12,.02),(.82+.13*math.sin(j),1.85-j*.12,.02),.045,"blue")
 ring(s,"creation_halo",(0,2.72,-.35),.55,.04,"gold")
 base(s,"white");save(s,"izanagi")

def izanami():
 s=trimesh.Scene()
 ball(s,"underworld_gown",(0,1.25,-.08),(.55,.91,.29),"black")
 ball(s,"ashen_torso",(0,1.9,0),(.37,.5,.25),"smoke")
 head(s,"white",2.48)
 # Half of the face is obscured by a ritual death veil.
 ball(s,"death_mask",(.12,2.47,.19),(.15,.23,.08),"black")
 for x in (-.3,.3):
  rod(s,"sleeve",(x,2.0,0),(x*1.8,1.25,.04),.15,"black")
  rod(s,"leg",(x*.5,.9,0),(x*.6,.12,.03),.13,"smoke")
 ring(s,"yomi_halo",(0,2.7,-.3),.6,.055,"purple")
 for i in range(12):
  a=math.tau*i/12
  cone(s,"spirit_shard",(.6*math.cos(a),2.7+.6*math.sin(a),-.3),
       (.82*math.cos(a),2.7+.82*math.sin(a),-.3),.06,"smoke")
 rod(s,"torch_staff",(.85,.3,0),(.85,2.2,0),.05,"wood")
 ball(s,"spirit_flame",(.85,2.35,0),(.15,.22,.12),"purple")
 base(s,"black");save(s,"izanami")

def okuninushi():
 s=trimesh.Scene()
 # Land-shaping kami: broad traveller's mantle, sacred staff, healing pouch and white hare.
 ball(s,"earth_mantle",(0,1.35,-.08),(.55,.88,.31),"green")
 ball(s,"earth_cuirass",(0,1.82,.12),(.42,.43,.25),"wood")
 head(s,"skin",2.47)
 ball(s,"woven_traveller_hat",(0,2.77,-.02),(.48,.16,.34),"wood")
 for x in (-.34,.34):
  rod(s,"mantle_sleeve",(x,2.0,0),(x*1.85,1.22,.04),.15,"green")
  ball(s,"gold_cuff",(x*1.85,1.22,.04),(.16,.12,.15),"gold")
  rod(s,"sandalled_leg",(x*.55,.95,0),(x*.68,.12,.03),.13,"skin")
 # Sacred land staff crowned with a magatama-shaped jewel.
 rod(s,"land_staff",(.88,.22,0),(.88,2.55,0),.055,"wood")
 ring(s,"magatama_ring",(.88,2.58,.02),.20,.055,"jade")
 ball(s,"magatama_core",(.88,2.58,.08),(.12,.16,.10),"jade")
 # A small white hare companion, a defining reference to the Hare of Inaba.
 ball(s,"white_hare_body",(-.72,.52,.18),(.25,.18,.16),"white")
 ball(s,"white_hare_head",(-.82,.72,.22),(.15,.15,.13),"white")
 for x in (-.91,-.73):
  cone(s,"hare_ear",(x,.80,.20),(x-.03,1.12,.20),.045,"white")
  ball(s,"hare_eye",(x,.73,.33),(.025,.025,.02),"red")
 ball(s,"healing_pouch",(.40,1.15,.28),(.22,.28,.13),"red")
 ring(s,"land_halo",(0,2.75,-.35),.58,.045,"gold")
 base(s,"green");save(s,"okuninushi")

def ryujin():
 s=trimesh.Scene()
 # Long serpentine dragon body, whiskers, antlers, mane and a finned tail.
 for j in range(7):
  y=1.75-j*.22
  x=.16*math.sin(j*.8)
  ball(s,"dragon_coil",(x,y,-.15-j*.07),(.30-j*.018,.22,.24),"teal")
 ball(s,"dragon_neck",(0,2.1,.05),(.25,.4,.23),"teal")
 ball(s,"dragon_head",(0,2.48,.12),(.32,.27,.28),"teal")
 cone(s,"dragon_muzzle",(0,2.4,.3),(0,2.32,.62),.13,"jade")
 for side in (-1,1):
  cone(s,"antler",(side*.18,2.65,.05),(side*.48,3.1,0),.08,"gold")
  rod(s,"whisker",(side*.2,2.42,.25),(side*.65,2.25,.42),.025,"white")
  ball(s,"dragon_eye",(side*.19,2.52,.32),(.045,.04,.025),"gold")
  for j in range(3):cone(s,"mane_spike",(side*.2,2.2-j*.18,-.08),(side*.48,2.35-j*.18,-.25),.065,"silver")
 cone(s,"tail_fin",(0,.48,-.5),(0,.1,-1.05),.27,"blue")
 ring(s,"dragon_orb",(0,1.75,.42),.22,.055,"gold")
 ball(s,"tide_pearl",(0,1.75,.42),(.14,.14,.08),"white")
 base(s,"teal");save(s,"ryujin")

RECIPES=[amaterasu,tsukuyomi,susanoo,inari,hachiman,raijin,fujin,benzaiten,izanagi,izanami,okuninushi,ryujin]
if __name__=="__main__":
 for recipe in RECIPES:recipe()
 if len(list(OUT.glob("*.glb")))!=12:raise RuntimeError("Expected 12 Japanese deity models")
 print("Generated twelve individually sculpted Japanese deity GLBs.")
