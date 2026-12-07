import sqlite3, os, sys
sys.stdout.reconfigure(encoding='utf-8', errors='replace')
base = r'D:\小米云盘\文档\deepseek-harness\default-workspace\mifit-watch6\lsposed'
db = os.path.join(base, 'modules_config.db')
NEW = '/data/app/~~33EWAHPpwE7JuwaBiVY93Q==/io.github.jumaoli.mifitwatch6-gLenJTRRsljIAb_FwXvdJQ==/base.apk'
MOD = 'io.github.jumaoli.mifitwatch6'
c = sqlite3.connect(db)
c.execute("UPDATE modules SET apk_path=? WHERE module_pkg_name=?", (NEW, MOD))
c.execute("INSERT OR IGNORE INTO modules_state(module_pkg_name,user_id,enabled,scope_request_blocked) VALUES(?,0,1,0)", (MOD,))
c.execute("INSERT OR IGNORE INTO scope(module_pkg_name,app_pkg_name,user_id) VALUES(?,?,0)", (MOD,'com.mi.health'))
c.commit()
c.execute("PRAGMA wal_checkpoint(TRUNCATE)")
c.commit()
for r in c.execute("select m.module_pkg_name, s.enabled, m.apk_path from modules m left join modules_state s on s.module_pkg_name=m.module_pkg_name where m.module_pkg_name=?", (MOD,)):
    print(r)
for r in c.execute("select * from scope where module_pkg_name=?", (MOD,)):
    print(r)
c.close()
