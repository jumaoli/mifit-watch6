#!/system/bin/sh
LOG=$(ls -t /data/adb/lspd/log/*.log 2>/dev/null | head -1)
echo "log: $LOG"
grep -a -E "TextView|config from|config retry|MiFitWatch6\] text" "$LOG" | tail -40
