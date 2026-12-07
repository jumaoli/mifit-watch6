#!/system/bin/sh
am force-stop com.mi.health
sleep 1
am start -n com.mi.health/com.xiaomi.fitness.login.SplashActivity >/dev/null 2>&1
sleep 15
echo "== pid =="
pidof com.mi.health
echo "== MiFitWatch6 logs =="
logcat -d -v brief 2>/dev/null | grep 'MiFitWatch6' | tail -25
echo "== top activity =="
dumpsys activity activities 2>/dev/null | grep -m2 'topResumedActivity\|ResumedActivity'
