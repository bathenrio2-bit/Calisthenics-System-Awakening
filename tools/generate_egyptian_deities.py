#!/usr/bin/env python3
"""Egyptian pantheon: twelve individually authored anatomical GLB sculpts.
Primitive helpers are shared; complete body/head recipes are deity-specific.
"""
from pathlib import Path
import math
import trimesh
import numpy as np

OUT=Path("app/src/main/assets/models/deities/egypt")
OUT.mkdir(parents=True,exist_ok=True)
C={
 "gold":[.88,.62,.16,1],"lapis":[.08,.22,.62,1],"ivory":[.88,.82,.68,1],
 "obsidian":[.045,.055,.09,1],"jade":[.08,.42,.29,1],"bronze":[.48,.25,.10,1],
 "silver":[.62,.70,.78,1],"sand":[.72,.56,.32,1],"crimson":[.62,.06,.08,1],
 "turquoise":[.05,.55,.58,1],"black":[.07,.06,.055,1],"white":[.94,.91,.82,1]
}
def add(s,n,m,c,metal=.35):
 m.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(baseColorFactor=C[c],metallicFactor=metal,roughnessFactor=.42))
 s.add_geometry(m,geom_name=n,node_name=n)
def ball(s,n,p,sz,c):
 m=trimesh.creation.icosphere(subdivisions=2,radius=1);m.apply_scale(sz);m.apply_translation(p);add(s,n,m,c)
def rod(s,n,a,b,r,c):
 a=np.asarray(a, dtype=float);b=np.asarray(b, dtype=float);d=b-a
 m=trimesh.creation.cylinder(radius=r,height=float((d@d)**.5),sections=12)
 m.apply_transform(trimesh.geometry.align_vectors([0,0,1],d));m.apply_translation((a+b)/2);add(s,n,m,c,.65)
def cone(s,n,a,b,r,c):
 a=np.asarray(a, dtype=float);b=np.asarray(b, dtype=float);d=b-a
 m=trimesh.creation.cone(radius=r,height=float((d@d)**.5),sections=12)
 m.apply_transform(trimesh.geometry.align_vectors([0,0,1],d));m.apply_translation((a+b)/2);add(s,n,m,c,.6)
def ring(s,n,p,R,r,c):
 m=trimesh.creation.torus(major_radius=R,minor_radius=r,major_sections=24,minor_sections=8)
 m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]));m.apply_translation(p);add(s,n,m,c,.72)
def box(s,n,p,sz,c):
 m=trimesh.creation.box(extents=sz);m.apply_translation(p);add(s,n,m,c,.55)
def human_legs(s,c="gold",width=.3):
 for x in (-width,width):
  ball(s,"thigh_"+str(x),(x,.77,0),(.19,.42,.18),c)
  ball(s,"shin_"+str(x),(x,.34,.02),(.13,.34,.14),"bronze")
  ball(s,"foot_"+str(x),(x,.09,.13),(.19,.10,.29),"black")
def royal_kilt(s,c):
 ball(s,"broad_waist",(0,1.05,0),(.43,.18,.3),"gold")
 for x in (-.22,0,.22):
  box(s,"pleated_kilt",(x,.72,.16),(.19,.62,.08),c)
def falcon_head(s,beak="gold"):
 ball(s,"falcon_cranium",(0,2.38,0),(.28,.34,.26),"gold")
 ball(s,"falcon_cheek",(0,2.22,.08),(.24,.18,.23),"lapis")
 cone(s,"hooked_beak",(0,2.35,.22),(0,2.06,.53),.14,beak)
 for x in (-.16,.16):
  ball(s,"eye_socket_"+str(x),(x,2.46,.21),(.075,.085,.045),"obsidian")
  ball(s,"eye_glint_"+str(x),(x,2.47,.25),(.025,.025,.018),"gold")
def jackal_head(s):
 ball(s,"jackal_skull",(0,2.35,0),(.27,.31,.23),"obsidian")
 for x in (-.17,.17):
  cone(s,"upright_jackal_ear",(x,2.52,0),(x*1.35,3.02,-.02),.12,"black")
 cone(s,"long_muzzle",(0,2.28,.15),(0,2.08,.52),.16,"black")
 for x in (-.14,.14):ball(s,"amber_eye",(x,2.43,.2),(.045,.04,.03),"gold")
