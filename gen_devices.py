import re, json
p = r"D:\小米云盘\文档\deepseek-harness\default-workspace\assets_dl\00000000\resource_record.xml"
s = open(p,'rb').read().decode('utf-8','replace')
parts = re.split(r'(?=<device_[0-9A-Fa-f]{8}>)', s)
rows = {}
for part in parts:
    m = re.match(r'<device_([0-9A-Fa-f]{8})>', part)
    if not m: continue
    did = m.group(1).upper()
    if did in rows: continue
    def g(tag):
        mm = re.search(r'<%s>(.*?)</%s>' % (tag, tag), part, re.S)
        return mm.group(1).strip() if mm else ""
    name = g('deviceName').replace('\ufffd','').strip()
    rows[did] = {
        "id": did, "name": name,
        "type": g('type'), "tws": g('tws_headset') == 'true',
        "disabled": g('disabled') == 'true', "v1": g('mapping_to_v1'),
        "region": g('region'),
    }
print("unique", len(rows))
json.dump(list(rows.values()), open('assets/devices_raw.json','w',encoding='utf-8'), ensure_ascii=False, indent=0)
rows = list(rows.values())
print("empty names:", sum(1 for r in rows if not r['name']))
print([r for r in rows if r['id'] in ('020103004D','01013004','0101210017','01013304')])
