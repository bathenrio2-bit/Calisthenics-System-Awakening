#!/usr/bin/env python3
"""Twelve Chinese mythic figures with distinct anatomy, silhouette and regalia."""
from pathlib import Path
import math
import numpy as np
import trimesh

OUT=Path("app/src/main/assets/models/deities/china")
OUT.mkdir(parents=True,exist_ok=True)
for old in OUT.glob("*.glb"): old.unlink()
C={
"jade":[.08,.38,.25,1],"gold":[.9,.62,.12,1],"red":[.62,.035,.045,1],
"black":[.025,.03,.045,1],"ivory":[.9,.85,.7,1],"blue":[.035,.2,.48,1],
"white":[.9,.91,.88,1],"brown":[.28,.12,.055,1],"orange":[.92,.25,.025,1],
"silver":[.62,.7,.78,1],"purple":[.3,.09,.4,1],"skin":[.72,.46,.31,1],
"teal":[.02,.4,.4,1],"green":[.12,.34,.12,1],"stone":[.28,.3,.32,1],
"pink":[.78,.32,.46,1],"fire":[.95,.28,.025,1],"bone":[.78,.73,.61,1],
"wood":[.24,.105,.035,1]
}
def add(s,n,m,c,metal=.45):
 m.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(baseColorFactor=C[c],metallicFactor=metal,roughnessFactor=.42))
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
def ring(s,n,p,R,r,c):
 m=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=24,minor_sections=8)
 m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]));m.apply_translation(p);add(s,n,m,c,.75)
def box(s,n,p,sc,c):
 m=trimesh.creation.box(extents=sc);m.apply_translation(p);add(s,n,m,c,.7)
def head(s,c="skin",y=2.45):
 ball(s,"distinct_skull",(0,y,0),(.25,.3,.23),c)
 ball(s,"jaw",(0,y-.18,.06),(.18,.15,.17),c)
 for x in (-.09,.09):ball(s,"eyes",(x,y+.01,.205),(.035,.025,.02),"gold")
def base(s,c="black"): ring(s,"carved_celestial_plinth",(0,.035,0),.7,.04,c)
def save(s,n):
 p=OUT/(n+".glb");s.export(p)
 if not p.exists() or p.stat().st_size<2500:raise RuntimeError("Invalid Chinese sculpt "+n)
def pangu():
 s=trimesh.Scene()
 ball(s,"primordial_giant_torso",(0,1.65,0),(.72,.86,.48),"stone")
 ball(s,"giant_head",(0,2.65,0),(.4,.42,.35),"skin")
 for side in (-1,1):
  rod(s,"colossal_arm",(side*.55,2.05,0),(side*1.05,1.0,.08),.25,"stone")
  ball(s,"fist",(side*1.05,.9,.08),(.3,.28,.25),"stone")
  rod(s,"pillar_leg",(side*.32,1.0,0),(side*.38,.1,0),.26,"stone")
 cone(s,"world_splitting_axe",(1,.4,0),(1.2,3.2,0),.16,"silver")
 ring(s,"cosmic_mandorla",(0,2.2,-.5),1.0,.06,"gold");base(s,"stone");save(s,"pangu")
def nuwa():
 s=trimesh.Scene()
 ball(s,"serpent_coil",(0,.85,-.2),(.48,.58,.55),"jade")
 for j in range(5):
  a=j*.75
  ball(s,"coiled_tail",(0,.65-j*.06,-.2-j*.15),(.42-j*.035,.18,.24),"jade")
 ball(s,"woman_torso",(0,1.8,.02),(.34,.52,.25),"gold");head(s,"skin",2.5)
 for x in (-.3,.3):rod(s,"arm",(x,2,0),(x*1.9,1.25,.05),.11,"skin")
 ring(s,"rainbow_creation_halo",(0,2.65,-.3),.65,.06,"gold")
 ball(s,"five_color_stone",(0,2.9,.1),(.2,.22,.16),"teal")
 base(s,"jade");save(s,"nuwa")
