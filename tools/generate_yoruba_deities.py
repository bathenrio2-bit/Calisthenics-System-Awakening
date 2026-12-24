#!/usr/bin/env python3
"""Twelve individually sculpted Yoruba Orisha and primordial beings."""
from pathlib import Path
import math
import numpy as np
import trimesh

OUT=Path("app/src/main/assets/models/deities/yoruba")
OUT.mkdir(parents=True,exist_ok=True)
for old in OUT.glob("*.glb"): old.unlink()

P={
 "ivory":[.88,.82,.68,1],"white":[.94,.92,.84,1],"iron":[.12,.15,.18,1],
 "bronze":[.48,.23,.09,1],"gold":[.88,.62,.16,1],"red":[.58,.035,.025,1],
 "blue":[.025,.18,.48,1],"ocean":[.015,.34,.52,1],"turquoise":[.02,.58,.55,1],
 "green":[.08,.32,.13,1],"leaf":[.25,.48,.12,1],"amber":[.72,.34,.04,1],
 "black":[.018,.02,.025,1],"violet":[.25,.10,.39,1],"coral":[.82,.22,.16,1],
 "silver":[.58,.65,.7,1],"sand":[.55,.39,.2,1]
}
def add(s,n,m,c):
 m.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(baseColorFactor=P[c],metallicFactor=.4,roughnessFactor=.5))
 s.add_geometry(m,geom_name=n,node_name=n)
def ball(s,n,p,sc,c,sub=2):
 m=trimesh.creation.icosphere(subdivisions=sub);m.apply_scale(sc);m.apply_translation(p);add(s,n,m,c)
def rod(s,n,a,b,r,c):
 a=np.array(a,float);b=np.array(b,float);v=b-a
 m=trimesh.creation.cylinder(radius=r,height=np.linalg.norm(v),sections=12)
 m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);add(s,n,m,c)
def cone(s,n,a,b,r,c):
 a=np.array(a,float);b=np.array(b,float);v=b-a
 m=trimesh.creation.cone(radius=r,height=np.linalg.norm(v),sections=12)
 m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+b)/2);add(s,n,m,c)
def ring(s,n,p,R,r,c,axis="z"):
 m=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=24,minor_sections=8)
 if axis=="y":m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]))
 m.apply_translation(p);add(s,n,m,c)
def base(s,c="black"):
 m=trimesh.creation.cylinder(radius=.78,height=.14,sections=24);m.apply_translation((0,-.08,0));add(s,"carved_orisha_plinth",m,c)
 ring(s,"ritual_metal_inlay",(0,0,0),.66,.025,"gold")
def face(s,y,c="ivory"):
 ball(s,"distinctive_face",(0,y,.12),(.3,.34,.24),c)
 for side in [-1,1]:
  ball(s,"eye",(side*.13,y+.035,.33),(.055,.065,.035),"black",1)
def save(s,n):
 p=OUT/(n+".glb");s.export(p);assert p.is_file() and p.stat().st_size>1800,(n,p.stat().st_size)

def olodumare():
 s=trimesh.Scene()
 # Supreme source represented as a non-human celestial column and nested star halos.
 ball(s,"cosmic_seed",(0,1.35,0),(.48,.72,.42),"white")
 for i in range(3):
  ring(s,"interlocking_creation_orbit",(0,1.4,-.12),.62+i*.2,.035,"gold" if i%2==0 else "silver", "y" if i==1 else "z")
 for i in range(12):
  a=math.tau*i/12
  cone(s,"radiant_creation_ray",(.48*math.cos(a),1.35+.48*math.sin(a),0),(.95*math.cos(a),1.35+.95*math.sin(a),0),.075,"gold")
 ball(s,"unblinking_solar_core",(0,1.4,.43),(.2,.2,.08),"amber")
 for y in [.55,.85,1.15,1.75,2.05]:
  ring(s,"cosmic_lattice",(0,y,0),.42,.025,"silver")
 base(s,"ivory");save(s,"olodumare")
def obatala():
 s=trimesh.Scene()
 # White-clay creator: broad serene elder with layered white robes and staff.
 ball(s,"clay_robe_body",(0,1.05,0),(.62,.85,.4),"white")
 ball(s,"mantle_fold",(0,1.48,-.02),(.7,.34,.42),"ivory")
 face(s,2.12,"white")
 ball(s,"elder_beard",(0,1.88,.31),(.2,.28,.13),"white")
 for side in [-1,1]:
  rod(s,"sleeved_arm",(side*.42,1.55,0),(side*.72,1.08,.18),.17,"white")
  ball(s,"hand",(side*.73,1.02,.2),(.12,.12,.1),"ivory")
 rod(s,"opon_staff",(.86,.15,0),(.86,2.65,0),.055,"silver")
 ball(s,"staff_crown",(.86,2.67,0),(.18,.22,.12),"gold")
 ring(s,"white_crown",(0,2.48,0),.38,.06,"silver")
 for i in range(5): ball(s,"clay_bead",(-.3+i*.15,1.0,.38),(.045,.07,.035),"gold",1)
 base(s,"white");save(s,"obatala")
