import sqlite3, shutil, os, sys
sys.stdout.reconfigure(encoding='utf-8', errors='replace')
base = r'D:\小米云盘\文档\deepseek-harness\default-workspace\mifit-watch6\lsposed'
tmp = os.path.join(os.environ['TEMP'],'lspdb'); os.makedirs(tmp, exist_ok=True)
for f in ['modules_config.db','modules_config.db-wal','modules_config.db-shm']:
    s=os.path.join(base,f)
    if os.path.exists(s): shutil.copy(s, os.path.join(tmp,f))
c=sqlite3.connect(os.path.join(tmp,'modules_config.db'))
for (name,sql) in c.execute("select name,sql from sqlite_master where type='table'"):
    print('=== TABLE', name, '===')
    print(sql)
    cols=[r[1] for r in c.execute(f'pragma table_info("{name}")')]
    for row in c.execute(f'select * from "{name}" limit 12'):
        print('  ', dict(zip(cols,row)))
