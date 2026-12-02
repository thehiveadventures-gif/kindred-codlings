"""Bake retained CC0 anatomy into the versioned offline Kindred mesh source.

Python standard library only. No network, Blender, credentials or generated API assets.
Runtime barcode morphing and wardrobe construction live in CharacterGeometry.java.
"""
from pathlib import Path
from collections import defaultdict
import gzip, hashlib, json, math, struct, random, zlib

ROOT = Path(__file__).resolve().parents[1]
SOURCE = ROOT / 'art/source'
OUT = ROOT / 'app/src/main/assets/characters'
OUT.mkdir(parents=True, exist_ok=True)
def source_text(name):
    return gzip.decompress((SOURCE/(name+'.gz')).read_bytes()).decode('utf-8')

vertices, uvs, groups, faces = [], [], {}, []
group = 'body'
for line in source_text('makehuman-base.obj').splitlines():
    s = line.split()
    if not s:
        continue
    if s[0] == 'v': vertices.append(tuple(map(float, s[1:4])))
    elif s[0] == 'vt': uvs.append(tuple(map(float, s[1:3])))
    elif s[0] == 'g': group = s[1]; groups.setdefault(group, [])
    elif s[0] == 'f':
        f = [tuple(int(i)-1 for i in x.split('/')[:2]) for x in s[1:]]
        groups[group].append(f)

ids = sorted({i for f in groups['body'] for i, _ in f})
index = {v: i for i, v in enumerate(ids)}
triangles = []
for face in groups['body']:
    for i in range(1, len(face)-1):
        triangles.append([face[0], face[i], face[i+1]])

def delta(name):
    result = [[0., 0., 0.] for _ in vertices]
    for line in source_text(name).splitlines():
        s = line.split()
        if len(s) == 4 and not line.startswith('#'):
            result[int(s[0])] = list(map(float, s[1:]))
    return result

joint_names = ['root','pelvis','chest','neck','head','l-shoulder','l-elbow','l-hand',
               'r-shoulder','r-elbow','r-hand','l-upper-leg','l-knee','l-ankle',
               'r-upper-leg','r-knee','r-ankle','tail','wing-l','wing-r','l-eye','r-eye','jaw']
weights = json.loads(source_text('default_weights.mhw'))
skeleton = json.loads(source_text('default.mhskel'))['bones']
assert weights['license'] == 'CC0'

def bone(name):
    side = 'l' if name.endswith('.L') else 'r'
    for prefix, target in [('upperarm','shoulder'),('lowerarm','elbow'),('upperleg','upper-leg'),('lowerleg','knee')]:
        if name.startswith(prefix): return joint_names.index(side+'-'+target)
    if name.startswith(('hand','wrist','finger','metacarpal')): return joint_names.index(side+'-hand')
    if name.startswith(('foot','toe')): return joint_names.index(side+'-ankle')
    if name == 'head' or name.startswith(('eye.','special','levator','oculi','oris','risorius','jaw','tongue')): return 4
    if name.startswith('neck'): return 3
    if name.startswith(('clavicle','scapula','breast','spine01','spine02','spine03')): return 2
    if name.startswith(('pelvis','spine04','spine05','root')): return 1
    parent = skeleton[name]['parent']
    return bone(parent) if parent else 1

mapped = defaultdict(lambda: defaultdict(float))
for name, rows in weights['weights'].items():
    b = bone(name)
    for source_id, weight in rows:
        if source_id in index: mapped[source_id][b] += weight
assert len(mapped) == len(ids)
data = bytearray(b'KND4')
def integer(v): data.extend(struct.pack('>i', v))
def floats(v): data.extend(struct.pack('>'+str(len(v))+'f', *v))
integer(len(ids)); integer(len(triangles)); integer(len(joint_names))
for gender in ['female', 'male']:
    d = delta(gender+'.target')
    shaped = [[(a+b)*.1 for a,b in zip(v,dd)] for v,dd in zip(vertices,d)]
    bottom = min(shaped[i][1] for i in ids)
    for v in shaped: v[1] -= bottom
    for i in ids: floats(shaped[i])
    def joint(n):
        jj = {i for f in groups['joint-'+n] for i,_ in f}
        return [sum(shaped[i][axis] for i in jj)/len(jj) for axis in range(3)]
    for name in joint_names:
        j = ([0,0,0] if name == 'root' else
             [0, joint('neck')[1]-.20, joint('neck')[2]] if name == 'chest' else
             [0,joint('pelvis')[1],-.06] if name == 'tail' else
             [(.08 if name=='wing-l' else -.08),joint('neck')[1]-.1,-.06] if name.startswith('wing-') else joint(name))
        floats(j)
for i in ids:
    w = sorted(mapped[i].items(), key=lambda p:-p[1])[:4]
    total = sum(v for _,v in w)
    floats([p[0] for p in w]+[0]*(4-len(w)))
    floats([p[1]/total for p in w]+[0]*(4-len(w)))
for prefix in ['eyeBlink', 'mouthSmile']:
    left, right = delta(prefix+'Left.target'), delta(prefix+'Right.target')
    for i in ids: floats([(a+b)*.1 for a,b in zip(left[i],right[i])])
for face in triangles:
    for i,uv in face: integer(index[i]); floats(uvs[uv])
target = OUT / 'anatomy-v1.bin.gz'
target.write_bytes(gzip.compress(data, compresslevel=9, mtime=0))
# Original, tileable procedural microstructure. No third-party texture or image service.
rng = random.Random(129834)
rows = []
for y in range(256):
    row = bytearray([0])
    for x in range(256):
        pore = rng.random()*.22 + math.sin(x*.27)*math.sin(y*.25)*.035
        row.extend([max(0,min(255,int((.40+pore)*255))),
                    int(128+25*math.sin(x*.33)*math.cos(y*.23)),
                    int(128+25*math.cos(x*.31)*math.sin(y*.21))])
    rows.append(row)
def chunk(kind, contents):
    return struct.pack('>I',len(contents))+kind+contents+struct.pack('>I',zlib.crc32(kind+contents)&0xffffffff)
texture = OUT/'surface-detail.png'
texture.write_bytes(b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('>IIBBBBB',256,256,8,2,0,0,0))+
                    chunk(b'IDAT',zlib.compress(b''.join(rows),9))+chunk(b'IEND',b''))
(OUT/'LICENSE-CC0.txt').write_bytes((SOURCE/'LICENSE-CC0.txt').read_bytes())
manifest = {
    'format':'KND4/big-endian/v1', 'license':'CC0-1.0',
    'source':'MakeHuman hm08 core assets; independent Kindred geometry/wardrobe/animation code',
    'makehuman_revision':'a8bc2d54ff0ac92e78ff71431b1023eda42bf482',
    'faith_reference_revision':'bcee4cb9207993a7effe6f85c70f0b2298fdcf0f',
    'vertices':len(ids), 'triangles':len(triangles), 'joints':len(joint_names),
    'skinning':'Authored MakeHuman CC0 weights collapsed to four normalized influences',
    'expressions':['blink','smile'], 'gender_surfaces':['female','male'],
    'asset_sha256':hashlib.sha256(target.read_bytes()).hexdigest(),
    'texture_sha256':hashlib.sha256(texture.read_bytes()).hexdigest(),
    'sources':{p.name:hashlib.sha256(p.read_bytes()).hexdigest() for p in sorted(SOURCE.iterdir()) if p.is_file()},
}
(OUT/'provenance.json').write_text(json.dumps(manifest,indent=2)+'\n')
print(json.dumps({k:manifest[k] for k in ['vertices','triangles','joints','asset_sha256']}))
