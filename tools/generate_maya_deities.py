#!/usr/bin/env python3
"""Twelve distinct Maya-inspired deity and mythic-being GLB sculpts."""
from pathlib import Path
import math
import numpy as np
import trimesh

OUT=Path("app/src/main/assets/models/deities/maya")
OUT.mkdir(parents=True,exist_ok=True)
for old in OUT.glob("*.glb"): old.unlink()

P={
 "lapis":[.035,.16,.42,1],"copper":[.62,.24,.10,1],"sand":[.62,.48,.29,1],
 "jade":[.08,.38,.27,1],"turquoise":[.02,.52,.52,1],"obsidian":[.025,.035,.055,1],
 "bone":[.82,.76,.61,1],"gold":[.88,.59,.16,1],"red":[.52,.045,.035,1],
 "cream":[.91,.84,.66,1],"green":[.12,.34,.12,1],"violet":[.25,.12,.38,1],
 "blue":[.08,.34,.68,1],"black":[.018,.016,.025,1]
}
def add(s,n,m,c):
 m.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(baseColorFactor=P[c],metallicFactor=.42,roughnessFactor=.48))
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
def base(s,c="obsidian"):
 m=trimesh.creation.cylinder(radius=.78,height=.14,sections=24);m.apply_translation((0,-.08,0));add(s,"carved_ceremonial_plinth",m,c)
 ring(s,"jade_inlay",(0,0,0),.66,.025,"gold")
def feather_fan(s,origin,side,c,scale=1):
 ox,oy,oz=origin
 for i in range(6):
  x=ox+side*(.18+i*.105)*scale;y=oy+.45*scale-i*.045*scale
  rod(s,"fan_quill",origin,(x,y,oz-.05),.035*scale,c)
  cone(s,"layered_feather",(x,y,oz-.05),(x+side*.11*scale,y-.35*scale,oz-.06),.085*scale,c)
def mask(s,y=2.2,c="jade"):
 ball(s,"ceremonial_mask",(0,y,.18),(.31,.34,.22),c)
 for side in [-1,1]:
  ball(s,"mask_eye",(side*.13,y+.03,.38),(.065,.07,.035),"gold")
 cone(s,"mask_fang",(-.08,y-.17,.32),(-.1,y-.35,.4),.055,"bone")
 cone(s,"mask_fang",(.08,y-.17,.32),(.1,y-.35,.4),.055,"bone")
def save(s,n):
 p=OUT/(n+".glb");s.export(p);assert p.is_file() and p.stat().st_size>1800,(n,p.stat().st_size)

def itzamna():
 s=trimesh.Scene()
 # Elder celestial creator represented as a long-bodied feathered sky-serpent.
 ball(s,"serpent_coiled_body",(0,.72,0),(.72,.42,.38),"cream")
 rod(s,"arched_neck",(0,.85,0),(0,1.9,.05),.22,"jade")
 ball(s,"aged_serpent_head",(0,2.08,.08),(.34,.28,.27),"bone")
 for side in [-1,1]:
  cone(s,"serpent_horn",(side*.18,2.22,.02),(side*.42,2.62,0),.095,"gold")
  feather_fan(s,(side*.2,1.9,-.08),side,"lapis",.8)
 for i in range(5):
  a=i*.45;ball(s,"scale_rosette",(.5*math.cos(a),.75+.22*math.sin(a),.31),(.13,.1,.07),"copper")
 ring(s,"celestial_serpent_aureole",(0,2.35,-.35),.7,.045,"gold")
 base(s);save(s,"itzamna")
