package de.robv.android.xposed;

/**
 * 编译期桩：XSharedPreferences 由 LSPosed 在运行时提供。
 * 只声明本模块用到的读取方法。
 */
public class XSharedPreferences {

    public XSharedPreferences(String packageName, String prefFileName) {
        throw new UnsupportedOperationException("stub");
    }

    public XSharedPreferences(java.io.File prefFile) {
        throw new UnsupportedOperationException("stub");
    }

    public boolean makeWorldReadable() {
        throw new UnsupportedOperationException("stub");
    }

    public void reload() {
        throw new UnsupportedOperationException("stub");
    }

    public boolean contains(String key) {
        throw new UnsupportedOperationException("stub");
    }

    public String getString(String key, String defValue) {
        throw new UnsupportedOperationException("stub");
    }

    public boolean getBoolean(String key, boolean defValue) {
        throw new UnsupportedOperationException("stub");
    }

    public int getInt(String key, int defValue) {
        throw new UnsupportedOperationException("stub");
    }
}
