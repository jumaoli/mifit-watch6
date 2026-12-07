#!/system/bin/sh
echo "== enabled modules =="
ls -t /data/adb/lspd/log/ | head -3
echo "== module in lspd log =="
grep -h -c MiFitWatch6 /data/adb/lspd/log/*.log 2>/dev/null | paste -sd+ - 2>/dev/null
grep -h MiFitWatch6 /data/adb/lspd/log/*.log 2>/dev/null | tail -10
echo "== restart app =="
am force-stop com.mi.health
sleep 1
monkey -p com.mi.health -c android.intent.category.LAUNCHER 1 >/dev/null 2>&1
sleep 12
echo "== app pid =="
pidof com.mi.health
echo "== logcat MiFitWatch6 =="
logcat -d -v brief 2>/dev/null | grep -iE 'MiFitWatch6|mifitwatch6' | tail -30
echo "== lspd log after =="
grep -h MiFitWatch6 /data/adb/lspd/log/*.log 2>/dev/null | tail -20
