from PIL import Image
import os, collections

root = r"D:\MyCode\xfdj\docs\logo\master\logo-master-color.png"
im = Image.open(root).convert("RGB")
px = list(im.getdata())
groups = {"green": [], "dark": [], "white": []}
for r, g, b in px:
    if g > 150 and r < 120 and b > 120:
        groups["green"].append((r, g, b))
    elif (r + g + b) / 3 < 120:
        groups["dark"].append((r, g, b))
    elif (r + g + b) / 3 > 235:
        groups["white"].append((r, g, b))

for k, a in groups.items():
    if a:
        avg = tuple(round(sum(x[i] for x in a) / len(a)) for i in range(3))
        hexc = "#%02X%02X%02X" % avg
        print(k, avg, hexc, "n=", len(a))
    else:
        print(k, "none")
