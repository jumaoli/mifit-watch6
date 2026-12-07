import json, io, sys
sys.stdout.reconfigure(encoding='utf-8', errors='replace')
p = r'D:\小米云盘\文档\deepseek-harness\default-workspace\watch6-spoof\p_main.json'
d = json.loads(io.open(p, encoding='utf-8').read())
print('top keys:', list(d.keys()) if isinstance(d, dict) else type(d))
if isinstance(d, dict):
    for k, v in d.items():
        print(' ', k, type(v).__name__, (len(v) if hasattr(v,'__len__') else ''))