def fuxi():
 s=trimesh.Scene()
 for j in range(6):
  ball(s,"dragon_serpent_lower_body",(.18*math.sin(j),1.2-j*.16,-.15-j*.12),(.3,.22,.27),"teal")
 ball(s,"sage_torso",(0,1.95,0),(.36,.5,.25),"ivory");head(s,"skin",2.58)
 for side in (-1,1):
  cone(s,"dragon_horn",(side*.15,2.75,0),(side*.48,3.15,-.05),.075,"gold")
  rod(s,"arm",(side*.3,2.1,0),(side*.8,1.4,.05),.1,"ivory")
 ring(s,"bagua_disc",(0,1.55,.32),.42,.045,"gold")
 for i in range(8):
  a=math.tau*i/8;rod(s,"trigram_line",(.42*math.cos(a),1.55+.42*math.sin(a),.3),(.58*math.cos(a),1.55+.58*math.sin(a),.3),.035,"black")
 base(s,"teal");save(s,"fuxi")
def jade_emperor():
 s=trimesh.Scene()
 ball(s,"imperial_robe",(0,1.3,-.08),(.58,.9,.3),"red")
 ball(s,"dragon_chestplate",(0,1.9,.16),(.42,.42,.18),"gold");head(s,"skin",2.5)
 for x in (-.35,.35):
  rod(s,"sleeve",(x,2,0),(x*1.9,1.25,.04),.16,"red")
  rod(s,"leg",(x*.5,.9,0),(x*.6,.1,.02),.14,"black")
 box(s,"twelve_bead_crown",(0,2.85,0),(.55,.22,.35),"gold")
 for x in (-.2,-.1,0,.1,.2):rod(s,"crown_bead",(x,2.82,.18),(x,2.48,.18),.018,"ivory")
 ring(s,"mandate_halo",(0,2.55,-.4),.75,.05,"gold")
 rod(s,"jade_scepter",(.85,.3,0),(.85,2.5,0),.055,"jade")
 base(s,"red");save(s,"empereur_de_jade")
def guanyin():
 s=trimesh.Scene()
 ball(s,"flowing_white_mantle",(0,1.35,-.1),(.52,.92,.28),"white")
 ball(s,"serene_torso",(0,1.95,.03),(.34,.48,.23),"ivory");head(s,"ivory",2.52)
 ball(s,"veil",(0,2.75,-.08),(.38,.34,.25),"white")
 for x in (-.3,.3):rod(s,"wide_sleeve",(x,2.05,0),(x*1.9,1.3,.05),.14,"white")
 # Lotus throne and water vase define the bodhisattva's iconography.
 for i in range(8):
  a=math.tau*i/8;ball(s,"lotus_petal",(.55*math.cos(a),.48,.55*math.sin(a)),(.2,.12,.12),"pink")
 ball(s,"lotus_seat",(0,.48,0),(.42,.16,.35),"pink")
 rod(s,"pure_water_vase",(.8,.5,0),(.8,1.45,0),.12,"jade")
 ball(s,"vase_bowl",(.8,.72,0),(.18,.22,.17),"jade")
 ring(s,"compassion_halo",(0,2.65,-.35),.58,.045,"gold")
 base(s,"white");save(s,"guanyin")
def nezha():
 s=trimesh.Scene()
 ball(s,"youthful_armored_torso",(0,1.65,0),(.35,.52,.24),"red");head(s,"skin",2.35)
 ball(s,"flaming_hair",(0,2.67,0),(.28,.2,.23),"fire")
 for x in (-.3,.3):
  rod(s,"arm",(x,1.95,0),(x*1.8,1.2,.04),.11,"skin")
  ball(s,"fire_wrist_ring",(x*1.8,1.25,0),(.18,.08,.18),"gold")
  rod(s,"leg",(x*.5,.98,0),(x*.7,.2,.03),.12,"skin")
 for x in (-.32,.32):
  ring(s,"wind_fire_wheel",(x,.22,0),.24,.07,"fire")
 rod(s,"fire_tipped_spear",(.82,.25,0),(.82,2.55,0),.045,"gold")
 cone(s,"spear_flame",(.82,2.4,0),(.82,3.0,0),.13,"fire")
 ring(s,"red_sash",(0,2.0,-.4),.72,.07,"red")
 base(s,"red");save(s,"nezha")
