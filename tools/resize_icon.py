from PIL import Image
import os, sys
src = sys.argv[1]; root = sys.argv[2]
img = Image.open(src).convert("RGBA")
for name, size in [("mdpi",48),("hdpi",72),("xhdpi",96),("xxhdpi",144),("xxxhdpi",192)]:
    d = os.path.join(root, "app", "src", "main", "res", f"mipmap-{name}")
    os.makedirs(d, exist_ok=True)
    img.resize((size,size), Image.LANCZOS).save(os.path.join(d, "ic_launcher.png"))
    print("wrote", d, size)
