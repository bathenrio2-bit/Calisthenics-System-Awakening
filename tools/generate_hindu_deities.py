#!/usr/bin/env python3
from pathlib import Path
import math, numpy as np, trimesh
O=Path("app/src/main/assets/models/deities/hindu"); O.mkdir(parents=True,exist_ok=True)
for p in O.glob("*.glb"): p.unlink()
C={"gold":[.85,.55,.12,1],"blue":[.04,.18,.48,1],"ivory":[.9,.84,.7,1],"red":[.55,.03,.04,1],"green":[.08,.34,.16,1],"silver":[.7,.76,.8,1],"black":[.025,.018,.03,1],"pink":[.85,.25,.48,1],"orange":[.95,.25,.025,1],"white":[.93,.92,.82,1],"stone":[.28,.25,.22,1],"jade":[.04,.4,.29,1],"bronze":[.4,.2,.08,1],"cyan":[.02,.62,.78,1]}
def add(s,n,m,c):
 m.visual=trimesh.visual.TextureVisuals(material=trimesh.visual.material.PBRMaterial(baseColorFactor=C[c],metallicFactor=.4,roughnessFactor=.42));s.add_geometry(m,geom_name=n,node_name=n)
def b(s,n,p,sc,c):
 m=trimesh.creation.icosphere(subdivisions=2);m.apply_scale(sc);m.apply_translation(p);add(s,n,m,c)
def r(s,n,a,z,rad,c):
 a=np.array(a,float);z=np.array(z,float);v=z-a;m=trimesh.creation.cylinder(radius=rad,height=np.linalg.norm(v),sections=12);m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+z)/2);add(s,n,m,c)
def q(s,n,a,z,rad,c):
 a=np.array(a,float);z=np.array(z,float);v=z-a;m=trimesh.creation.cone(radius=rad,height=np.linalg.norm(v),sections=12);m.apply_transform(trimesh.geometry.align_vectors([0,0,1],v));m.apply_translation((a+z)/2);add(s,n,m,c)
def ring(s,n,p,R,rad,c):
 m=trimesh.creation.torus(major_radius=R,minor_radius=rad,major_sections=24,minor_sections=8);m.apply_transform(trimesh.transformations.rotation_matrix(math.pi/2,[1,0,0]));m.apply_translation(p);add(s,n,m,c)