def erlang_shen():
 s=trimesh.Scene()
 ball(s,"celestial_hunter_armor",(0,1.65,0),(.43,.64,.28),"silver");head(s,"skin",2.48)
 ball(s,"third_eye",(0,2.55,.22),(.075,.12,.055),"gold")
 for x in (-.32,.32):
  rod(s,"arm",(x,1.98,0),(x*1.9,1.15,.04),.13,"silver")
  rod(s,"leg",(x*.5,.98,0),(x*.6,.12,.02),.14,"black")
 cone(s,"three_pointed_double_edge_spear",(.9,.25,0),(.9,2.75,0),.08,"silver")
 for side in (-1,1):
  cone(s,"spear_prong",(.9+side*.08,2.4,0),(.9+side*.32,2.85,0),.07,"gold")
 # Celestial hound at his side, not a human-shaped accessory.
 ball(s,"heavenly_hound_body",(-.75,.75,-.1),(.42,.24,.2),"white")
 ball(s,"hound_head",(-.78,1.05,.08),(.2,.2,.18),"white")
 for x in (-.9,-.65):cone(s,"hound_ear",(x,1.12,.04),(x-.08,1.4,.02),.07,"white")
 base(s,"silver");save(s,"erlang_shen")
def sun_wukong():
 s=trimesh.Scene()
 ball(s,"simian_lean_torso",(0,1.6,0),(.38,.5,.27),"brown")
 ball(s,"macaque_head",(0,2.3,.05),(.3,.28,.25),"brown")
 ball(s,"muzzle",(0,2.2,.24),(.2,.13,.12),"skin")
 for x in (-.16,.16):
  ball(s,"golden_eye",(x,2.34,.25),(.045,.04,.025),"gold")
  rod(s,"long_ape_arm",(x*.9,1.9,0),(x*2.7,1.2,.05),.11,"brown")
  rod(s,"bent_leg",(x*.6,1.0,0),(x*.9,.2,.05),.14,"brown")
 for i in range(7):
  cone(s,"golden_crown_feather",((i-3)*.07,2.48,0),((i-3)*.12,2.95+(.1 if i%2 else 0),0),.04,"gold")
 rod(s,"ruyi_jingu_bang",(.88,.2,0),(.88,2.85,0),.055,"gold")
 for y in (.35,2.7):ball(s,"staff_end_cap",(.88,y,0),(.11,.12,.11),"red")
 ball(s,"curled_monkey_tail",(-.45,1.0,-.3),(.18,.45,.12),"brown")
 base(s,"gold");save(s,"sun_wukong")
def guan_yu():
 s=trimesh.Scene()
 ball(s,"warrior_heavy_armor",(0,1.65,0),(.5,.68,.32),"green");head(s,"skin",2.5)
 ball(s,"long_beard",(0,2.15,.2),(.18,.42,.12),"black")
 ball(s,"warrior_helmet",(0,2.78,0),(.34,.2,.28),"black")
 for x in (-.35,.35):
  rod(s,"arm",(x,2,0),(x*1.8,1.2,.05),.15,"green")
  rod(s,"leg",(x*.55,.98,0),(x*.65,.12,.03),.16,"black")
 rod(s,"guandao_shaft",(.95,.15,0),(.95,2.55,0),.07,"brown")
 cone(s,"crescent_blade",(.95,2.35,0),(1.25,3.1,0),.22,"silver")
 ring(s,"blade_guard",(.95,2.35,0),.18,.035,"gold")
 base(s,"green");save(s,"guan_yu")
def mazu():
 s=trimesh.Scene()
 ball(s,"sea_goddess_robe",(0,1.3,-.08),(.52,.9,.28),"red")
 ball(s,"silk_torso",(0,1.92,.03),(.34,.46,.23),"gold");head(s,"skin",2.5)
 for x in (-.3,.3):rod(s,"sleeve",(x,2,0),(x*1.9,1.25,.04),.14,"red")
 # Twin lanterns and a wave-shaped base distinguish the maritime protector.
 for x in (-.55,.55):
  rod(s,"lantern_handle",(x,1.35,0),(x,2.35,0),.025,"gold")
  box(s,"red_lantern",(x,2.12,0),(.22,.3,.18),"red")
  cone(s,"lantern_tassel",(x,1.95,0),(x,1.7,0),.045,"gold")
 for i in range(5):
  x=(i-2)*.24;cone(s,"wave_crest",(x,.5,0),(x+.12,.85,-.12),.10,"teal")
 ring(s,"sea_pearl_halo",(0,2.72,-.3),.52,.045,"gold")
 base(s,"teal");save(s,"mazu")