def osiris_crown(s):
 ball(s,"mummy_head",(0,2.28,0),(.25,.3,.22),"ivory")
 box(s,"atef_tall_crown",(0,2.78,0),(.25,.78,.22),"white")
 for x in (-.24,.24):cone(s,"atef_feather",(x,2.48,0),(x*1.6,3.12,0),.10,"white")
def staff(s,x,top,c="gold"):
 rod(s,"royal_staff",(x,.18,0),(x,top,0),.055,c)
def finish(s,name):
 ring(s,"ground_sigil",(0,.025,0),.7,.035,"gold")
 s.export(OUT/(name+".glb"))

def re():
 s=trimesh.Scene();human_legs(s,"gold",.27)
 ball(s,"solar_pectoral",(0,1.55,0),(.47,.58,.3),"gold")
 ball(s,"sun_disk_face",(0,2.27,0),(.27,.29,.24),"gold");falcon_head(s)
 ring(s,"solar_disk",(0,2.82,-.12),.42,.09,"gold")
 for i in range(16):
  a=math.tau*i/16;cone(s,"sun_ray",(.42*math.cos(a),2.82+.42*math.sin(a),-.12),(.66*math.cos(a),2.82+.66*math.sin(a),-.12),.055,"gold")
 royal_kilt(s,"white");staff(s,.72,2.5);finish(s,"re")
def anubis():
 s=trimesh.Scene();human_legs(s,"obsidian",.22)
 ball(s,"lean_canid_torso",(0,1.48,0),(.34,.58,.25),"obsidian")
 ball(s,"ribbed_gold_collar",(0,1.92,.08),(.48,.16,.3),"gold");jackal_head(s)
 ball(s,"long_funeral_tail",(0,.98,-.38),(.10,.38,.12),"black")
 for x in (-.42,.42):rod(s,"slender_arm",(x,1.8,0),(x*1.25,1.05,.1),.09,"obsidian")
 box(s,"shendyt",(0,.92,.16),(.62,.42,.12),"gold")
 staff(s,.78,2.55,"black");finish(s,"anubis")
def osiris():
 s=trimesh.Scene()
 ball(s,"wrapped_lower_mummy",(0,.82,0),(.38,.78,.3),"ivory")
 for y in (.55,.72,.89,1.06,1.23):ring(s,"linen_band_"+str(y),(0,y,0),.34,.045,"white")
 ball(s,"wrapped_chest",(0,1.62,0),(.36,.48,.29),"ivory");osiris_crown(s)
 for x in (-.12,.12):rod(s,"crossed_arm",(x,1.78,.2),(-x,1.28,.28),.075,"gold")
 staff(s,-.68,2.38);rod(s,"flail_handle",(.68,.35,0),(.68,1.95,0),.045,"gold")
 for i in range(3):ball(s,"flail_bead_"+str(i),(.68+i*.1,2.05+i*.13,0),(.07,.08,.07),"gold")
 finish(s,"osiris")
def isis():
 s=trimesh.Scene();human_legs(s,"sand",.25)
 ball(s,"slender_goddess_body",(0,1.5,0),(.32,.65,.23),"ivory")
 ball(s,"winged_shoulders",(0,1.86,-.02),(.52,.22,.28),"gold")
 ball(s,"human_face",(0,2.35,.02),(.22,.29,.2),"sand")
 for x in (-1,1):
  for j in range(5):cone(s,"feathered_wing_"+str(x)+"_"+str(j),(x*.27,1.9-j*.12,0),(x*(.82+j*.12),2.45-j*.28,-.08),.105,"turquoise")
 box(s,"throne_glyph",(0,2.83,0),(.34,.24,.2),"gold")
 royal_kilt(s,"turquoise");finish(s,"isis")
