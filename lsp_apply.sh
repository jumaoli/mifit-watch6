#!/system/bin/sh
# 把改好的 LSPosed 配置库写回去
kill $(pidof lspd) 2>/dev/null
sleep 1
cp -f /data/local/tmp/modules_config.db.new /data/adb/lspd/config/modules_config.db || exit 1
rm -f /data/adb/lspd/config/modules_config.db-wal /data/adb/lspd/config/modules_config.db-shm
chmod 666 /data/adb/lspd/config/modules_config.db
ls -la /data/adb/lspd/config/
echo "applied"
