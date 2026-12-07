"""生成模块图标：圆角渐变底 + 白色手表 + 玻璃高光。"""
import os
from PIL import Image, ImageDraw, ImageFilter

S = 1024
img = Image.new("RGBA", (S, S), (0, 0, 0, 0))

# 渐变底
grad = Image.new("RGB", (S, S))
d = ImageDraw.Draw(grad)
c1, c2 = (54, 209, 103), (20, 138, 96)   # #36D167 -> #148A60
for y in range(S):
    t = y / (S - 1)
    # 对角渐变近似
    r = int(c1[0] + (c2[0] - c1[0]) * t)
    g = int(c1[1] + (c2[1] - c1[1]) * t)
    b = int(c1[2] + (c2[2] - c1[2]) * t)
    d.line([(0, y), (S, y)], fill=(r, g, b))

# 圆角遮罩
mask = Image.new("L", (S, S), 0)
ImageDraw.Draw(mask).rounded_rectangle([0, 0, S - 1, S - 1], radius=int(S * 0.235), fill=255)
img.paste(grad, (0, 0), mask)

# 顶部玻璃高光
gloss = Image.new("L", (S, S), 0)
gd = ImageDraw.Draw(gloss)
gd.ellipse([-S * 0.35, -S * 0.75, S * 1.35, S * 0.45], fill=64)
gloss = gloss.filter(ImageFilter.GaussianBlur(60))
gloss = Image.composite(gloss, Image.new("L", (S, S), 0), mask)
white = Image.new("RGBA", (S, S), (255, 255, 255, 255))
img = Image.composite(white, img, gloss.point(lambda v: int(v * 0.55)))

draw = ImageDraw.Draw(img)

# 表带（上下）
cx, cy = S // 2, S // 2
strap_w = int(S * 0.20)
draw.rounded_rectangle([cx - strap_w // 2, int(S * 0.10), cx + strap_w // 2, int(S * 0.30)],
                       radius=int(S * 0.03), fill=(255, 255, 255, 235))
draw.rounded_rectangle([cx - strap_w // 2, int(S * 0.70), cx + strap_w // 2, int(S * 0.90)],
                       radius=int(S * 0.03), fill=(255, 255, 255, 235))

# 表体
body_r = int(S * 0.29)
draw.rounded_rectangle([cx - body_r, cy - body_r, cx + body_r, cy + body_r],
                       radius=int(S * 0.10), fill=(255, 255, 255, 255))
# 表盘
face_r = int(S * 0.22)
draw.ellipse([cx - face_r, cy - face_r, cx + face_r, cy + face_r], fill=(24, 32, 30, 255))
# 指针
draw.line([(cx, cy), (cx, cy - int(face_r * 0.62))], fill=(54, 209, 103, 255), width=int(S * 0.022))
draw.line([(cx, cy), (cx + int(face_r * 0.48), cy + int(face_r * 0.22))], fill=(255, 255, 255, 255), width=int(S * 0.018))
draw.ellipse([cx - int(S * 0.018), cy - int(S * 0.018), cx + int(S * 0.018), cy + int(S * 0.018)],
             fill=(54, 209, 103, 255))

# 右下角玻璃小圆点
draw.ellipse([int(S * 0.66), int(S * 0.66), int(S * 0.78), int(S * 0.78)],
             fill=(255, 255, 255, 90))

out = os.path.join(os.path.dirname(os.path.abspath(__file__)), "icon-1024.png")
img.save(out)
print("saved", out, img.size)