def ogun():
 s=trimesh.Scene()
 # Iron lord: angular armoured centaur with forge hammer and blade-like crest.
 ball(s,"iron_quadruped_body",(0,.72,0),(.82,.4,.42),"iron")
 ball(s,"armoured_chest",(0,1.42,.02),(.46,.48,.34),"iron")
 ball(s,"helmeted_head",(0,1.98,.08),(.3,.32,.28),"bronze")
 for side in [-1,1]:
  cone(s,"helmet_blade",(side*.12,2.16,.02),(side*.28,2.68,.02),.09,"silver")
  rod(s,"foreleg",(side*.38,1.0,.05),(side*.5,.12,.1),.14,"iron")
  rod(s,"hindleg",(side*.52,.7,-.15),(side*.66,.12,-.15),.16,"iron")
  rod(s,"armoured_arm",(side*.35,1.58,0),(side*.72,1.2,.15),.12,"bronze")
  ball(s,"iron_fist",(side*.74,1.17,.16),(.13,.13,.13),"iron")
 rod(s,"forge_hammer",(.78,.35,.1),(.78,2.25,.1),.06,"iron")
 ball(s,"hammer_head",(.78,2.3,.1),(.3,.16,.2),"silver")
 rod(s,"machete",( -.82,1.1,.1),(-1.0,2.0,.1),.055,"silver")
 base(s,"iron");save(s,"ogun")
def shango():
 s=trimesh.Scene()
 # Thunder king: muscular upper body, ram-horned crown and double-headed oshe.
 ball(s,"royal_torso",(0,1.35,0),(.48,.68,.34),"red")
 ball(s,"broad_waist",(0,.78,0),(.52,.3,.34),"coral")
 face(s,2.1,"bronze")
 for side in [-1,1]:
  cone(s,"ram_horn",(side*.2,2.25,0),(side*.52,2.58,.02),.11,"ivory")
  rod(s,"powerful_arm",(side*.4,1.72,0),(side*.78,1.25,.12),.16,"red")
  ball(s,"fist",(side*.8,1.2,.12),(.14,.14,.12),"bronze")
  for j in range(3): cone(s,"lightning_flare",(side*.48,1.55,-.1),(side*(.72+j*.08),1.82+j*.12,-.12),.045,"gold")
 rod(s,"oshe_handle",(.9,.35,0),(.9,2.55,0),.07,"bronze")
 ball(s,"double_axe_hub",(.9,2.5,0),(.16,.16,.16),"gold")
 for side in [-1,1]:
  cone(s,"double_axe_blade",(.9,2.5,0),(.9+side*.48,2.72,0),.18,"silver")
 ring(s,"thunder_crown",(0,2.45,-.08),.48,.045,"gold")
 base(s,"red");save(s,"shango")
def yemoja():
 s=trimesh.Scene()
 # Mother of waters: whale-like lower body, shell mantle and flowing wave fins.
 ball(s,"whale_body",(0,.72,0),(.86,.48,.55),"ocean")
 ball(s,"maternal_upper_body",(0,1.5,.02),(.48,.55,.34),"turquoise")
 face(s,2.05,"ivory")
 for side in [-1,1]:
  cone(s,"whale_flipper",(side*.45,.85,0),(side*.98,.35,-.12),.2,"blue")
  rod(s,"flowing_arm",(side*.38,1.65,0),(side*.78,1.2,.2),.12,"turquoise")
  for j in range(3): cone(s,"wave_ribbon",(side*.7,1.35,.05),(side*(.95+j*.1),1.65-j*.18,-.05),.07,"silver")
 cone(s,"tail_fluke",(0,.48,-.05),(0,.1,-.5),.22,"blue")
 ring(s,"ocean_crown",(0,2.4,-.1),.55,.06,"silver")
 for i in range(7):
  a=math.tau*i/7
  ball(s,"sea_pearl",(.48*math.cos(a),1.1+.2*math.sin(a),.38),(.07,.07,.07),"ivory",1)
 base(s,"blue");save(s,"yemoja")
