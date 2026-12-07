#!/system/bin/sh
logcat -c
am force-stop com.mi.health
sleep 1
am start -n com.mi.health/com.xiaomi.fitness.login.SplashActivity >/dev/null 2>&1
sleep 8
echo "== pids =="
ps -A | grep 'com.mi.health' | awk '{print $2, $9}'
echo "== all MiFitWatch6 lines (fresh buffer) =="
logcat -d -v brief 2>/dev/null | grep 'MiFitWatch6'
