import re
p = r"D:\小米云盘\文档\deepseek-harness\default-workspace\assets_dl\00000000\resource_record.xml"
s = open(p,'rb').read().decode('utf-8','replace')
ids = re.findall(r'<deviceId>\s*([0-9A-Fa-f]{8})\s*</deviceId>', s)
print("deviceId tags", len(ids), "unique", len(set(ids)))
print("has 020103004D:", '020103004D' in ids, " 01013004:", '01013004' in ids)
print("open tags", len(re.findall(r'<device_[0-9A-Fa-f]{8}>', s)))
print("close tags", len(re.findall(r'</device_[0-9A-Fa-f]{8}>', s)))