def lei_gong():
 s=trimesh.Scene()
 ball(s,"thunder_oni_body",(0,1.55,0),(.55,.7,.38),"red")
 ball(s,"oni_face",(0,2.35,.05),(.38,.34,.3),"red")
 for x in (-.18,.18):
  cone(s,"thunder_horn",(x,2.55,0),(x*2,3.12,-.05),.1,"gold")
  ball(s,"fang",(x*.7,2.22,.28),(.07,.14,.05),"ivory")
 for side in (-1,1):
  rod(s,"muscular_arm",(side*.4,1.95,0),(side*.95,1.1,.05),.2,"red")
  ball(s,"clenched_fist",(side*.95,1.05,.05),(.22,.2,.2),"gold")
  rod(s,"leg",(side*.25,.95,0),(side*.32,.12,.02),.2,"black")
 ring(s,"thunder_drum_frame",(0,2.0,-.48),.82,.08,"brown")
 for i in range(8):
  a=math.tau*i/8;ball(s,"thunder_drum",( .78*math.cos(a),2+.78*math.sin(a),-.48),(.18,.18,.12),"gold")
 base(s,"red");save(s,"lei_gong")
def zhong_kui():
 s=trimesh.Scene()
 ball(s,"broad_exorcist_torso",(0,1.65,0),(.58,.72,.34),"blue")
 ball(s,"stern_bearded_head",(0,2.45,.03),(.34,.33,.28),"skin")
 ball(s,"thick_black_beard",(0,2.18,.2),(.28,.26,.15),"black")
 ball(s,"official_hat",(0,2.82,0),(.42,.18,.3),"black")
 for x in (-.42,.42):
  rod(s,"powerful_arm",(x,2,0),(x*1.8,1.15,.05),.19,"blue")
  ball(s,"iron_gauntlet",(x*1.8,1.12,.05),(.22,.2,.2),"silver")
 for x in (-.3,.3):rod(s,"booted_leg",(x,.98,0),(x*1.1,.12,.04),.19,"black")
 rod(s,"demon_slaying_sword",(.92,.2,0),(.92,2.65,0),.075,"silver")
 cone(s,"sword_point",(.92,2.5,0),(.92,3.1,0),.13,"silver")
 ring(s,"exorcist_seal",(0,2.8,-.4),.65,.045,"gold")
 base(s,"blue");save(s,"zhong_kui")
def shennong():
 s=trimesh.Scene()
 ball(s,"herbalist_torso",(0,1.62,0),(.46,.66,.29),"green")
 head(s,"skin",2.45)
 for x in (-1,1):
  cone(s,"ox_horn",(x*.16,2.58,0),(x*.42,3.02,0),.09,"bone")
  rod(s,"arm",(x*.35,2.0,0),(x*.78,1.2,.04),.13,"skin")
  rod(s,"leg",(x*.22,1.0,0),(x*.28,.12,.02),.14,"brown")
 ball(s,"leaf_crown",(0,2.82,-.05),(.42,.12,.27),"green")
 rod(s,"herbal_staff",(.9,.2,0),(.9,2.55,0),.05,"wood")
 for j in range(5):ball(s,"medicinal_leaf",(.9+.16*math.sin(j),1.9+j*.12,.02),(.12,.06,.035),"jade")
 base(s,"green");save(s,"shennong")
def xiwangmu():
 s=trimesh.Scene()
 ball(s,"queen_robe",(0,1.35,-.06),(.56,.9,.3),"purple")
 ball(s,"celestial_bodice",(0,1.9,.05),(.38,.43,.24),"gold");head(s,"skin",2.48)
 for x in (-.32,.32):
  rod(s,"silk_sleeve",(x,2.0,0),(x*1.8,1.25,.04),.14,"purple")
  rod(s,"leg",(x*.5,.92,0),(x*.6,.12,.03),.12,"white")
 ball(s,"peach_of_immortality",(0,2.8,.12),(.18,.18,.14),"pink")
 ring(s,"queen_crown",(0,2.78,-.2),.55,.06,"gold")
 for i in range(8):
  a=math.tau*i/8
  cone(s,"jade_hairpin",(.42*math.cos(a),2.75+.42*math.sin(a),-.2),(.62*math.cos(a),3.0+.5*math.sin(a),-.2),.04,"jade")
 base(s,"purple");save(s,"xiwangmu")