def kukulkan():
 s=trimesh.Scene()
 # Huge feathered serpent with a broad, unmistakably reptilian horizontal body.
 ball(s,"serpent_trunk",(0,.75,0),(1.0,.38,.43),"copper")
 for i in range(7):
  x=-.72+i*.24
  cone(s,"back_feather",(x,1.0,0),(x,1.55+(i%2)*.12,-.02),.12,"jade")
 rod(s,"towering_serpent_neck",(0,.85,0),(0,1.95,.08),.24,"jade")
 ball(s,"feathered_dragon_head",(0,2.12,.12),(.42,.28,.32),"lapis")
 for side in [-1,1]:
  cone(s,"curved_fang",(side*.2,2.02,.34),(side*.23,1.78,.42),.07,"bone")
  feather_fan(s,(side*.22,2.0,-.05),side,"gold",1.25)
 for side in [-1,1]:
  rod(s,"serpent_coil",(side*.55,.6,-.1),(side*.85,.25,-.2),.12,"copper")
 ring(s,"feathered_sky_halo",(0,2.25,-.42),.8,.05,"gold")
 base(s);save(s,"kukulkan")
def chaac():
 s=trimesh.Scene()
 # Rain god: broad amphibian body, four bent arms, curled proboscis and storm mask.
 ball(s,"frog_like_barrel",(0,1.0,0),(.68,.58,.48),"turquoise")
 ball(s,"shoulder_mantle",(0,1.65,0),(.55,.35,.42),"lapis")
 mask(s,2.15,"jade")
 rod(s,"trunk_like_rain_nose",(0,2.08,.36),(0,1.68,.65),.13,"turquoise")
 for side in [-1,1]:
  ball(s,"bulging_eye",(side*.25,2.35,.2),(.14,.14,.12),"gold")
  rod(s,"upper_arm",(side*.42,1.72,0),(side*.78,1.35,.12),.13,"jade")
  rod(s,"lower_arm",(side*.78,1.35,.12),(side*.65,.95,.25),.11,"turquoise")
  rod(s,"hind_leg",(side*.38,.85,-.05),(side*.68,.25,.08),.18,"jade")
  rod(s,"rain_staff",(side*.9,.4,0),(side*.9,2.45,0),.055,"copper")
 for i in range(7):
  cone(s,"lightning_tine",(-.6+i*.2,2.65,-.05),(-.68+i*.2,2.95,.0),.055,"gold")
 ring(s,"rain_cloud_ring",(0,2.62,-.25),.7,.06,"blue")
 base(s);save(s,"chaac")
def ix_chel():
 s=trimesh.Scene()
 # Lunar water-weaver: long aquatic lower body, webbed fins and moon mirror.
 ball(s,"serpentine_aquatic_tail",(0,.62,0),(.58,.42,.48),"lapis")
 rod(s,"rising_spine",(0,.72,0),(0,1.7,.05),.19,"turquoise")
 ball(s,"moon_goddess_face",(0,1.98,.08),(.3,.34,.24),"cream")
 for side in [-1,1]:
  cone(s,"fin_spike",(side*.12,.7,-.05),(side*.62,.38,-.1),.18,"jade")
  rod(s,"floating_arm",(side*.28,1.7,0),(side*.65,1.25,.15),.085,"cream")
  ring(s,"wrist_orbit",(side*.68,1.22,.15),.16,.035,"gold")
 ring(s,"crescent_moon",(0,2.45,-.08),.46,.075,"gold")
 ball(s,"jade_mirror",(0,1.38,.36),(.24,.24,.06),"jade")
 ring(s,"mirror_frame",(0,1.38,.36),.29,.04,"gold")
 for i in range(5):
  ball(s,"water_pearl",(-.48+i*.24,1.05,-.3),(.07,.07,.07),"turquoise")
 base(s,"lapis");save(s,"ix_chel")
