package io.github.jumaoli.mifitwatch6;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/** 模块配置：模块 App 里改，被注入的小米运动健康通过 ConfigProvider 读。 */
public final class Config {

    private static final String FILE = "config";

    public static final String KEY_ENABLED = "enabled";
    public static final String KEY_SOURCES = "sources";
    public static final String KEY_TARGET = "target";
    public static final String KEY_SOURCE_NAME = "source_name";
    public static final String KEY_TARGET_NAME = "target_name";

    /** 默认：手表 5 / 手表 5 eSIM -> 手表 6 eSIM */
    public static final String DEF_SOURCES = "miwear.watch.o61lte,miwear.watch.o61";
    public static final String DEF_TARGET = "miwear.watch.q61lte";
    public static final String DEF_SOURCE_NAME = "Xiaomi Watch 5";
    public static final String DEF_TARGET_NAME = "Xiaomi Watch 6";

    private Config() {
    }

    public static SharedPreferences sp(Context c) {
        return c.getSharedPreferences(FILE, Context.MODE_PRIVATE);
    }

    public static boolean isEnabled(Context c) {
        return sp(c).getBoolean(KEY_ENABLED, true);
    }

    public static void setEnabled(Context c, boolean v) {
        sp(c).edit().putBoolean(KEY_ENABLED, v).apply();
    }

    public static String sources(Context c) {
        return sp(c).getString(KEY_SOURCES, DEF_SOURCES);
    }

    public static String target(Context c) {
        return sp(c).getString(KEY_TARGET, DEF_TARGET);
    }

    public static String sourceName(Context c) {
        return sp(c).getString(KEY_SOURCE_NAME, DEF_SOURCE_NAME);
    }

    public static String targetName(Context c) {
        return sp(c).getString(KEY_TARGET_NAME, DEF_TARGET_NAME);
    }

    public static void save(Context c, String sources, String target,
                            String sourceName, String targetName) {
        sp(c).edit()
                .putString(KEY_SOURCES, sources == null ? "" : sources.trim())
                .putString(KEY_TARGET, target == null ? "" : target.trim())
                .putString(KEY_SOURCE_NAME, sourceName == null ? "" : sourceName.trim())
                .putString(KEY_TARGET_NAME, targetName == null ? "" : targetName.trim())
                .commit();   // 同步写盘，保证被注入进程能立刻读到
        relaxPermissions(c);
    }

    /**
     * 尽量让 shared_prefs/config.xml 对其他 uid 可读，
     * 这样 LSPosed 的 XSharedPreferences 通道也能读到（ContentProvider 不通时的兜底）。
     */
    private static void relaxPermissions(Context c) {
        try {
            java.io.File dir = new java.io.File(c.getApplicationInfo().dataDir, "shared_prefs");
            java.io.File f = new java.io.File(dir, FILE + ".xml");
            dir.setExecutable(true, false);
            dir.setReadable(true, false);
            f.setReadable(true, false);
        } catch (Throwable ignored) {
        }
    }

    public static void reset(Context c) {
        SharedPreferences.Editor e = sp(c).edit();
        e.remove(KEY_SOURCES).remove(KEY_TARGET).remove(KEY_SOURCE_NAME).remove(KEY_TARGET_NAME)
                .remove(KEY_SN).remove(KEY_FW).remove(KEY_MODEL).remove(KEY_MAC).remove(KEY_PDID_SRC).remove(KEY_PDID_TGT);
        e.commit();
        relaxPermissions(c);
    }

    // ------------------------------------------------------------------ 可选覆盖项

    public static final String KEY_SN = "sn_override";
    public static final String KEY_FW = "fw_override";
    public static final String KEY_MODEL = "model_override";
    public static final String KEY_MAC = "mac_override";
    public static final String KEY_PDID_SRC = "pdid_source";
    public static final String KEY_PDID_TGT = "pdid_target";

    public static String sn(Context c) {
        return sp(c).getString(KEY_SN, "");
    }

    public static void setSn(Context c, String v) {
        sp(c).edit().putString(KEY_SN, v == null ? "" : v.trim()).commit();
    }

    public static String fw(Context c) {
        return sp(c).getString(KEY_FW, "");
    }

    public static void setFw(Context c, String v) {
        sp(c).edit().putString(KEY_FW, v == null ? "" : v.trim()).commit();
    }

    public static String deviceModel(Context c) {
        return sp(c).getString(KEY_MODEL, "");
    }

    public static void setDeviceModel(Context c, String v) {
        sp(c).edit().putString(KEY_MODEL, v == null ? "" : v.trim()).commit();
    }

    public static String mac(Context c) {
        return sp(c).getString(KEY_MAC, "");
    }

    public static void setMac(Context c, String v) {
        sp(c).edit().putString(KEY_MAC, v == null ? "" : v.trim()).commit();
    }

    public static String pdIdSource(Context c) {
        return sp(c).getString(KEY_PDID_SRC, "");
    }

    public static void setPdIdSource(Context c, String v) {
        sp(c).edit().putString(KEY_PDID_SRC, v == null ? "" : v.trim()).commit();
    }

    public static String pdIdTarget(Context c) {
        return sp(c).getString(KEY_PDID_TGT, "");
    }

    public static void setPdIdTarget(Context c, String v) {
        sp(c).edit().putString(KEY_PDID_TGT, v == null ? "" : v.trim()).commit();
    }


    /** 逗号/空白分隔的源型号列表。 */
    public static List<String> sourceList(Context c) {
        List<String> out = new ArrayList<>();
        for (String s : sources(c).split("[,，\\s]+")) {
            if (!s.isEmpty()) out.add(s);
        }
        return out;
    }

    /** 给被注入进程读的完整配置。 */
    public static String configJson(Context c) {
        JSONObject o = new JSONObject();
        try {
            o.put("enabled", isEnabled(c));
            JSONArray a = new JSONArray();
            for (String s : sourceList(c)) a.put(s);
            o.put("sources", a);
            o.put("target", target(c));
            o.put("sourceName", sourceName(c));
            o.put("targetName", targetName(c));
            o.put("sn", sn(c));
            o.put("fw", fw(c));
            o.put("deviceModel", deviceModel(c));
            o.put("mac", mac(c));
            o.put("pdIdSource", pdIdSource(c));
            o.put("pdIdTarget", pdIdTarget(c));
        } catch (Throwable ignored) {
        }
        return o.toString();
    }
}