def horus():
 s=trimesh.Scene();human_legs(s,"gold",.3)
 ball(s,"falcon_breast",(0,1.55,0),(.42,.58,.31),"gold")
 for x in (-1,1):
  ball(s,"folded_wing_"+str(x),(x*.38,1.75,-.08),(.28,.48,.16),"lapis")
 falcon_head(s,"gold")
 cone(s,"double_crown",(0,2.7,0),(0,3.32,0),.13,"white")
 ring(s,"uraeus",(0,2.88,.08),.26,.045,"gold")
 royal_kilt(s,"white");finish(s,"horus")
def seth():
 s=trimesh.Scene();human_legs(s,"crimson",.32)
 ball(s,"desert_beast_torso",(0,1.48,0),(.48,.62,.3),"crimson")
 ball(s,"set_animal_long_neck",(0,2.02,-.03),(.19,.47,.18),"crimson")
 ball(s,"set_animal_skull",(0,2.43,0),(.25,.26,.2),"obsidian")
 cone(s,"elongated_curved_snout",(0,2.4,.15),(0,2.28,.63),.12,"black")
 for x in (-.17,.17):box(s,"square_set_ear",(x,2.76,0),(.13,.48,.12),"crimson")
 for x in (-.12,.12):ball(s,"red_eye",(x,2.47,.19),(.04,.04,.025),"gold")
 for x in (-1,1):cone(s,"desert_spine",(x*.3,1.9,0),(x*.65,2.18,0),.10,"gold")
 staff(s,.76,2.62,"black");finish(s,"seth")
def thot():
 s=trimesh.Scene();ball(s,"ibis_body",(0,1.22,0),(.42,.52,.25),"ivory")
 for x in (-.26,.26):
  rod(s,"stilt_leg",(x,.92,0),(x,.12,.02),.055,"black")
  ball(s,"three_toed_foot",(x,.08,.2),(.16,.06,.23),"black")
 ball(s,"ibis_neck",(0,1.82,0),(.16,.55,.16),"ivory")
 ball(s,"ibis_head",(0,2.36,0),(.22,.24,.2),"white")
 cone(s,"long_ibis_bill",(0,2.32,.16),(0,2.18,.72),.10,"black")
 for x in (-.13,.13):ball(s,"moon_eye",(x,2.42,.15),(.04,.045,.025),"gold")
 cone(s,"plume",(0,2.55,-.05),(0,3.12,-.05),.09,"gold")
 ring(s,"lunar_crescent",(0,2.94,-.1),.32,.055,"silver")
 staff(s,.72,2.5);finish(s,"thot")
def bastet():
 s=trimesh.Scene();ball(s,"feline_haunches",(0,.82,0),(.56,.45,.32),"black")
 for x in (-.38,.38):
  rod(s,"digitigrade_hindleg",(x,.86,0),(x*1.12,.15,.12),.12,"black")
  ball(s,"paw",(x*1.12,.12,.2),(.22,.12,.25),"gold")
 ball(s,"upright_feline_spine",(0,1.45,-.08),(.3,.55,.25),"black")
 ball(s,"cat_head",(0,2.12,.04),(.28,.29,.24),"black")
 for x in (-.17,.17):
  cone(s,"cat_ear",(x,2.3,0),(x*1.35,2.72,0),.10,"black")
  ball(s,"cat_eye",(x,2.15,.22),(.05,.04,.025),"gold")
 ball(s,"muzzle",(0,2.02,.22),(.14,.11,.12),"ivory")
 rod(s,"curled_tail",(0,.95,-.35),(.22,1.42,-.52),.07,"black")
 ring(s,"cat_collar",(0,1.72,.05),.3,.07,"gold")
 finish(s,"bastet")
def hathor():
 s=trimesh.Scene();human_legs(s,"sand",.27)
 ball(s,"cow_bellied_torso",(0,1.48,0),(.48,.62,.31),"ivory")
 ball(s,"cow_face",(0,2.3,0),(.27,.3,.23),"sand")
 for x in (-1,1):
  cone(s,"lyre_horn",(x*.18,2.42,0),(x*.48,2.98,-.02),.12,"gold")
  ball(s,"cow_ear",(x*.3,2.34,0),(.22,.12,.1),"sand")
 ring(s,"solar_crown",(0,2.86,0),.3,.09,"gold")
 ball(s,"sun_between_horns",(0,2.86,.02),(.19,.2,.17),"gold")
 ring(s,"menat_collar",(0,1.92,.12),.38,.07,"turquoise")
 royal_kilt(s,"white");finish(s,"hathor")
