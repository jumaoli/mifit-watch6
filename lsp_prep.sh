#!/system/bin/sh
am force-stop org.lsposed.manager
echo "== lspd process =="
ps -A -o PID,NAME | grep -i lspd
echo "== log dir =="
ls -la /data/adb/lspd/log | head -5
echo "== copy db =="
rm -f /data/local/tmp/modules_config.db*
cp -f /data/adb/lspd/config/modules_config.db* /data/local/tmp/
chmod 666 /data/local/tmp/modules_config.db*
ls -la /data/local/tmp/modules_config.db*
