#!/system/bin/sh
# 用 root 造一份模块的 shared_prefs，验证 XSharedPreferences 通道
PKG=io.github.jumaoli.mifitwatch6
UID_APP=$(stat -c '%u' /data/data/$PKG)
DIR=/data/data/$PKG/shared_prefs
mkdir -p $DIR
cp -f /data/local/tmp/config.xml $DIR/config.xml
chown $UID_APP:$UID_APP $DIR $DIR/config.xml
chmod 755 $DIR
chmod 644 $DIR/config.xml
ls -la $DIR
echo "--- content ---"
cat $DIR/config.xml
