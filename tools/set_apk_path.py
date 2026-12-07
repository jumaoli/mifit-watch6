import sqlite3
import sys
import os

# 用法: python set_apk_path.py <modules_config.db> <apk_path>
db, apk = sys.argv[1], sys.argv[2]
MOD = 'io.github.jumaoli.mifitwatch6'
c = sqlite3.connect(db)
c.execute("UPDATE modules SET apk_path=? WHERE module_pkg_name=?", (apk, MOD))
c.execute("INSERT OR IGNORE INTO modules_state(module_pkg_name,user_id,enabled,scope_request_blocked) "
          "VALUES(?,0,1,0)", (MOD,))
c.execute("INSERT OR IGNORE INTO scope(module_pkg_name,app_pkg_name,user_id) VALUES(?,?,0)",
          (MOD, 'com.mi.health'))
c.commit()
c.execute("PRAGMA wal_checkpoint(TRUNCATE)")
c.commit()
for r in c.execute("select m.module_pkg_name, s.enabled, m.apk_path from modules m "
                   "left join modules_state s on s.module_pkg_name=m.module_pkg_name "
                   "where m.module_pkg_name=?", (MOD,)):
    print('module :', r)
for r in c.execute("select app_pkg_name from scope where module_pkg_name=?", (MOD,)):
    print('scope  :', r)
c.close()