def change_e():
 s=trimesh.Scene()
 ball(s,"moon_silk_gown",(0,1.35,-.05),(.43,.88,.25),"white")
 ball(s,"lunar_bodice",(0,1.88,.04),(.32,.4,.22),"silver");head(s,"skin",2.46)
 for x in (-.28,.28):
  rod(s,"flowing_sleeve",(x,2.0,0),(x*1.8,1.3,.03),.12,"white")
  rod(s,"slender_leg",(x*.45,.92,0),(x*.55,.12,.02),.10,"silver")
 ring(s,"full_moon",(0,2.78,-.32),.58,.055,"silver")
 ball(s,"moon_disc",(0,2.78,-.30),(.36,.36,.06),"white")
 ball(s,"jade_rabbit_body",(.62,.62,.08),(.20,.15,.13),"white")
 ball(s,"jade_rabbit_head",(.72,.78,.1),(.12,.12,.1),"white")
 for x in (.67,.78):cone(s,"rabbit_ear",(x,.85,.08),(x-.02,1.14,.08),.035,"white")
 rod(s,"moon_staff",(-.78,.2,0),(-.78,2.55,0),.035,"silver")
 base(s,"silver");save(s,"chang_e")
def gonggong():
 s=trimesh.Scene()
 # Aquatic serpent-bodied water god with a broken horn and wave fins.
 for j in range(6):
  ball(s,"serpent_coil",(0,1.15-j*.12,-.15-j*.12),(.42-j*.035,.2,.24),"blue")
 ball(s,"water_torso",(0,1.8,.02),(.34,.48,.25),"teal")
 ball(s,"water_dragon_head",(0,2.35,.08),(.32,.27,.25),"blue")
 cone(s,"serpent_muzzle",(0,2.28,.25),(0,2.18,.55),.13,"teal")
 cone(s,"broken_horn",(-.16,2.52,0),(-.42,2.95,0),.075,"silver")
 for side in (-1,1):
  cone(s,"wave_fin",(side*.25,1.6,-.1),(side*.7,2.15,-.4),.12,"blue")
  ball(s,"water_eye",(side*.18,2.4,.28),(.04,.04,.025),"gold")
 ring(s,"flood_halo",(0,2.45,-.45),.78,.05,"teal")
 base(s,"blue");save(s,"gonggong")
def ao_guang():
 s=trimesh.Scene()
 # Dragon king of the eastern sea: scaled quadruped, antlers and pearl.
 ball(s,"dragon_barrel",(0,1.0,-.08),(.58,.36,.42),"teal")
 ball(s,"dragon_neck",(0,1.65,.12),(.24,.5,.24),"teal")
 ball(s,"dragon_head",(0,2.2,.18),(.32,.27,.26),"jade")
 cone(s,"dragon_muzzle",(0,2.1,.38),(0,2.02,.65),.13,"teal")
 for side in (-1,1):
  cone(s,"antler",(side*.16,2.4,.05),(side*.42,2.85,0),.075,"gold")
  ball(s,"golden_eye",(side*.18,2.23,.38),(.045,.04,.025),"gold")
  for z in (-.25,.05):rod(s,"dragon_leg",(side*.35,1.0,z),(side*.48,.18,z),.11,"teal")
 for j in range(6):
  cone(s,"back_scale",(0,1.5-j*.15,-.28),(0,1.78-j*.15,-.48),.08,"gold")
 ball(s,"dragon_pearl",(0,2.72,.05),(.18,.18,.16),"white")
 ring(s,"sea_crown",(0,2.72,-.2),.46,.045,"gold")
 base(s,"teal");save(s,"ao_guang")
RECIPES=[shennong,nuwa,fuxi,jade_emperor,guanyin,nezha,erlang_shen,xiwangmu,lei_gong,change_e,gonggong,ao_guang]
if len(RECIPES)!=12:raise RuntimeError("Expected 12 Chinese deity recipes")
for recipe in RECIPES:recipe()
if len(list(OUT.glob("*.glb")))!=12:raise RuntimeError("Expected exactly 12 Chinese deity models")
print("Generated 12 individually sculpted Chinese mythic models.")
