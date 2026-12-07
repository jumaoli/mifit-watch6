import json, urllib.request, concurrent.futures
rows = json.load(open('assets/devices_raw.json', encoding='utf-8'))
extra = [
 {"id":"020103004D","name":"Xiaomi Buds 5 Pro Wi-Fi"},
 {"id":"0201010024","name":"Xiaomi Buds 4 Pro"},
 {"id":"0101210017","name":"Magnetic Handle"},
]
have = {r['id'] for r in rows}
for e in extra:
    if e['id'] not in have:
        rows.append({"id":e['id'],"name":e['name'],"tws":True,"disabled":False,"v1":"","region":""})
BASE = "https://cdn.cnbj1.fds.api.mi-img.com/bluetoothencrypt/fast_connect/%s.zip"
def check(r):
    try:
        req = urllib.request.Request(BASE % r['id'], method='HEAD', headers={'User-Agent':'Mozilla/5.0'})
        with urllib.request.urlopen(req, timeout=8) as resp:
            r['anim'] = resp.status == 200
    except Exception:
        r['anim'] = False
    return r
with concurrent.futures.ThreadPoolExecutor(max_workers=16) as ex:
    rows = list(ex.map(check, rows))
rows.sort(key=lambda r: (not r.get('anim'), r['name'], r['id']))
json.dump(rows, open('assets/devices.json','w',encoding='utf-8'), ensure_ascii=False, separators=(',',':'))
print("total", len(rows), "anim", sum(1 for r in rows if r.get('anim')))
