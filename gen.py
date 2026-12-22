import json,os,zlib,struct,random
def w(p,s):
    os.makedirs(os.path.dirname(p) or '.',exist_ok=True)
    open(p,'wb' if isinstance(s,bytes) else 'w').write(s)
def j(p,o): w(p,json.dumps(o,indent=1))
R='src/main/resources/';A=R+'assets/pcbuild/';D=R+'data/pcbuild/'
def png(name,fn):
    raw=b''.join(b'\0'+b''.join(bytes(fn(x,y)) for x in range(16)) for y in range(16))
    c=lambda t,d:struct.pack('>I',len(d))+t+d+struct.pack('>I',zlib.crc32(t+d))
    w(A+f'textures/block/{name}.png',b'\x89PNG\r\n\x1a\n'+c(b'IHDR',struct.pack('>IIBBBBB',16,16,8,6,0,0,0))+c(b'IDAT',zlib.compress(raw))+c(b'IEND',b''))
rnd=random.Random(1)
def noise(r,g,b,a=255):
    def f(x,y):
        n=rnd.randint(-6,6);return [max(0,min(255,v+n)) for v in (r,g,b)]+[a]
    return f
png('case',noise(32,34,40))
png('metal',lambda x,y:[175,180,188,255] if y%2 else [125,130,138,255])
png('pcb',lambda x,y:[196,166,70,255] if (x%5==2 and y%3) or (y%7==3 and x%2) else [22,70,50,255])
png('gold',noise(212,175,55))
png('black',noise(16,16,18))
png('glass',lambda x,y:[210,235,255,110] if x in(0,15) or y in(0,15) else [160,200,240,30])
def fan(lit):
    def f(x,y):
        d=((x-7.5)**2+(y-7.5)**2)**.5
        if 6<d<7.6: return [0,230,255,255] if lit else [70,74,82,255]
        if d<2: return [200,60,255,255] if lit else [50,52,58,255]
        if d<6 and ((x>7)^(y>7)): return [60,62,70,255]
        return [18,18,22,255]
    return f
