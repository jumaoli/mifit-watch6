import json, io, sys
sys.stdout.reconfigure(encoding='utf-8', errors='replace')
src = r'D:\小米云盘\文档\deepseek-harness\default-workspace\watch6-spoof\p_main.json'
out = r'D:\小米云盘\文档\deepseek-harness\default-workspace\mifit-watch6\assets\devices.json'
d = json.loads(io.open(src, encoding='utf-8').read())
rows = [{'model': it.get('model',''), 'name': it.get('pd_name',''), 'pd_id': it.get('pd_id',0)}
        for it in d['list']]
rows.sort(key=lambda r: (r['name'], r['model']))
json.dump(rows, io.open(out,'w',encoding='utf-8'), ensure_ascii=False, indent=1)
print('wrote', len(rows), 'devices')
for r in rows[:4]: print(' ', r['name'], '|', r['model'], '|', r['pd_id'])
for r in rows:
    if r['model'] in ('miwear.watch.q61','miwear.watch.q61lte','miwear.watch.o61lte'):
        print(' target:', r['name'], '|', r['model'], '|', r['pd_id'])
