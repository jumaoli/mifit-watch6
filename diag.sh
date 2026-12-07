#!/system/bin/sh
echo "== crash buffer =="
logcat -d -b crash -v brief 2>/dev/null | tail -40
echo "== app related =="
logcat -d -v brief 2>/dev/null | grep -iE 'com\.mi\.health' | tail -25
echo "== LSPosed =="
logcat -d -v brief 2>/dev/null | grep -iE 'LSPosed|Xposed' | tail -20
echo "== try am start =="
am start -n com.mi.health/com.mi.health.WelcomeActivity 2>&1 | head -3
sleep 3
pidof com.mi.health
