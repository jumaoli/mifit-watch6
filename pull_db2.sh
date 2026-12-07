#!/system/bin/sh
D=/data/local/tmp/midata2
rm -rf $D
mkdir -p $D
cp -f /data/data/com.mi.health/databases/device_db* $D/ 2>/dev/null
chmod -R 666 $D 2>/dev/null
chown -R shell:shell $D 2>/dev/null
ls -la $D
