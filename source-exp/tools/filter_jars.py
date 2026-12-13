"""Drop ML Kit jars whose classes are already provided by the app's own libs (duplicate-class guard)."""
import zipfile, glob, os
app = glob.glob('/tmp/proj/libs/*.jar')
appset = set()
for p in app:
    with zipfile.ZipFile(p) as z:
        appset.update(n for n in z.namelist() if n.endswith('.class'))
keep, drop = [], []
for line in open('/tmp/mlk/jars.txt'):
    p = line.strip()
    if not p:
        continue
    with zipfile.ZipFile(p) as z:
        classes = [n for n in z.namelist() if n.endswith('.class')]
    if classes and sum(1 for c in classes if c in appset) > 0.5 * len(classes):
        drop.append(os.path.basename(p))
    else:
        keep.append(p)
open('/tmp/mlk/jars-filtered.txt', 'w').write('\n'.join(keep))
print('kept', len(keep), 'dropped', drop)
