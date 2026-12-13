import os, urllib.request, xml.etree.ElementTree as ET

REPOS = ["https://dl.google.com/dl/android/maven2/", "https://repo1.maven.org/maven2/"]
DL = "/tmp/mlk/dl"
UA = {'User-Agent': 'Mozilla/5.0'}

def fetch(path):
    for r in REPOS:
        try:
            with urllib.request.urlopen(urllib.request.Request(r + path, headers=UA), timeout=60) as f:
                return f.read()
        except Exception:
            continue
    return None

def local(tag):
    return tag.split('}')[-1]

def find(parent, name):
    for c in parent:
        if local(c.tag) == name:
            return c
    return None

def findall(parent, name):
    return [c for c in parent if local(c.tag) == name]

def text(parent, name):
    c = find(parent, name)
    return (c.text or '').strip() if c is not None and c.text else None

def base(g, a, v):
    return "%s/%s/%s/%s-%s" % (g.replace('.', '/'), a, v, a, v)

seen, queue, found = set(), [("com.google.mlkit", "face-detection", "16.1.7")], []
while queue:
    g, a, v = queue.pop(0)
    if (g, a, v) in seen:
        continue
    seen.add((g, a, v))
    pom = fetch(base(g, a, v) + ".pom")
    if pom is None:
        print("NO POM", g, a, v)
        continue
    root = ET.fromstring(pom)
    packing = (text(root, 'packaging') or 'jar').strip()
    found.append((g, a, v, packing))
    deps = find(root, 'dependencies')
    if deps is None:
        continue
    for d in findall(deps, 'dependency'):
        scope = (text(d, 'scope') or 'compile').strip()
        if scope not in ('compile', 'runtime'):
            continue
        if (text(d, 'optional') or 'false').strip() == 'true':
            continue
        dv = text(d, 'version')
        dg, da = text(d, 'groupId'), text(d, 'artifactId')
        if not dv or '${' in dv:
            print("SKIP unresolved", dg, da, dv)
            continue
        queue.append((dg, da, dv))

os.makedirs(DL, exist_ok=True)
manifest = []
for g, a, v, packing in found:
    for ext in (('aar', 'jar') if packing == 'aar' else ('jar', 'aar')):
        data = fetch(base(g, a, v) + "." + ext)
        if data:
            name = "%s-%s.%s" % (a, v, ext)
            open(os.path.join(DL, name), 'wb').write(data)
            manifest.append((g, a, v, name))
            print("got", name, len(data))
            break
    else:
        print("MISSING", g, a, v)

with open('/tmp/mlk/manifest.txt', 'w') as f:
    for g, a, v, name in manifest:
        f.write("%s:%s:%s:%s\n" % (g, a, v, name))
print("TOTAL", len(manifest))
