#!/system/bin/sh
UI=/data/data/io.github.jumaoli.mifitwatch6/shared_prefs/ui.xml
if [ -f "$UI" ]; then
    sed -i 's/name="glass_pending" value="true"/name="glass_pending" value="false"/' "$UI"
    echo "--- ui.xml ---"
    cat "$UI"
else
    echo "no ui.xml"
fi