def base(s): ring(s,"temple_plinth",(0,.05,0),.7,.05,"stone")
def human(s,skin,cloth,extra=0):
 b(s,"torso",(0,1.6,0),(.38,.56,.24),cloth);b(s,"head",(0,2.4,0),(.25,.3,.22),skin)
 for x in [-1,1]:
  r(s,"leg",(x*.17,1.12,0),(x*.2,.12,0),.13,cloth);r(s,"arm",(x*.3,1.95,0),(x*.62,1.35,.04),.09,skin)
 for i in range(extra):
  x=-1 if i%2==0 else 1;y=1.8-(i//2)*.24;r(s,"extra_arm",(x*.3,y,0),(x*.78,y+.15,.1),.065,skin)
def save(s,n):
 p=O/(n+".glb");s.export(p);assert p.exists() and p.stat().st_size>1800,n
def brahma():
 s=trimesh.Scene();human(s,"ivory","orange",2)
 for i,a in enumerate([0,math.pi/2,math.pi,3*math.pi/2]):
  x=.22*math.sin(a);z=.22*math.cos(a);b(s,"face"+str(i),(x,2.45,z),(.17,.2,.16),"ivory")
  b(s,"eye"+str(i),(x,2.48,z+.14),(.035,.035,.025),"black")
 ring(s,"four_face_crown",(0,2.8,0),.5,.07,"gold");base(s);save(s,"brahma")
def vishnu():
 s=trimesh.Scene();human(s,"blue","gold",2)
 ring(s,"sudarshana_disc",(1,2.1,0),.32,.07,"gold");r(s,"mace_staff",(-.9,.4,0),(-.9,2.4,0),.07,"gold");b(s,"mace_head",(-.9,2.45,0),(.2,.2,.2),"gold")
 q(s,"conch",(.8,1.25,.1),(1.05,1.65,.1),.18,"ivory");ring(s,"divine_halo",(0,2.5,-.35),.8,.05,"gold");base(s);save(s,"vishnu")
def shiva():
 s=trimesh.Scene();human(s,"blue","stone",2);b(s,"third_eye",(0,2.48,.22),(.05,.08,.03),"orange");ring(s,"crescent",(0,2.85,0),.2,.04,"ivory")
 r(s,"trident_staff",(.9,.2,0),(.9,3,0),.05,"bronze");r(s,"trident_cross",(.62,2.7,0),(1.18,2.7,0),.06,"silver")
 for x in [.62,.9,1.18]:q(s,"trident_prong",(x,2.68,0),(x,3.12 if x==.9 else 2.98,0),.07,"silver")
 for i in range(10):
  a=math.tau*i/10;b(s,"serpent_bead",(.35*math.cos(a),1.7,.3*math.sin(a)),(.09,.09,.09),"green")
 base(s);save(s,"shiva")
def lakshmi():
 s=trimesh.Scene();human(s,"pink","red",2)
 for layer in range(2):
  for i in range(12):
   a=math.tau*i/12;q(s,"lotus_petal",(0,.55+layer*.13,0),(.78*math.cos(a),.55+layer*.13,.78*math.sin(a)),.13,"pink")
 for x in [-1,1]:
  r(s,"lotus_stem",(x*.6,1.3,0),(x*.88,2.25,0),.035,"green")
  for i in range(6):q(s,"flower",(x*.88,2.25,0),(x*.88+.18*math.cos(i*math.tau/6),2.42,.18*math.sin(i*math.tau/6)),.05,"pink")
 ring(s,"fortune_crown",(0,2.8,-.1),.52,.06,"gold");base(s);save(s,"lakshmi")
def saraswati():
 s=trimesh.Scene();b(s,"swan_body",(0,1.1,0),(.7,.38,.34),"white");b(s,"swan_neck",(0,1.75,.12),(.18,.58,.18),"white");b(s,"swan_head",(0,2.25,.12),(.22,.2,.2),"white");q(s,"beak",(0,2.22,.3),(0,2.12,.55),.08,"orange")
 r(s,"veena_neck",(-.9,1.2,.35),(.9,2.25,.35),.045,"gold");b(s,"veena_gourd",(-.72,1.12,.35),(.25,.25,.2),"bronze");b(s,"veena_resonator",(.72,2.12,.35),(.2,.2,.16),"bronze")
 for i in range(7):r(s,"veena_string",(-.55+i*.04,1.3,.52),(.75+i*.02,2.15,.52),.009,"silver")
 ring(s,"sound_halo",(0,2.25,-.35),.72,.04,"gold");base(s);save(s,"saraswati")
def parvati():
 s=trimesh.Scene();human(s,"ivory","green",2)
 for x in [-1,1]:
  q(s,"mountain_diadem",(x*.15,2.72,0),(x*.4,3.22,0),.12,"silver")
  for j in range(4):r(s,"tiger_stripe",(x*(.35+j*.06),1.8-j*.22,.22),(x*(.35+j*.06),1.68-j*.22,.22),.04,"orange")
 ring(s,"himalayan_circlet",(0,2.8,-.1),.58,.06,"gold");base(s);save(s,"parvati")
def ganesha():
 s=trimesh.Scene();b(s,"pot_belly",(0,1.35,0),(.55,.65,.42),"orange");b(s,"elephant_head",(0,2.25,.05),(.48,.46,.38),"orange")
 for x in [-1,1]:
  b(s,"ear",(x*.52,2.35,0),(.32,.18,.08),"pink");q(s,"tusk",(x*.2,2.08,.32),(x*.28,1.9,.4),.09,"ivory");r(s,"leg",(x*.3,.9,0),(x*.36,.12,0),.2,"orange")
 for a,z in [((0,2.15,.36),(0,1.9,.58)),((0,1.9,.58),(.12,1.68,.64)),((.12,1.68,.64),(.32,1.72,.62))]:r(s,"curved_trunk",a,z,.12,"orange")
 for x in [-1,1]:
  r(s,"upper_arm",(x*.45,1.8,0),(x*.85,2.1,.1),.1,"orange");r(s,"lower_arm",(x*.45,1.55,0),(x*.9,1.35,.1),.09,"orange")
 b(s,"modak",(0,1.45,.65),(.16,.12,.12),"gold");ring(s,"elephant_crown",(0,2.72,0),.55,.07,"gold");base(s);save(s,"ganesha")
def kartikeya():
 s=trimesh.Scene();b(s,"peacock_body",(0,1.05,0),(.62,.32,.3),"blue");b(s,"peacock_neck",(0,1.55,.12),(.16,.48,.16),"blue");b(s,"peacock_head",(0,1.92,.12),(.18,.17,.16),"cyan")
 for i in range(11):
  a=math.pi*(.12+.76*i/10);end=(1.15*math.cos(a),1.25+1.05*math.sin(a),-.25);r(s,"tail_quill",(0,1.15,-.1),end,.035,"green");b(s,"eye_feather",end,(.11,.16,.045),"gold")
 human(s,"ivory","red");r(s,"vel_spear",(.82,.1,.2),(.82,3,.2),.045,"silver");q(s,"spear_tip",(.82,2.85,.2),(.82,3.25,.2),.1,"gold");base(s);save(s,"kartikeya")
def hanuman():
 s=trimesh.Scene();b(s,"simian_torso",(0,1.55,0),(.48,.62,.3),"ivory");b(s,"simian_head",(0,2.35,.05),(.32,.32,.27),"ivory");b(s,"muzzle",(0,2.2,.28),(.24,.16,.16),"white")
 for x in [-1,1]:b(s,"ear",(x*.32,2.42,0),(.12,.17,.08),"orange");r(s,"mighty_arm",(x*.38,1.95,0),(x*.78,1.05,.08),.17,"ivory");r(s,"leg",(x*.2,1.05,0),(x*.25,.12,0),.16,"ivory")
 r(s,"tail",(0.35,1.25,-.12),(.68,1.8,-.12),.07,"ivory");r(s,"tail",(0.68,1.8,-.12),(.58,2.65,-.12),.07,"ivory");ring(s,"tail_curl",(.58,2.82,-.12),.18,.06,"ivory")
 b(s,"mountain",(1,1.15,0),(.42,.38,.38),"green")
 for i in range(5):q(s,"mountain_peak",(1+(i-2)*.13,1.4,0),(1+(i-2)*.18,1.9,0),.12,"green")
 base(s);save(s,"hanuman")
def indra():
 s=trimesh.Scene();b(s,"airavata_body",(0,1,0),(.82,.45,.48),"white");b(s,"elephant_head",(0,1.62,.28),(.4,.42,.35),"white")
 for x in [-1,1]:
  b(s,"elephant_ear",(x*.42,1.75,.2),(.28,.2,.1),"ivory")
  for z in [-.18,.18]:r(s,"elephant_leg",(x*.5,.9,z),(x*.55,.12,z),.12,"silver")
  q(s,"tusk",(x*.22,1.48,.52),(x*.35,1.2,.72),.08,"gold")
 b(s,"indra_torso",(0,2.05,0),(.3,.4,.22),"blue");b(s,"indra_head",(0,2.55,0),(.22,.25,.2),"ivory");ring(s,"indra_crown",(0,2.82,0),.4,.06,"gold")
 r(s,"vajra_handle",(.72,1.65,0),(.72,2.65,0),.05,"gold")
 for x in [-1,1]:q(s,"vajra",(x*.72,2.5,0),(x*1,2.72,0),.08,"silver")
 base(s);save(s,"indra")
def kali():
 s=trimesh.Scene();human(s,"black","red",4)
 for i in range(14):
  a=math.tau*i/14;b(s,"skull_garland",(.48*math.cos(a),1.65+.48*math.sin(a),.25),(.09,.11,.08),"ivory")
 r(s,"sword_grip",(.95,.5,.1),(.95,1.25,.1),.05,"bronze");q(s,"curved_sword",(.95,1.2,.1),(1.3,2,.1),.09,"silver");ring(s,"flame_aura",(0,2.2,-.4),.9,.055,"orange")
 for i in range(9):
  a=math.tau*i/9;q(s,"aura_flame",(.85*math.cos(a),2.2+.85*math.sin(a),-.4),(1.08*math.cos(a),2.2+1.08*math.sin(a),-.4),.06,"red")
 base(s);save(s,"kali")
def yama():
 s=trimesh.Scene();b(s,"buffalo_body",(0,1.15,0),(.72,.5,.4),"black");b(s,"buffalo_neck",(0,1.72,.12),(.42,.4,.34),"black");b(s,"buffalo_head",(0,2.18,.18),(.38,.34,.32),"black")
 for x in [-1,1]:
  q(s,"buffalo_horn",(x*.22,2.35,.1),(x*.62,2.82,-.02),.16,"ivory");r(s,"buffalo_leg",(x*.42,.95,0),(x*.48,.12,0),.15,"black")
 b(s,"death_eye",(0,2.2,.48),(.1,.07,.035),"orange");r(s,"judgement_staff",(.95,.1,0),(.95,2.95,0),.08,"bronze");b(s,"staff_orb",(.95,2.95,0),(.2,.2,.2),"red");ring(s,"underworld_halo",(0,2.25,-.45),.8,.06,"gold");base(s);save(s,"yama")
F=[brahma,vishnu,shiva,lakshmi,saraswati,parvati,ganesha,kartikeya,hanuman,indra,kali,yama]
N=["brahma","vishnu","shiva","lakshmi","saraswati","parvati","ganesha","kartikeya","hanuman","indra","kali","yama"]
assert len(F)==12
for f in F:f()
files=list(O.glob("*.glb"))
assert len(files)==12 and {p.stem for p in files}==set(N),len(files)
print("Validated 12 bespoke Hindu deity GLB sculpts.")