def ah_puch():
 s=trimesh.Scene()
 # Death lord as an exposed skeletal giant with rib cage, skull and dangling vertebrae.
 ball(s,"pelvic_bone",(0,.72,0),(.48,.28,.3),"bone")
 rod(s,"spinal_column",(0,.75,0),(0,2.05,0),.09,"bone")
 for y in [1.0,1.2,1.4,1.6,1.8]:
  rod(s,"rib_left",(0,y,.04),(-.48,y+.08,.1),.055,"bone")
  rod(s,"rib_right",(0,y,.04),(.48,y+.08,.1),.055,"bone")
 ball(s,"death_skull",(0,2.25,.05),(.34,.36,.28),"bone")
 for side in [-1,1]:
  ball(s,"hollow_eye",(side*.14,2.3,.28),(.085,.1,.04),"obsidian")
  rod(s,"skeletal_arm",(side*.4,1.75,0),(side*.75,1.15,.05),.07,"bone")
  rod(s,"ulna",(side*.75,1.15,.05),(side*.9,.75,.1),.05,"bone")
  cone(s,"rib_crown",(side*.2,2.48,0),(side*.42,2.95,-.02),.1,"copper")
 for i in range(7):
  ball(s,"hanging_vertebra",(-.55+i*.18,.42,-.22),(.07,.1,.07),"copper")
 ring(s,"underworld_orbit",(0,2.25,-.42),.7,.05,"violet")
 base(s,"black");save(s,"ah_puch")
def kinich_ahau():
 s=trimesh.Scene()
 # Solar centaur: feline forequarters merged into a powerful four-legged body.
 ball(s,"jaguar_horse_body",(0,.9,0),(.85,.42,.4),"gold")
 ball(s,"solar_chest",(0,1.55,.02),(.48,.48,.34),"copper")
 mask(s,2.05,"gold")
 for side in [-1,1]:
  rod(s,"foreleg",(side*.42,1.15,.05),(side*.55,.12,.08),.14,"copper")
  rod(s,"hindleg",(side*.55,.8,-.18),(side*.68,.12,-.18),.16,"gold")
  rod(s,"warrior_arm",(side*.38,1.72,0),(side*.75,1.35,.12),.1,"copper")
  cone(s,"sun_crown_ray",(side*.18,2.32,0),(side*.4,2.75,0),.1,"gold")
 ring(s,"great_sun_disc",(0,2.35,-.4),.72,.1,"gold")
 for i in range(12):
  a=math.tau*i/12
  cone(s,"solar_ray",(.72*math.cos(a),2.35+.72*math.sin(a),-.4),(1.0*math.cos(a),2.35+1.0*math.sin(a),-.4),.06,"copper")
 rod(s,"sun_spear",(.95,.3,0),(.95,2.4,0),.055,"lapis")
 base(s);save(s,"kinich_ahau")
def hun_hunahpu():
 s=trimesh.Scene()
 # Maize hero: segmented plant/insect hybrid, seed pods and a husk crown.
 ball(s,"maize_pod_abdomen",(0,1.05,0),(.52,.72,.34),"gold")
 for y in [.65,.9,1.15,1.4]:
  ring(s,"kernel_segment",(0,y,.18),.35,.045,"copper","y")
 rod(s,"green_stalk_neck",(0,1.55,0),(0,2.0,0),.13,"green")
 ball(s,"maize_seed_head",(0,2.15,0),(.28,.38,.24),"cream")
 for side in [-1,1]:
  rod(s,"jointed_maize_leg",(side*.28,.8,0),(side*.55,.12,.05),.085,"green")
  rod(s,"jointed_maize_arm",(side*.35,1.5,0),(side*.72,1.85,.05),.07,"green")
  feather_fan(s,(side*.15,2.35,-.1),side,"jade",.7)
 for i in range(5):
  cone(s,"maize_husk",(0,2.35,0),( -.35+i*.17,2.95,.02),.09,"green")
 ball(s,"golden_cob_scepter",(.8,1.35,.1),(.12,.42,.12),"gold")
 base(s,"jade");save(s,"hun_hunahpu")