def sekhmet():
 s=trimesh.Scene();human_legs(s,"gold",.34)
 ball(s,"lioness_muscular_chest",(0,1.58,0),(.52,.65,.35),"gold")
 ball(s,"lioness_mane",(0,2.12,-.04),(.39,.42,.3),"crimson")
 ball(s,"lioness_muzzle",(0,2.28,.18),(.25,.2,.22),"sand")
 for x in (-.16,.16):
  ball(s,"lion_eye",(x,2.4,.2),(.06,.05,.035),"obsidian")
  cone(s,"fang",(x,2.19,.28),(x,2.03,.3),.045,"ivory")
 for x in (-1,1):
  ball(s,"lion_ear",(x*.28,2.46,0),(.12,.13,.1),"gold")
 ring(s,"solar_uraeus",(0,2.78,-.05),.32,.07,"gold")
 royal_kilt(s,"crimson");staff(s,.78,2.5);finish(s,"sekhmet")
def sobek():
 s=trimesh.Scene();ball(s,"crocodile_tail_base",(0,.86,-.3),(.48,.3,.52),"jade")
 for j in range(5):cone(s,"tail_scute",(0,.9-j*.12,-.55-j*.12),(0,1.18-j*.12,-.72-j*.12),.10,"gold")
 ball(s,"reptile_torso",(0,1.32,0),(.55,.48,.38),"jade")
 for x in (-1,1):
  rod(s,"crocodile_leg",(x*.36,1.18,0),(x*.62,.45,.18),.14,"jade")
  for k in range(3):cone(s,"claw",(x*.62+(k-1)*.07,.45,.25),(x*.62+(k-1)*.1,.3,.42),.045,"ivory")
 ball(s,"armored_neck",(0,1.78,.1),(.28,.4,.27),"jade")
 ball(s,"crocodile_skull",(0,2.12,.12),(.36,.24,.3),"jade")
 box(s,"long_flat_snout",(0,2.02,.42),(.58,.13,.55),"jade")
 for x in (-.22,-.11,.11,.22):cone(s,"visible_croc_tooth",(x,2.02,.65),(x,1.9,.68),.035,"ivory")
 for x in (-.22,.22):ball(s,"reptile_eye",(x,2.26,.31),(.07,.06,.05),"gold")
 finish(s,"sobek")
def amon():
 s=trimesh.Scene();human_legs(s,"ivory",.29)
 ball(s,"ram_chested_torso",(0,1.52,0),(.44,.62,.3),"ivory")
 ball(s,"ram_head",(0,2.28,0),(.28,.29,.24),"sand")
 for x in (-1,1):
  # Spiral horns built as segmented arcs, not human crown spikes.
  for j in range(8):
   a=j*.48;px=x*(.23+.22*math.sin(a));py=2.3+.34*math.cos(a)
   ball(s,"ram_horn_segment_"+str(x)+"_"+str(j),(px,py,-.02),(.105,.11,.10),"gold")
  ball(s,"ram_eye",(x*.14,2.32,.2),(.045,.04,.03),"obsidian")
 box(s,"double_plume_crown",(0,2.93,0),(.3,.18,.2),"gold")
 for x in (-.12,.12):cone(s,"tall_plume",(x,2.98,0),(x,3.58,0),.09,"turquoise")
 royal_kilt(s,"turquoise");staff(s,.78,2.55);finish(s,"amon")

BUILDERS=[re,anubis,osiris,isis,horus,seth,thot,bastet,hathor,sekhmet,sobek,amon]
NAMES=["re","anubis","osiris","isis","horus","seth","thot","bastet","hathor","sekhmet","sobek","amon"]
if __name__=="__main__":
 for name,fn in zip(NAMES,BUILDERS):fn()
 files=list(OUT.glob("*.glb"))
 if len(files)!=12 or any(p.stat().st_size<1000 for p in files):raise SystemExit("Egyptian sculpt validation failed")
 print("Generated 12 individually authored Egyptian deity anatomies.")
