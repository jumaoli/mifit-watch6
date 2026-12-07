#!/system/bin/sh
echo "== crash buffer (mi.health) =="
logcat -d -b crash -v brief 2>/dev/null | grep -i -A12 'com.mi.health' | tail -30
echo "== app lifecycle =="
logcat -d -v brief 2>/dev/null | grep -iE 'com\.mi\.health' | grep -iE 'died|crash|ANR|FATAL|Start proc|kill|Force' | tail -15
echo "== am start retry =="
am start -W -n com.mi.health/com.xiaomi.fitness.login.SplashActivity 2>&1 | tail -6
sleep 5
echo "== pid after =="
pidof com.mi.health
echo "== processes =="
ps -A | grep mi.health