png('fan',fan(False));png('fan_on',fan(True))
png('rgb',lambda x,y:[90,90,100,255])
png('rgb_on',lambda x,y:[[255,40,90],[255,170,0],[60,255,90],[0,200,255],[170,70,255]][(x+y)//2%5]+[255])

def box(a,b,t,front=None,face='north'):
    faces={s:{'texture':'#'+t,'uv':[0,0,16,16]} for s in ('north','south','east','west','up','down')}
    if front: faces[face]={'texture':'#'+front,'uv':[0,0,16,16]}
    return {'from':a,'to':b,'faces':faces}
def model(name,els,on=False,render=None):
    s='_on' if on else ''
    t={k:'pcbuild:block/'+k for k in ('case','metal','pcb','gold','black','glass')}
    t.update(fan='pcbuild:block/fan'+s,rgb='pcbuild:block/rgb'+s,particle='pcbuild:block/case')
    m={'parent':'block/block','textures':t,'elements':els}
    if render:m['render_type']=render
    j(A+f'models/block/{name}{s}.json',m)

case=[box([0,0,0],[16,1,16],'case'),box([0,15,0],[16,16,16],'case'),box([0,1,14],[16,15,16],'case'),
 box([0,1,0],[1,15,14],'case'),box([15,1,0],[16,15,14],'case'),
 box([2,15.9,3],[14,16.1,12],'black'),box([13,16,1],[14,16.4,2],'rgb')]
model('case',case)
parts={
 'motherboard':[box([4,5,13],[15,15,14],'pcb'),box([13.5,11,12],[15,15,13],'metal'),box([9,13.6,12],[13,14.6,13],'metal'),
   box([9,6,12.5],[14,8,13],'metal'),box([4.5,9,12.5],[5,14,13],'black')],
 'cpu':[box([9,9.5,12.6],[12.5,13,13],'metal'),box([9.5,10,12.4],[12,12.5,12.6],'gold')],
 'cooler':[box([8.5,9,10.5],[13,13.5,12.4],'metal')]+[box([8.5,9+i,9.5],[13,9.4+i,10.5],'metal') for i in range(5)]+[box([8.5,9,8.5],[13,13.5,9.5],'black','fan')],
 'ram':[e for x in (6,7.4) for e in (box([x,8.5,11],[x+.7,14,13],'black'),box([x,8.5,10.7],[x+.7,14,11],'rgb'))],
 'gpu':[box([4,7,7],[15,7.4,13],'metal'),box([4,5.4,7],[15,7,13],'black'),box([4,6,6.8],[15,6.5,7],'rgb'),
   box([5,5.2,7.5],[9,5.4,11.5],'black','fan','down'),box([10,5.2,7.5],[14,5.4,11.5],'black','fan','down'),box([14.8,5,7],[15.2,8,13],'metal')],
 'ssd':[box([5,5.2,13],[5+3.5,6,13.0],'black'),box([4.2,5.2,12.6],[8,6,13],'black'),box([5,5.4,12.5],[7,5.8,12.6],'gold')],
 'psu':[box([8,1,3],[15,4.6,14],'black'),box([9,4.6,5],[14,4.8,11],'black','fan','up'),box([8.5,2,2.8],[14.5,3.5,3],'metal'),
   box([10,4.6,12.5],[11,5,13.5],'gold')],
 'panel':[box([1,1,0],[15,15,0.4],'glass')],
}
for n,e in parts.items():
    for on in (False,True): model(n,e,on,'minecraft:translucent' if n=='panel' else None)
fans=[box([1,y,3],[2,y+6,9],'black','fan','east') for y in (2,8.5)]
for on in (False,True): model('fans',fans,on)

mp=[]
for f,y in dict(north=0,east=90,south=180,west=270).items():
    def add(m,cond): mp.append({'when':cond,'apply':{'model':'pcbuild:block/'+m,'y':y}})
    add('case',{'facing':f})
    for on in ('false','true'):
        s='_on' if on=='true' else ''
        add('fans'+s,{'facing':f,'on':on})
        for n in parts: add(n+s,{'facing':f,'on':on,n:'true'})
j(A+'blockstates/pc_case.json',{'multipart':mp})
j(A+'models/item/pc_case.json',{'parent':'pcbuild:block/case'})

items=dict(motherboard=('Motherboard','pcb',['GGG','IRI','GGG']),cpu=('Processor (CPU)','gold',[' I ','IQI',' I ']),
 cooler=('CPU Cooler','metal',['III','III',' R ']),ram=('RGB RAM','rgb_on',['RGR','III']),gpu=('Graphics Card','fan_on',['III','RQR','GGG']),
 ssd=('NVMe SSD','black',['IRI',' G ']),psu=('Power Supply','case',['III','IRI','III']),panel=('Glass Side Panel','glass',['PPP','PPP']))
keys={'G':'minecraft:gold_nugget','I':'minecraft:iron_ingot','R':'minecraft:redstone','Q':'minecraft:quartz','P':'minecraft:glass_pane'}
def recipe(n,pat):
    j(D+f'recipe/{n}.json',{'type':'minecraft:crafting_shaped','pattern':pat,
      'key':{c:{'item':keys[c]} for c in set(''.join(pat)) if c!=' '},'result':{'id':'pcbuild:'+n,'count':1}})
lang={'itemGroup.pcbuild':'PC Builder','block.pcbuild.pc_case':'PC Case'}
for n,(label,tex,pat) in items.items():
    lang['item.pcbuild.'+n]=label
    j(A+f'models/item/{n}.json',{'parent':'item/generated','textures':{'layer0':'pcbuild:block/'+tex}})
    recipe(n,pat)
recipe('pc_case',['III','I P','III'])
j(A+'lang/en_us.json',lang)
j(D+'loot_table/blocks/pc_case.json',{'type':'minecraft:block','pools':[{'rolls':1,'entries':[{'type':'minecraft:item','name':'pcbuild:pc_case'}]}]})