def oshun():
 s=trimesh.Scene()
 # River beauty: elegant flowing torso, fish-tail skirt, mirror and brass fan.
 ball(s,"river_tail",(0,.62,0),(.5,.42,.42),"gold")
 cone(s,"split_fishtail",(0,.55,-.05),(-.42,.18,-.08),.2,"amber")
 cone(s,"split_fishtail",(0,.55,-.05),(.42,.18,-.08),.2,"amber")
 ball(s,"slender_torso",(0,1.38,0),(.34,.62,.27),"gold")
 face(s,2.1,"ivory")
 for side in [-1,1]:
  rod(s,"graceful_arm",(side*.28,1.68,0),(side*.62,1.25,.2),.075,"gold")
  ring(s,"gold_bangle",(side*.62,1.25,.2),.13,.035,"bronze")
 ring(s,"sun_mirror_frame",(0,1.35,.34),.28,.045,"gold")
 ball(s,"polished_mirror",(0,1.35,.35),(.2,.2,.035),"silver")
 for i in range(5):
  cone(s,"river_stream",( -.55+i*.27,.5,-.2),(-.7+i*.32,.15,-.25),.055,"turquoise")
 ring(s,"brass_crown",(0,2.48,0),.36,.055,"gold")
 rod(s,"ceremonial_fan_handle",(.78,.45,.05),(.78,1.45,.05),.045,"bronze")
 for i in range(5): cone(s,"fan_leaf",(.78,1.35,.05),(.48+i*.15,1.75,.05),.06,"gold")
 base(s,"gold");save(s,"oshun")
def oya():
 s=trimesh.Scene()
 # Tempest matriarch: spiralling cyclone body, buffalo horns and nine wind blades.
 for i in range(6):
  y=.35+i*.27;r=.62-i*.065
  ring(s,"wind_vortex",(0,y,0),r,.075,"violet" if i%2 else "red")
 ball(s,"storm_core",(0,1.35,0),(.28,.65,.25),"coral")
 face(s,2.12,"bronze")
 for side in [-1,1]:
  cone(s,"buffalo_horn",(side*.18,2.3,0),(side*.58,2.65,.02),.13,"black")
 for i in range(9):
  a=math.tau*i/9
  cone(s,"nine_wind_blade",(.5*math.cos(a),1.2+.45*math.sin(a),0),(.95*math.cos(a+.25),1.2+.7*math.sin(a+.25),-.05),.07,"silver")
 rod(s,"storm_sword",(.82,.25,.1),(.82,2.4,.1),.055,"iron")
 ring(s,"tempest_halo",(0,2.52,-.2),.7,.045,"violet")
 base(s,"violet");save(s,"oya")
def eshu():
 s=trimesh.Scene()
 # Trickster messenger: asymmetric forked silhouette, tilted cap, crossroads staff.
 ball(s,"lean_trickster_body",(0,1.12,0),(.38,.62,.28),"red")
 ball(s,"tilted_head",(.08,1.98,.04),(.29,.31,.25),"amber")
 face(s,1.98,"amber")
 cone(s,"cap_point",(.08,2.2,0),(.38,2.72,0),.12,"black")
 for side in [-1,1]:
  rod(s,"uneven_arm",(side*.3,1.58,0),(side*(.72 if side>0 else .52),1.12,.12),.1,"red")
  ball(s,"messenger_hand",(side*(.72 if side>0 else .52),1.1,.12),(.13,.12,.12),"gold")
  rod(s,"crossroads_leg",(side*.18,.7,0),(side*.3,.12,.08),.11,"black")
 rod(s,"crossroads_staff",(.88,.1,0),(.88,2.55,0),.055,"iron")
 for side in [-1,1]:
  cone(s,"forked_staff_tip",(.88,2.4,0),(.88+side*.3,2.72,0),.07,"gold")
 ring(s,"red_black_orbit",(0,1.55,-.25),.48,.035,"red")
 ball(s,"path_stone",(-.55,.28,.15),(.22,.12,.18),"silver")
 base(s,"red");save(s,"eshu")
def orunmila():
 s=trimesh.Scene()
 # Ifa wisdom: calm elder beneath an eight-mark divination tray, palm-nut beads.
 ball(s,"seated_robed_body",(0,.92,0),(.62,.72,.42),"green")
 ball(s,"shoulder_wrap",(0,1.45,0),(.55,.35,.38),"leaf")
 face(s,2.02,"ivory")
 ball(s,"long_wisdom_beard",(0,1.78,.28),(.18,.26,.12),"white")
 for side in [-1,1]:
  rod(s,"resting_arm",(side*.38,1.48,0),(side*.62,1.12,.18),.12,"green")
  ball(s,"hand",(side*.62,1.1,.2),(.12,.1,.1),"ivory")
 ball(s,"ifa_divination_tray",(.78,1.35,.12),(.34,.09,.28),"gold")
 ring(s,"tray_rim",(.78,1.35,.12),.32,.035,"bronze")
 for i in range(8):
  a=math.tau*i/8
  ball(s,"palm_nut",( .78+.2*math.cos(a),1.46,.12+.17*math.sin(a)),(.055,.055,.055),"amber",1)
 rod(s,"opon_tapper",(-.85,.25,.1),(-.85,1.9,.1),.045,"ivory")
 ring(s,"wisdom_halo",(0,2.42,-.25),.48,.04,"gold")
 base(s,"green");save(s,"orunmila")
