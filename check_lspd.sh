#!/system/bin/sh
LOG=$(ls -t /data/adb/lspd/log/verbose_*.log | head -1)
echo "log: $LOG"
echo "--- total mifitwatch6 lines: $(grep -c mifitwatch6 "$LOG") ---"
grep 'MiFitWatch6]' "$LOG" | tail -8
