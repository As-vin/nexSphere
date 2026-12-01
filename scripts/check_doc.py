with open(r'F:\Java_Project\vin_mainCode\nexSphere\业务设计.md','rb') as f:
    lines = f.readlines()
for i in [365,366,367,372,373,394,395,441,442]:
    raw = lines[i]
    print('Line %d prefix bytes: %s' % (i+1, [hex(c) for c in raw[:25]]))
