import re, json, sys
p = r"D:\小米云盘\文档\deepseek-harness\default-workspace\assets_dl\00000000\resource_record.xml"
raw = open(p,'rb').read()
print("bytes", len(raw))
for enc in ("utf-8","gbk"):
    try:
        s = raw.decode(enc)
        print(enc, "OK", s[s.find("REDMI Buds 8"):s.find("REDMI Buds 8")+60].replace("\n"," "))
    except Exception as e:
        print(enc, "ERR", e)
# find offending line
s = raw.decode("utf-8", "replace")
lines = s.splitlines()
print("lines", len(lines))
for i in range(1370,1380):
    print(i+1, lines[i])
