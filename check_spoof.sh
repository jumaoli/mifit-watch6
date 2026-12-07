#!/system/bin/sh
# 等 PackageManager 就绪后再启动小米运动健康
i=0
while [ $i -lt 30 ]; do
    act=$(cmd package resolve-activity --brief com.mi.health 2>/dev/null | tail -1)
    case "$act" in
        */*) break ;;
    esac
    i=$((i + 1))
    sleep 2
done
echo "activity=$act (waited $((i * 2))s)"
am force-stop com.mi.health
sleep 1
am start -W -n com.mi.health/com.xiaomi.fitness.login.SplashActivity 2>&1 | tail -3
sleep 10
echo "== pid =="
pidof com.mi.health
echo "== config channel =="
logcat -d -v brief 2>/dev/null | grep 'MiFitWatch6' | grep -iE 'resolveContentProvider|provider |provider$|xsp|from provider|from xsp|no config|parse config' | tail -8
echo "== mapping =="
logcat -d -v brief 2>/dev/null | grep 'MiFitWatch6] ' | grep -- '->' | tail -6