def osanyin():
 s=trimesh.Scene()
 # One-legged forest healer: asymmetrical plant spirit with a single root-leg and herb crown.
 ball(s,"leafy_pelvis",(0,1.0,0),(.46,.42,.34),"green")
 rod(s,"twisted_wood_torso",(0,1.1,0),(0,1.95,0),.2,"bronze")
 ball(s,"herbalist_head",(0,2.18,.03),(.28,.3,.24),"leaf")
 rod(s,"single_root_leg",(0,.85,0),(0,.12,.08),.2,"bronze")
 for side in [-1,1]:
  rod(s,"branch_arm",(side*.18,1.72,0),(side*.68,1.3,.05),.1,"green")
  for j in range(3):
   cone(s,"medicinal_leaf",(side*.68,1.3,.05),(side*(.88+j*.08),1.55-j*.18,.08),.075,"leaf")
 for i in range(7):
  a=math.tau*i/7
  cone(s,"herb_crown",(0,2.3,0),(.55*math.cos(a),2.85+.12*math.sin(a),.02),.085,"green")
 ball(s,"herb_pouch",(.4,1.0,.25),(.2,.24,.14),"amber")
 rod(s,"healing_staff",(.85,.15,0),(.85,2.5,0),.06,"bronze")
 for i in range(4): ball(s,"hanging_herb",(.85,1.2+i*.18,.08),(.07,.12,.04),"leaf",1)
 base(s,"green");save(s,"osanyin")
def babalu_aye():
 s=trimesh.Scene()
 # Earth healer: hunched cloaked figure, raffia veil and textured pockmarked mantle.
 ball(s,"hunched_cloak",(0,1.0,0),(.68,.82,.48),"sand")
 ball(s,"hidden_face",(0,2.02,.12),(.27,.3,.22),"black")
 for side in [-1,1]:
  rod(s,"bent_arm",(side*.42,1.55,0),(side*.72,1.02,.15),.13,"sand")
  ball(s,"wrapped_hand",(side*.73,.98,.15),(.13,.13,.12),"ivory")
 for i in range(13):
  x=-.6+(i%7)*.2;y=1.5-(i//7)*.45
  rod(s,"raffia_fringe",(x,y,.18),(x+.04,y-.42,.2),.025,"amber")
  ball(s,"earth_mark",(x,y,.4),(.045,.05,.025),"coral",1)
 ring(s,"raffia_circlet",(0,2.28,-.05),.42,.08,"amber")
 rod(s,"healing_rattle",(.88,.2,0),(.88,2.1,0),.06,"wood" if "wood" in P else "bronze")
 ball(s,"rattle_gourd",(.88,2.18,0),(.2,.24,.16),"amber")
 base(s,"sand");save(s,"babalu_aye")
def olokun():
 s=trimesh.Scene()
 # Deep ocean sovereign: coiled abyssal serpent, crown of shells and abyssal tendrils.
 ball(s,"abyssal_coil",(0,.62,0),(.78,.4,.5),"ocean")
 for i in range(4):
  a=i*math.pi/2
  ball(s,"coiled_serpent_segment",(.48*math.cos(a),.72,.35*math.sin(a)),(.27,.25,.3),"blue")
 rod(s,"rising_serpent_neck",(0,.78,0),(0,1.85,0),.2,"ocean")
 ball(s,"deep_sea_dragon_head",(0,2.08,.08),(.36,.3,.3),"turquoise")
 for side in [-1,1]:
  cone(s,"abyssal_horn",(side*.2,2.25,0),(side*.52,2.65,-.05),.1,"silver")
  cone(s,"coral_fin",(side*.25,1.0,-.1),(side*.68,.55,-.2),.16,"coral")
 for i in range(6):
  a=math.tau*i/6
  rod(s,"deep_current_tendril",(.5*math.cos(a),.55,.4*math.sin(a)),(.9*math.cos(a),.18,.65*math.sin(a)),.055,"turquoise")
 ring(s,"abyssal_crown",(0,2.42,-.18),.62,.06,"silver")
 ball(s,"pearl_of_the_depths",(0,1.35,.38),(.16,.16,.12),"ivory")
 base(s,"ocean");save(s,"olokun")

BUILDERS=[olodumare,obatala,ogun,shango,yemoja,oshun,oya,eshu,orunmila,osanyin,babalu_aye,olokun]
for build in BUILDERS: build()
expected={"olodumare","obatala","ogun","shango","yemoja","oshun","oya","eshu","orunmila","osanyin","babalu_aye","olokun"}
actual={p.stem for p in OUT.glob("*.glb")}
assert actual==expected,(sorted(actual),sorted(expected))
print("Generated 12 bespoke Yoruba deity GLB models.")