def ixbalanque():
 s=trimesh.Scene()
 # Jaguar twin: low, four-limbed spotted feline with a humanlike masked upper torso.
 ball(s,"jaguar_body",(0,.72,0),(.78,.42,.42),"copper")
 ball(s,"raised_shoulders",(0,1.42,.02),(.42,.42,.32),"gold")
 ball(s,"jaguar_head",(0,1.92,.1),(.36,.3,.28),"gold")
 for side in [-1,1]:
  ball(s,"rounded_jaguar_ear",(side*.25,2.15,.05),(.12,.14,.1),"obsidian")
  rod(s,"front_paw_leg",(side*.42,1.1,.08),(side*.55,.12,.12),.14,"copper")
  rod(s,"rear_paw_leg",(side*.48,.72,-.18),(side*.68,.12,-.18),.16,"gold")
  rod(s,"claw_arm",(side*.32,1.55,.05),(side*.7,1.05,.2),.1,"gold")
  for j in range(3):
   cone(s,"ivory_claw",(side*.7,1.05,.2),(side*(.76+j*.06),.9,.3),.035,"bone")
 rod(s,"long_jaguar_tail",(.68,.85,-.1),(1.12,1.35,-.1),.07,"copper")
 ball(s,"tail_tip",(1.14,1.38,-.1),(.14,.12,.12),"obsidian")
 for i in range(12):
  x=-.58+(i%4)*.36;y=.55+(i//4)*.28
  ball(s,"rosette_spot",(x,y,.39),(.055,.055,.025),"obsidian",1)
 ring(s,"twin_moon_ring",(0,2.25,-.3),.58,.04,"lapis")
 base(s);save(s,"ixbalanque")
def hunahpu():
 s=trimesh.Scene()
 # Blowgun hunter as an avian-draconic sentinel with long beak, wings and talons.
 ball(s,"feathered_torso",(0,1.35,0),(.42,.62,.3),"lapis")
 ball(s,"raptor_skull",(0,2.12,.05),(.3,.32,.26),"gold")
 cone(s,"long_blowgun_beak",(0,2.02,.25),(0,1.72,.68),.15,"copper")
 for side in [-1,1]:
  feather_fan(s,(side*.28,1.75,0),side,"jade",1.35)
  rod(s,"raptor_thigh",(side*.2,1.0,0),(side*.38,.5,.05),.12,"copper")
  rod(s,"raptor_shin",(side*.38,.5,.05),(side*.42,.15,.15),.07,"gold")
  for j in range(3):
   cone(s,"talon",(side*.42,.15,.15),(side*(.48+j*.07),.02,.3),.04,"bone")
 ring(s,"feathered_circlet",(0,2.42,-.1),.4,.05,"gold")
 rod(s,"ceremonial_blowgun",(.55,1.1,.15),(.55,2.65,.15),.045,"copper")
 for i in range(4):
  cone(s,"tail_feather",(.15+i*.08,.85,-.2),(.35+i*.13,.35,-.25),.07,"jade")
 base(s);save(s,"hunahpu")
def yum_kaax():
 s=trimesh.Scene()
 # Maize/forest guardian: towering plant humanoid with bark trunk legs and leaf mantle.
 ball(s,"bark_pelvis",(0,1.0,0),(.48,.35,.34),"copper")
 rod(s,"tree_trunk_torso",(0,1.05,0),(0,2.05,0),.23,"green")
 ball(s,"maize_cob_head",(0,2.25,.05),(.28,.42,.22),"gold")
 for side in [-1,1]:
  rod(s,"branch_arm",(side*.2,1.85,0),(side*.72,1.45,.05),.12,"copper")
  for j in range(3):
   cone(s,"leaf_finger",(side*.72,1.45,.05),(side*(.9+j*.1),1.75-j*.18,.08),.08,"green")
  rod(s,"root_leg",(side*.2,.95,0),(side*.35,.12,.05),.17,"copper")
 for i in range(7):
  cone(s,"leaf_crown",(-.3+i*.1,2.45,0),(-.55+i*.18,3.05,.02),.09,"green")
 for i in range(5):
  ball(s,"maize_kernel",(-.2+i*.1,1.6,.24),(.06,.08,.04),"gold",1)
 rod(s,"maize_staff",(.9,.2,0),(.9,2.55,0),.06,"jade")
 ball(s,"cob_staff_head",(.9,2.6,0),(.16,.3,.16),"gold")
 base(s,"green");save(s,"yum_kaax")
def ek_chuah():
 s=trimesh.Scene()
 # Merchant-warrior with scorpion lower anatomy, segmented tail and massive pincers.
 ball(s,"scorpion_carapace",(0,.85,0),(.62,.42,.38),"obsidian")
 ball(s,"merchant_chest",(0,1.55,.02),(.38,.48,.28),"copper")
 mask(s,2.0,"red")
 for side in [-1,1]:
  rod(s,"pincer_arm",(side*.32,1.55,0),(side*.7,1.15,.15),.12,"copper")
  ball(s,"pincer_joint",(side*.72,1.12,.16),(.18,.16,.15),"gold")
  cone(s,"pincer_inner",(side*.78,1.1,.2),(side*.98,1.22,.22),.07,"copper")
  cone(s,"pincer_outer",(side*.78,1.1,.12),(side*.98,.98,.15),.07,"copper")
  rod(s,"scorpion_leg",(side*.35,.75,0),(side*.72,.25,.02),.09,"obsidian")
  rod(s,"scorpion_leg",(side*.45,.8,-.1),(side*.78,.45,-.2),.08,"red")
 # Raised segmented tail ending in a hooked stinger.
 pts=[(.35,.95,-.2),(.62,1.35,-.2),(.55,1.75,-.2),(.3,2.05,-.2),(.18,2.35,-.15)]
 for a,b in zip(pts,pts[1:]): rod(s,"segmented_scorpion_tail",a,b,.105,"obsidian")
 cone(s,"venom_stinger",pts[-1],(.08,2.68,-.12),.12,"red")
 ball(s,"trade_bundle",(0,1.25,.36),(.24,.2,.1),"jade")
 base(s);save(s,"ek_chuah")
def huracan():
 s=trimesh.Scene()
 # Storm spirit: tornado body, bird skull mask, asymmetrical wings and lightning.
 for i in range(6):
  y=.35+i*.27;r=.68-i*.075
  ring(s,"cyclone_vortex",(0,y,0),r,.075,"turquoise" if i%2 else "lapis")
 ball(s,"storm_core",(0,1.25,0),(.24,.8,.24),"blue")
 ball(s,"avian_storm_mask",(0,2.2,.08),(.3,.28,.24),"bone")
 cone(s,"hooked_beak",(0,2.12,.28),(0,1.85,.52),.12,"gold")
 feather_fan(s,(-.22,1.95,0),-1,"lapis",1.4)
 feather_fan(s,(.22,1.95,0),1,"cream",.9)
 for side in [-1,1]:
  cone(s,"lightning_arc",(side*.4,1.65,0),(side*.85,2.1,.05),.07,"gold")
  cone(s,"lightning_fork",(side*.85,2.1,.05),(side*1.05,1.8,.05),.045,"cream")
 ring(s,"storm_eye",(0,2.55,-.25),.55,.055,"gold")
 for i in range(5):
  ball(s,"rain_orb",(-.6+i*.3,.4+(i%2)*.2,.35),(.07,.07,.07),"blue")
 base(s,"obsidian");save(s,"huracan")

BUILDERS=[itzamna,kukulkan,chaac,ix_chel,ah_puch,kinich_ahau,hun_hunahpu,ixbalanque,hunahpu,yum_kaax,ek_chuah,huracan]
NAMES=["itzamna","kukulkan","chaac","ix_chel","ah_puch","kinich_ahau","hun_hunahpu","ixbalanque","hunahpu","yum_kaax","ek_chuah","huracan"]
assert len(BUILDERS)==12
for fn in BUILDERS: fn()
made={p.stem for p in OUT.glob("*.glb")}
assert made==set(NAMES),f"Expected 12 Maya assets, got {sorted(made)}"
print("Validated twelve distinct Maya mythology GLB sculpts.")
