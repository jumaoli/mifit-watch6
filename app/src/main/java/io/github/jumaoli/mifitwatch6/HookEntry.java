package io.github.jumaoli.mifitwatch6;

import android.app.Application;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

/**
 * 小米运动健康 (com.mi.health) —— 把设备产品型号替换成模块里设定的目标型号。
 *
 * <p>默认：Xiaomi Watch 5 / 5 eSIM → Xiaomi Watch 6 eSIM，可在模块 App 里改。
 *
 * <p>配置由模块 App 通过 {@link ConfigProvider} 暴露，这里在
 * {@code Application#attach} 之后取到 Context，先读配置再装 Hook。
 *
 * <p>替换发生在数据进入 App 的边界：Cursor（Room/SQLite）、org.json、Gson。
 * 只改本地显示与产品配置查找，不动固件，也不改云端绑定。
 */
public class HookEntry implements IXposedHookLoadPackage {

    private static final String TARGET_PKG = "com.mi.health";
    private static final int MAX_LOG = 30;

    private static volatile boolean sHooksInstalled = false;
    private static volatile boolean sEnabled = true;
    private static volatile List<String> sSources = new ArrayList<String>();
    private static volatile String sTarget = Config.DEF_TARGET;
    private static volatile String sSourceName = Config.DEF_SOURCE_NAME;
    private static volatile String sTargetName = Config.DEF_TARGET_NAME;
    private static volatile boolean sParsing = false;
    private static volatile String sSn = "";
    private static volatile String sFw = "";
    private static volatile String sDeviceModel = "";
    private static volatile String sMac = "";
    private static volatile boolean sInSetText = false;
    private static volatile String sPdIdSrc = "";
    private static volatile String sPdIdTgt = "";
    private static int sLogCount = 0;

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (lpparam == null || !TARGET_PKG.equals(lpparam.packageName)) {
            return;
        }
        XposedBridge.log("[MiFitWatch6] loaded in " + lpparam.processName);
        try {
            XposedHelpers.findAndHookMethod(Application.class, "attach", Context.class,
                    new XC_MethodHook() {
                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                init((Context) param.args[0]);
                            } catch (Throwable t) {
                                XposedBridge.log("[MiFitWatch6] init failed: " + t);
                            }
                        }
                    });
        } catch (Throwable t) {
            XposedBridge.log("[MiFitWatch6] Application.attach hook failed: " + t);
        }
    }

    private static synchronized void init(final Context ctx) {
        if (sHooksInstalled) {
            return;
        }
        // 先用默认配置把 Hook 装上，避免错过 App 启动阶段的数据读取
        sSources = split(Config.DEF_SOURCES);
        loadConfig(ctx);
        installHooks(ctx.getClassLoader());
        sHooksInstalled = true;

        // Application.attach 时进程还在绑定，跨进程查询大概率返回 null，
        // 这里后台重试，读到配置后直接更新 volatile 字段（热生效）。
        new Thread(new Runnable() {
            @Override
            public void run() {
                for (int i = 0; i < 40; i++) {
                    try {
                        Thread.sleep(300);
                    } catch (InterruptedException ignored) {
                    }
                    String json = queryProvider(ctx);
                    if (json != null && applyJson(json, "provider-retry#" + i)) {
                        return;
                    }
                }
                XposedBridge.log("[MiFitWatch6] config retry exhausted, keeping defaults");
            }
        }, "MiFitWatch6-cfg").start();
    }

    // ------------------------------------------------------------------ 配置

    private static String queryProvider(Context ctx) {
        try {
            Cursor c = ctx.getContentResolver().query(
                    Uri.parse(ConfigProvider.URL), null, null, null, null);
            if (c == null) {
                return null;
            }
            try {
                if (!c.moveToFirst()) {
                    return null;
                }
                return c.getString(0);
            } finally {
                c.close();
            }
        } catch (Throwable t) {
            return null;
        }
    }

    private static void loadConfig(Context ctx) {
        // 通道 1：ContentProvider（进程绑定阶段可能返回 null，由重试线程兜底）
        String json = queryProvider(ctx);
        XposedBridge.log("[MiFitWatch6] provider json=" + (json == null ? "null" : "ok"));
        if (json != null && applyJson(json, "provider")) {
            return;
        }

        // 通道 2：XSharedPreferences（LSPosed 直接读模块的 shared_prefs）
        try {
            de.robv.android.xposed.XSharedPreferences xsp =
                    new de.robv.android.xposed.XSharedPreferences("io.github.jumaoli.mifitwatch6", "config");
            String target = xsp.getString(Config.KEY_TARGET, null);
            XposedBridge.log("[MiFitWatch6] xsp target=" + target);
            if (target != null && !target.isEmpty()) {
                sEnabled = xsp.getBoolean(Config.KEY_ENABLED, true);
                sTarget = target;
                sSourceName = xsp.getString(Config.KEY_SOURCE_NAME, Config.DEF_SOURCE_NAME);
                sTargetName = xsp.getString(Config.KEY_TARGET_NAME, Config.DEF_TARGET_NAME);
                sSources = split(xsp.getString(Config.KEY_SOURCES, Config.DEF_SOURCES));
                XposedBridge.log("[MiFitWatch6] config from xsp: " + sSources + " -> " + sTarget
                        + " (" + sTargetName + ")");
                return;
            }
        } catch (Throwable t) {
            XposedBridge.log("[MiFitWatch6] xsp failed: " + t);
        }

        XposedBridge.log("[MiFitWatch6] no config yet, using defaults");
        sSources = split(Config.DEF_SOURCES);
    }

    /** 返回是否成功解析。 */
    private static boolean applyJson(String json, String source) {
        sParsing = true;   // 解析配置期间不要被我们自己的 JSON Hook 改写
        try {
            JSONObject o = new JSONObject(json);
            sEnabled = o.optBoolean("enabled", true);
            JSONArray a = o.optJSONArray("sources");
            List<String> list = new ArrayList<String>();
            if (a != null) {
                for (int i = 0; i < a.length(); i++) {
                    String s = a.optString(i, "").trim();
                    if (!s.isEmpty()) {
                        list.add(s);
                    }
                }
            }
            if (list.isEmpty()) {
                list = split(Config.DEF_SOURCES);
            }
            sSources = list;
            sTarget = o.optString("target", Config.DEF_TARGET).trim();
            sSourceName = o.optString("sourceName", Config.DEF_SOURCE_NAME).trim();
            sTargetName = o.optString("targetName", Config.DEF_TARGET_NAME).trim();
            sSn = o.optString("sn", "").trim();
            sFw = o.optString("fw", "").trim();
            sDeviceModel = o.optString("deviceModel", "").trim();
            sMac = o.optString("mac", "").trim();
            sPdIdSrc = o.optString("pdIdSource", "").trim();
            sPdIdTgt = o.optString("pdIdTarget", "").trim();
            XposedBridge.log("[MiFitWatch6] config from " + source + ": enabled=" + sEnabled
                    + " sources=" + sSources + " target=" + sTarget
                    + " name=" + sSourceName + "->" + sTargetName + " sn=" + sSn + " fw=" + sFw + " model=" + sDeviceModel + " mac=" + sMac);
            return true;
        } catch (Throwable t) {
            XposedBridge.log("[MiFitWatch6] parse config failed: " + t);
            return false;
        } finally {
            sParsing = false;
        }
    }

    private static List<String> split(String raw) {
        List<String> out = new ArrayList<String>();
        for (String s : raw.split("[,，\\s]+")) {
            if (!s.isEmpty()) {
                out.add(s);
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ hooks

    private static void installHooks(ClassLoader cl) {
        // Room / SQLite
        hook(cl, "android.database.AbstractWindowedCursor", "getString", new Class<?>[]{int.class});
        hook(cl, "android.database.CursorWrapper", "getString", new Class<?>[]{int.class});
        hook(cl, "android.database.MatrixCursor", "getString", new Class<?>[]{int.class});
        // 云端 JSON
        hook(cl, "org.json.JSONObject", "getString", new Class<?>[]{String.class});
        hook(cl, "org.json.JSONObject", "optString", new Class<?>[]{String.class});
        hook(cl, "org.json.JSONObject", "optString", new Class<?>[]{String.class, String.class});
        // Gson
        hook(cl, "com.google.gson.stream.JsonReader", "nextString", new Class<?>[]{});
        // 蓝牙上报的设备信息（型号 / 软件版本 / 序列号 / MAC）直接进 TextView
        hookTextView(cl);
    }

    private static final XC_MethodHook REWRITE = new XC_MethodHook() {
        @Override
        protected void afterHookedMethod(MethodHookParam param) {
            Object r = param.getResult();
            if (!(r instanceof String)) {
                return;
            }
            String origin = (String) r;
            String mapped = mapByKey(keyOf(param), origin);
            if (mapped == null) {
                mapped = map(origin);
            }
            if (!origin.equals(mapped)) {
                param.setResult(mapped);
                if (sLogCount < MAX_LOG) {
                    sLogCount++;
                    XposedBridge.log("[MiFitWatch6] " + origin + " -> " + mapped);
                }
            }
        }
    };

    /**
     * 取当前这次读取的字段名：JSONObject 的 key，或 Cursor 的列名。
     * 用来只替换「序列号 / 固件版本 / pd_id」这几个明确字段，不误伤别的字符串。
     */
    private static String keyOf(XC_MethodHook.MethodHookParam p) {
        try {
            if (p.args == null || p.args.length == 0) {
                return null;
            }
            Object a0 = p.args[0];
            if (a0 instanceof String) {
                return (String) a0;
            }
            if (a0 instanceof Integer && p.thisObject instanceof android.database.Cursor) {
                return ((android.database.Cursor) p.thisObject)
                        .getColumnName((Integer) a0);
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    /** 返回 null 表示这个 key 没有覆盖规则。 */
    private static String mapByKey(String key, String value) {
        if (key == null) {
            return null;
        }
        switch (key.toLowerCase(java.util.Locale.ROOT)) {
            case "sn":
            case "devicesn":
            case "device_sn":
            case "serialnumber":
            case "serial_number":
                return empty(sSn) ? null : sSn;
            case "firmwareversion":
            case "firmware_version":
            case "fwversion":
            case "softwareversion":
            case "software_version":
            case "softversion":
                return empty(sFw) ? null : sFw;
            case "productid":
            case "product_id":
            case "pdid":
            case "pd_id":
                if (empty(sPdIdTgt)) {
                    return null;
                }
                // 配了源 pd_id 就只在匹配时替换，否则无条件替换
                return empty(sPdIdSrc) || sPdIdSrc.equals(value) ? sPdIdTgt : null;
            default:
                return null;
        }
    }

    private static boolean empty(String s) {
        return s == null || s.isEmpty();
    }

    private static void hook(ClassLoader cl, String className, String method, Class<?>[] params) {
        Class<?> c;
        try {
            c = Class.forName(className, false, cl);
        } catch (Throwable ignored) {
            try {
                c = Class.forName(className);
            } catch (Throwable t2) {
                XposedBridge.log("[MiFitWatch6] class not found: " + className);
                return;
            }
        }
        Object[] args = new Object[params.length + 1];
        System.arraycopy(params, 0, args, 0, params.length);
        args[params.length] = REWRITE;
        try {
            XposedHelpers.findAndHookMethod(c, method, args);
            XposedBridge.log("[MiFitWatch6] hooked " + className + "." + method);
        } catch (Throwable t) {
            XposedBridge.log("[MiFitWatch6] skip " + className + "." + method + ": " + t);
        }
    }

    // ------------------------------------------------------------------ 映射

    static String map(String s) {
        if (s == null || s.isEmpty() || !sEnabled || sParsing) {
            return s;
        }
        if (sTarget != null && !sTarget.isEmpty() && sSources.contains(s)) {
            return sTarget;
        }
        if (sSourceName != null && !sSourceName.isEmpty()
                && sTargetName != null && s.startsWith(sSourceName)) {
            return sTargetName + s.substring(sSourceName.length());
        }
        return s;
    }

    // ------------------------------------------------------------ 设备信息（蓝牙上报）

    /** 65344/CRAG526VP00166 */
    private static final java.util.regex.Pattern P_SN =
            java.util.regex.Pattern.compile("^\\d{3,6}/[A-Z0-9]{6,}$");
    /** OS4.0.196.0.VOFAECNXM */
    private static final java.util.regex.Pattern P_FW =
            java.util.regex.Pattern.compile("^OS\\d[0-9.]*\\.[A-Z0-9]+$");
    /** B0:A3:F2:D9:C2:41 */
    private static final java.util.regex.Pattern P_MAC =
            java.util.regex.Pattern.compile("^([0-9A-Fa-f]{2}:){5}[0-9A-Fa-f]{2}$");
    /** M2505W1 */
    private static final java.util.regex.Pattern P_MODEL =
            java.util.regex.Pattern.compile("^[A-Z]{1,3}\\d{4}[A-Z0-9]{1,3}$");

    private static void hookTextView(ClassLoader cl) {
        try {
            Class<?> tv = Class.forName("android.widget.TextView", false, cl);
            XposedHelpers.findAndHookMethod(tv, "setText", CharSequence.class, new XC_MethodHook() {
                @Override
                protected void beforeHookedMethod(MethodHookParam param) {
                    if (sInSetText) {
                        return;
                    }
                    Object a = param.args[0];
                    if (!(a instanceof CharSequence)) {
                        return;
                    }
                    String origin = a.toString();
                    String replaced = rewriteDeviceText(origin);
                    if (replaced == null) {
                        return;
                    }
                    sInSetText = true;
                    try {
                        param.args[0] = replaced;
                        if (sLogCount < MAX_LOG) {
                            sLogCount++;
                            XposedBridge.log("[MiFitWatch6] text " + origin + " -> " + replaced);
                        }
                    } finally {
                        sInSetText = false;
                    }
                }
            });
            XposedBridge.log("[MiFitWatch6] hooked TextView.setText");
        } catch (Throwable t) {
            XposedBridge.log("[MiFitWatch6] skip TextView.setText: " + t);
        }
    }

    /** 按格式特征识别设备信息，命中且有覆盖值时才替换。 */
    private static String rewriteDeviceText(String s) {
        if (s == null || s.isEmpty() || s.length() > 64) {
            return null;
        }
        try {
            if (!empty(sSn) && P_SN.matcher(s).matches()) {
                return sSn;
            }
            if (!empty(sFw) && P_FW.matcher(s).matches()) {
                return sFw;
            }
            if (!empty(sMac) && P_MAC.matcher(s).matches()) {
                return sMac;
            }
            if (!empty(sDeviceModel) && P_MODEL.matcher(s).matches()) {
                return sDeviceModel;
            }
        } catch (Throwable ignored) {
        }
        return null;
    }
}
