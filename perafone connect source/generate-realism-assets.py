"""Generate original UV-ready texture art and cuboid geometry for Minecraft 1.21.1."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import math,random,json
ROOT=Path(__file__).parent/'src/main/resources/assets'
A=ROOT/'perafone_calls'
T=A/'textures/item/realism'; T.mkdir(parents=True,exist_ok=True)
N=256
rng=random.Random(27)
def font(n,bold=False):
    try:return ImageFont.truetype('/usr/share/fonts/truetype/dejavu/DejaVuSans'+('-Bold' if bold else '')+'.ttf',n)
    except OSError:return ImageFont.load_default(size=n)
def surface(name,base,grain=4,brush=0,shine=0):
    img=Image.new('RGB',(N,N))
    px=img.load()
    for y in range(N):
        row=rng.uniform(-brush,brush)
        for x in range(N):
            s=grain*rng.uniform(-1,1)+row+shine*(math.exp(-((x-y*.28-54)/48)**2)-.35)
            px[x,y]=tuple(max(0,min(255,round(v+s))) for v in base)
    return img
def save(name,img): img.save(T/(name+'.png'))
def solid(name,base,**kw): im=surface(name,base,**kw);save(name,im);return im
def drill(d,x,y,r=5):
    d.ellipse((x-r,y-r,x+r,y+r),fill='#353c42',outline='#b9c2c5',width=1)
    d.line((x-r+2,y,x+r-2,y),fill='#141a20',width=2)
def chip(d,x,y,w,h,label):
    d.rounded_rectangle((x,y,x+w,y+h),radius=3,fill='#20272e',outline='#78818b',width=2)
    for k in range(x+3,x+w-1,6):
        d.rectangle((k,y-5,k+2,y-1),fill='#c6b995'); d.rectangle((k,y+h+1,k+2,y+h+5),fill='#c6b995')
    for k in range(y+3,y+h-1,6):
        d.rectangle((x-5,k,x-1,k+2),fill='#c6b995');d.rectangle((x+w+1,k,x+w+5,k+2),fill='#c6b995')
    d.text((x+w/2,y+h/2),label,font=font(max(8,min(16,h//3)),True),anchor='mm',fill='#b9c1c8')
def board(name,label='NOVA'):
    im=surface(name,(22,69,58),5,0,3);d=ImageDraw.Draw(im)
    for k in range(48):
        x,y=rng.randrange(11,240),rng.randrange(11,240);xx=max(5,min(251,x+rng.randint(-70,70)));yy=max(5,min(251,y+rng.randint(-55,55)))
        d.line([(x,y),(xx,y),(xx,yy)],fill=rng.choice(['#66927a','#8b9c70','#b6a16a','#346d5d']),width=rng.choice([1,2]))
        d.ellipse((xx-2,yy-2,xx+2,yy+2),fill='#d8b76b')
    for x,y,w,h,l in [(82,70,78,66,label),(14,21,42,28,'IC'),(181,20,51,48,'MEM'),(25,158,43,49,'RF'),(154,171,72,41,'PM')]:chip(d,x,y,w,h,l)
    for k in range(28):
        x,y=rng.randrange(8,238),rng.randrange(8,238)
        d.rectangle((x,y,x+4,y+7),fill='#222b2c',outline='#b2a997')
    for x,y in [(9,9),(246,9),(9,246),(246,246)]:drill(d,x,y,5)
    save(name,im);return im
solid('titanium',(151,160,165),grain=3,brush=9,shine=30)
solid('steel',(104,113,121),grain=3,brush=8,shine=32)
solid('aluminum',(193,196,195),grain=2,brush=7,shine=22)
solid('graphite',(32,37,43),grain=3,shine=7)
solid('black_polymer',(22,25,28),grain=3,shine=4)
solid('rubber',(39,44,46),grain=7,shine=3)
solid('silicone',(235,235,235),grain=5,shine=11)
solid('gold',(192,153,74),grain=4,brush=10,shine=43)
solid('copper',(155,91,52),grain=3,brush=10,shine=33)
solid('ceramic',(219,222,222),grain=2,shine=7)
solid('glass',(23,31,43),grain=2,shine=26)
solid('led_green',(63,205,126),grain=1,shine=33)
solid('led_blue',(91,158,255),grain=1,shine=30)
solid('led_off',(62,65,68),grain=1)
solid('lamp_on',(251,238,198),grain=1,shine=8)
solid('lamp_off',(156,160,156),grain=2)
solid('orange',(199,115,36),grain=4,shine=10)
solid('red_rubber',(102,30,28),grain=4)
# UV-specific screen and phone back: original modern device, neutral back supports dye tint.
im=surface('phone_back',(218,220,222),grain=2,shine=19);d=ImageDraw.Draw(im)
d.rounded_rectangle((5,4,250,251),radius=14,outline='#a0a5aa',width=2)
d.text((128,172),'PERA',font=font(28,True),anchor='mm',fill='#858d97')
d.text((128,231),'MOBILE DEVICE',font=font(10),anchor='mm',fill='#959da4')
save('phone_back',im)
im=surface('phone_screen',(12,17,25),grain=1,shine=15);d=ImageDraw.Draw(im)
d.rounded_rectangle((5,5,250,250),radius=11,outline='#353f4a',width=2)
d.ellipse((120,8,136,24),fill='#03070a',outline='#3b4f65',width=2)
d.line((102,241,154,241),fill='#525d68',width=2)
save('phone_screen',im)
im=surface('lens',(13,23,34),grain=1,shine=6);d=ImageDraw.Draw(im)
for r,c in [(121,'#777f88'),(110,'#242b32'),(94,'#101923'),(78,'#435c73'),(67,'#131e35'),(50,'#101022'),(28,'#20344b')]:
 d.ellipse((128-r,128-r,128+r,128+r),fill=c)
d.ellipse((76,65,113,100),fill='#a8c9e4');d.ellipse((147,153,165,171),fill='#435674')
save('lens',im)
im=surface('speaker_mesh',(32,35,40),grain=1);d=ImageDraw.Draw(im)
for x in range(6,256,12):
 for y in range(6,256,12): d.ellipse((x-3,y-3,x+3,y+3),fill='#07090b',outline='#51565b')
save('speaker_mesh',im)
board('pcb');board('memory_board','RAM');board('storage_board','NAND')
im=surface('battery_label',(51,56,59),grain=3,shine=8);d=ImageDraw.Draw(im)
d.rounded_rectangle((5,5,250,250),radius=12,outline='#aeb0ad',width=3)
d.rectangle((10,10,245,42),fill='#919a9f');d.text((128,25),'PERA ENERGY',font=font(20,True),anchor='mm',fill='#191c20')
d.text((20,61),'Li-ion',font=font(32,True),fill='#e4e8eb')
d.text((20,110),'3.87 V  |  18.5 Wh',font=font(16),fill='#c5cbce')
d.text((20,139),'Rechargeable cell',font=font(14),fill='#a5adb3')
for x in range(24,230,4):
 if rng.random()>.3:d.rectangle((x,192,x+rng.randint(1,3),225),fill='#d7dcde')
save('battery_label',im)
im=surface('repair_mat',(37,97,106),grain=3,shine=3);d=ImageDraw.Draw(im)
for p in range(16,256,16):
 d.line((p,0,p,256),fill='#39737b');d.line((0,p,256,p),fill='#39737b')
d.rectangle((9,9,246,246),outline='#89b4b7',width=2)
d.rectangle((179,18,239,93),outline='#84b0b2',width=2)
for y in [36,55,74]:d.line((179,y,239,y),fill='#84b0b2')
d.text((15,12),'SERVICE / ESD',font=font(13,True),fill='#b6d8d4')
save('repair_mat',im)
im=surface('charge_pad',(28,32,36),grain=4,shine=8);d=ImageDraw.Draw(im)
for r in [74,78,91]:d.ellipse((128-r,128-r,128+r,128+r),outline='#748088',width=2)
d.polygon([(140,73),(101,132),(126,132),(117,182),(157,115),(133,115)],fill='#a8b4bb')
save('charge_pad',im)
im=surface('vent',(40,44,50),grain=4);d=ImageDraw.Draw(im)
for y in range(10,247,15):d.rounded_rectangle((11,y,244,y+6),radius=3,fill='#0b1015',outline='#626971')
save('vent',im)
im=surface('pc_front',(38,42,48),grain=3,shine=8);d=ImageDraw.Draw(im)
for y in [17,93,169]:
 d.ellipse((90,y,166,y+76),fill='#11161c',outline='#60676c',width=3)
 for a in range(0,360,60):
  r=30;xx=128+math.cos(math.radians(a))*r;yy=y+38+math.sin(math.radians(a))*r
  d.line((128,y+38,xx,yy),fill='#596470',width=7)
 d.ellipse((120,y+30,136,y+46),fill='#202c34')
 d.arc((86,y-4,170,y+80),0,360,fill='#68b6ff',width=3)
save('pc_front',im)
im=surface('monitor',(10,19,29),grain=1,shine=15);d=ImageDraw.Draw(im)
for y in range(50,256,2):d.line((0,y,255,y),fill=(10+y//16,25+y//12,39+y//9))
d.line([(0,196),(85,108),(141,170),(224,63),(256,90)],fill='#477685',width=4)
save('monitor',im)
im=surface('cloth',(75,136,154),grain=11)
d=ImageDraw.Draw(im)
for k in range(0,256,4):d.line((k,0,k,255),fill='#528d9c');d.line((0,k,255,k),fill='#6babbc')
save('cloth',im)
im=surface('port',(139,145,149),grain=3,brush=8);d=ImageDraw.Draw(im)
d.rounded_rectangle((20,68,236,188),radius=38,fill='#11171b',outline='#dce0e2',width=8)
d.rounded_rectangle((44,109,212,145),radius=6,fill='#454b4e')
for x in range(60,207,16):d.rectangle((x,116,x+6,140),fill='#bba671')
save('usb',im)
# model helpers
def tex(n):return 'perafone_calls:item/realism/'+n
def cube(a,b,m,tint=False,faces=None):
    f={k:{"texture":"#"+m,"uv":[0,0,16,16],**({"tintindex":0} if tint else {})} for k in ['north','south','east','west','up','down']}
    if faces:
        for k,v in faces.items():
            if v is None:f.pop(k,None)
            elif isinstance(v,str):f[k]={"texture":"#"+v,"uv":[0,0,16,16]}
            else:f[k]=v
    return {'from':a,'to':b,'faces':f}
def model(elements,mats,display=None,block=False):
    d={'textures':{**{k:tex(v) for k,v in mats.items()},'particle':tex(next(iter(mats.values())))},'elements':elements}
    if block:d['parent']='minecraft:block/block'
    else:d['gui_light']='front';d['display']=display or ITEM
    return d
ITEM={'gui':{'rotation':[18,150,0],'scale':[1.15]*3},'ground':{'translation':[0,2,0],'scale':[.55]*3},'fixed':{'rotation':[0,180,0],'scale':[1]*3},'firstperson_righthand':{'rotation':[0,155,0],'translation':[0,1,0],'scale':[.75]*3},'firstperson_lefthand':{'rotation':[0,205,0],'translation':[0,1,0],'scale':[.75]*3},'thirdperson_righthand':{'rotation':[0,90,0],'translation':[0,1,0],'scale':[.65]*3},'thirdperson_lefthand':{'rotation':[0,90,0],'translation':[0,1,0],'scale':[.65]*3}}
def write(rel,d):
 p=ROOT/rel;p.parent.mkdir(parents=True,exist_ok=True);p.write_text(json.dumps(d,indent=2)+'\n')
def item(n,e,m):write('perafone_calls/models/item/'+n+'.json',model(e,m))
def block(n,e,m):write('perafone_calls/models/block/'+n+'.json',model(e,m,block=True))
# slim smartphone, original geometry with bevel-like stepped corners. Front stays aligned to original device orientation.
PHONE={'frame':'titanium','back':'phone_back','front':'phone_screen','black':'graphite','lens':'lens','flash':'ceramic','metal':'steel','usb':'usb','mesh':'speaker_mesh'}
e=[cube([5.18,1.75,7.75],[10.82,14.25,8.29],'frame'),cube([5,1.99,7.75],[11,14.01,8.25],'frame'),
   cube([5.12,1.91,8.29],[10.88,14.09,8.34],'back',True),cube([5.12,1.88,7.74],[10.88,14.12,7.75],'black'),
   cube([5.125,1.875,7.73],[10.875,14.125,7.74],'front'),
   cube([5.45,10.75,8.34],[8.05,13.81,8.55],'black'),
   cube([5.65,12.36,8.55],[6.82,13.53,8.70],'lens'),cube([6.85,11.05,8.55],[8,12.2,8.70],'lens'),
   cube([5.65,11.15,8.55],[6.58,12.08,8.68],'lens'),cube([7.1,12.65,8.56],[7.61,13.16,8.61],'flash'),
   cube([4.875,9.5,7.875],[5,10.75,8.125],'metal'),cube([4.875,11.25,7.875],[5,13,8.125],'metal'),
   cube([7.3,1.71,7.92],[8.7,1.75,8.13],'usb'),cube([9.05,1.71,7.88],[10.1,1.75,8.13],'mesh')]
phone_disp={**ITEM,'gui':{'rotation':[8,160,0],'scale':[1.15]*3},'ground':{'translation':[0,2,0],'scale':[.5]*3},
 'firstperson_righthand':{'rotation':[0,160,5],'translation':[.5,3.5,-2],'scale':[.5]*3},'firstperson_lefthand':{'rotation':[0,200,-5],'translation':[.5,3.5,-2],'scale':[.5]*3},
 'thirdperson_righthand':{'rotation':[159.28,35.4,-150.16],'translation':[.97,.19,-.09],'scale':[.55]*3},'thirdperson_lefthand':{'rotation':[159.28,35.4,-150.16],'translation':[.97,.19,-.09],'scale':[.55]*3}}
import copy
off=model(e,PHONE,phone_disp)
on=copy.deepcopy(off)
on['textures']['screen_on']='cinebloco:item/perafone_tela'
on['elements'][4]['faces']['north']={'texture':'#screen_on','uv':[0,0,15.333333,14]}
on['elements'][4]['shade']=False
off['overrides']=[{'predicate':{'cinebloco:tela':1},'model':'cinebloco:item/perafone_ligado'}]
# Standalone vanilla model replaces old custom-transform layout; powered screen source is still base mod.
for n,d in [('perafone',off),('perafone_ligado',on),('perafone_corpo',{k:v for k,v in off.items() if k!='overrides'}),('perafone_corpo_ligado',on)]:
 if n.startswith('perafone_corpo'):
  d=copy.deepcopy(d);d['elements']=[el for i,el in enumerate(d['elements']) if i not in (10,11)];d.pop('display',None)
 write('cinebloco/models/item/'+n+'.json',d)
for idx,b in [(10,'perafone_botao_liga'),(11,'perafone_botao_vol')]:
 write('cinebloco/models/item/'+b+'.json',{'textures':{'metal':tex('steel'),'particle':tex('steel')},'elements':[e[idx]]})
# cases, with hollow front, camera opening and raised corners
case=[]
for a,b in [([4.65,1.25,7.20],[5.20,14.75,8.83]),([10.8,1.25,7.20],[11.35,14.75,8.83]),([5.20,1.25,7.2],[10.8,1.85,8.83]),([5.20,14.15,7.2],[10.8,14.75,8.83]),([5.20,1.85,8.46],[10.8,10.5,8.83]),([8.2,10.5,8.46],[10.8,14.15,8.83]),([5.2,13.95,8.46],[8.2,14.15,8.83])]:
 case.append(cube(a,b,'shell',True))
for x in [4.56,11.18]:
 for y in [1.42,13.58]:case.append(cube([x,y,7.12],[x+.28,y+1.0,8.89],'shell',True))
case.append(cube([4.58,9.1,7.68],[4.69,10.95,8.2],'shell',True))
item('phone_case',case,{'shell':'silicone'})
# real-life 3-D replaceable components
item('part_battery',[cube([5,2,7.35],[11,14,8.65],'foil'),cube([5.18,2.2,7.29],[10.82,13.8,7.35],'label'),cube([5.18,2.2,8.65],[10.82,13.8,8.71],'label'),cube([7,14,7.7],[9,14.75,8.3],'gold')],{'foil':'aluminum','label':'battery_label','gold':'gold'})
item('part_mainboard',[cube([4,2,7.7],[12,14,8.3],'pcb'),cube([6,7,8.3],[9.5,10.5,8.72],'chip'),cube([4.6,10.9,8.3],[7.3,13.4,8.53],'metal'),cube([10,3.4,8.3],[11.5,8.6,8.55],'metal'),cube([5,3,8.3],[7.6,5.8,8.5],'chip')],{'pcb':'pcb','chip':'graphite','metal':'steel'})
item('part_display',[cube([4.9,1.7,7.65],[11.1,14.3,8.25],'black'),cube([5.13,1.96,7.57],[10.87,14.04,7.65],'screen'),cube([5.13,1.96,8.25],[10.87,14.04,8.31],'metal'),cube([7,1,7.9],[9,1.7,8.25],'gold')],{'black':'graphite','screen':'phone_screen','metal':'aluminum','gold':'gold'})
item('part_back_cover',[cube([4.9,1.7,7.75],[11.1,14.3,8.15],'back'),cube([5.25,10.7,8.15],[8.1,13.85,8.4],'black')],{'back':'phone_back','black':'graphite'})
item('part_camera',[cube([4.2,4.2,6],[11.8,11.8,9.8],'black'),cube([4.8,4.8,9.8],[11.2,11.2,10.4],'metal'),cube([5.2,5.2,10.4],[10.8,10.8,10.85],'lens'),cube([7,2.2,7],[9.1,4.2,7.5],'gold')],{'black':'graphite','metal':'steel','lens':'lens','gold':'gold'})
item('part_charging_port',[cube([3.7,5.7,5.6],[12.3,10.3,10.4],'pcb'),cube([5,6.7,4.9],[11,9.3,7],'metal',faces={'north':'usb'}),cube([6.4,5.1,8],[9.6,5.7,9],'gold')],{'pcb':'pcb','metal':'steel','usb':'usb','gold':'gold'})
item('part_speaker',[cube([3.7,5,6.5],[12.3,11,9.5],'black'),cube([4.4,5.6,9.5],[11.6,10.4,9.8],'mesh'),cube([6.5,4.3,7],[9.5,5,8],'gold')],{'black':'graphite','mesh':'speaker_mesh','gold':'gold'})
for name,boardname in [('part_memory','memory_board'),('part_storage','storage_board')]:
 item(name,[cube([2.2,5,7.7],[13.8,11,8.3],'board'),cube([3,5.7,8.3],[13,10.4,8.9],'chip'),cube([3,4.6,7.8],[13,5,8.2],'gold')],{'board':boardname,'chip':boardname,'gold':'gold'})
# Tools
item('precision_driver',[cube([6.8,1.3,6.8],[9.2,7.4,9.2],'grip'),cube([7.1,.7,7.1],[8.9,1.3,8.9],'metal'),cube([7.55,7.4,7.55],[8.45,13.9,8.45],'metal'),cube([7.75,13.9,7.75],[8.25,15,8.25],'metal')],{'grip':'red_rubber','metal':'steel'})
item('spudger',[cube([7.1,2.1,7.55],[8.9,12.5,8.45],'grip'),cube([6.5,12.5,7.75],[9.5,14.3,8.25],'black'),cube([6.9,1.1,7.75],[9.1,2.1,8.25],'black')],{'grip':'rubber','black':'graphite'})
item('tweezers',[cube([6,2,7.5],[10,3.2,8.5],'metal'),cube([6,3.2,7.5],[6.75,12.5,8.5],'metal'),cube([9.25,3.2,7.5],[10,12.5,8.5],'metal'),cube([6.6,12.5,7.7],[7.25,14.8,8.3],'metal'),cube([8.75,12.5,7.7],[9.4,14.8,8.3],'metal')],{'metal':'steel'})
item('cleaning_brush',[cube([7,2,7],[9,10.2,9],'grip'),cube([6.2,10.2,6.8],[9.8,11.5,9.2],'metal')]+[cube([6.3+i*.48,11.5,7],[6.63+i*.48,14,9],'bristle') for i in range(7)],{'grip':'graphite','metal':'steel','bristle':'ceramic'})
item('cleaning_cloth',[cube([3,4,7],[13,12,8],'cloth'),cube([3.2,4.2,8],[12.7,11.7,8.5],'cloth')],{'cloth':'cloth'})
item('heat_pad',[cube([2.8,2.8,7],[13.2,13.2,8.8],'base'),cube([3.2,3.2,8.8],[12.8,12.8,9],'pad'),cube([6.9,1.4,7.5],[9.1,2.8,8.3],'wire')],{'base':'graphite','pad':'charge_pad','wire':'rubber'})
item('opening_kit',[cube([2.7,3,6.5],[13.3,13,9.5],'case'),cube([3.1,3.4,9.5],[12.9,12.6,10],'mat'),cube([4,4.2,10],[5.3,11.6,10.3],'metal'),cube([6,4.2,10],[7.3,11.6,10.3],'grip'),cube([8.4,4.2,10],[11.8,7.6,10.5],'metal')],{'case':'graphite','mat':'repair_mat','metal':'steel','grip':'red_rubber'})
# Real-world equipment blocks: proportions retained within original collision bounds.
block('placed_perafone',[cube([5,0,2],[11,0.75,14],'frame'),cube([5.13,.75,2.13],[10.87,.85,13.87],'black'),cube([5.26,.85,2.26],[10.74,.91,13.74],'screen')],{'frame':'titanium','black':'graphite','screen':'phone_screen'})
block('repair_bench',[cube([0,0,0],[16,1,16],'steel'),cube([1,1,1],[15,12.7,15],'body'),cube([0,12.7,0],[16,15.1,16],'steel'),cube([.6,15.1,.6],[15.4,15.6,15.4],'mat'),cube([2,2,0.8],[14,6,1],'vent'),cube([2,7,0.8],[14,11.8,1],'body'),cube([5.5,10.2,.5],[10.5,10.65,.85],'steel')],{'steel':'steel','body':'graphite','mat':'repair_mat','vent':'vent'})
block('perafone_charger',[cube([1.5,0,1.5],[14.5,1,14.5],'rubber'),cube([.7,1,.7],[15.3,3.8,15.3],'metal'),cube([1.2,3.8,1.2],[14.8,4.15,14.8],'pad'),cube([6.9,1.75,.56],[9.1,2.1,.7],'led'),cube([6.6,1.7,15.3],[9.4,2.7,15.45],'usb')],{'rubber':'rubber','metal':'titanium','pad':'charge_pad','led':'led_green','usb':'usb'})
block('computer_monitor',[cube([1,5,2.5],[15,15,3.5],'body'),cube([1.35,5.45,2.32],[14.65,14.6,2.5],'screen'),cube([1.35,5.45,3.5],[14.65,14.6,4],'vent'),cube([7.3,1.6,3.4],[8.7,5,5.2],'metal'),cube([4,1,2],[12,1.6,10],'body'),cube([13,5.1,2.35],[13.5,5.3,2.5],'led')],{'body':'graphite','screen':'monitor','vent':'vent','metal':'steel','led':'led_blue'})
block('gaming_pc',[cube([2,0,2],[14,16,14],'case'),cube([2.4,.4,1.6],[13.6,15.6,2],'front'),cube([1.82,.5,2.5],[2,15.5,13.5],'glass'),cube([3,15.85,3],[13,16,13],'vent'),cube([11,15.85,2.4],[12,16,3.3],'led')],{'case':'graphite','front':'pc_front','glass':'glass','vent':'vent','led':'led_blue'})
# Refresh surviving equipment geometry materials, retaining model shapes and block orientations.
replacements={'minecraft:block/iron_block':'steel','minecraft:block/black_concrete':'black_polymer','minecraft:block/gray_concrete':'graphite','minecraft:block/green_concrete':'led_green','minecraft:block/emerald_block':'led_green','minecraft:block/copper_block':'graphite','minecraft:block/gray_stained_glass':'glass','minecraft:block/deepslate_tiles':'vent','minecraft:block/orange_concrete':'orange','minecraft:block/magenta_concrete':'led_blue','minecraft:block/glowstone':'lamp_on','minecraft:block/redstone_lamp':'lamp_off','minecraft:block/redstone_block':'red_rubber','minecraft:block/yellow_concrete':'gold','minecraft:block/lapis_block':'monitor'}
for p in (A/'models/block').glob('*.json'):
 d=json.loads(p.read_text()); changed=False
 for k,v in d.get('textures',{}).items():
  if v in replacements:d['textures'][k]=tex(replacements[v]);changed=True
 if changed:
  for e in d.get('elements',[]):
   for f in e.get('faces',{}).values():f.setdefault('uv',[0,0,16,16])
  p.write_text(json.dumps(d,indent=2)+'\n')
print('Generated',len(list(T.glob('*.png'))),'original 256px materials')
