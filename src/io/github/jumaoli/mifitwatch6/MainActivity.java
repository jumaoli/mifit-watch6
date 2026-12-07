package io.github.jumaoli.mifitwatch6;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 模块设置页：选目标型号、改显示名、开关替换。
 * 设置保存在模块自己的 SharedPreferences，被注入的小米运动健康通过 ConfigProvider 读取。
 */
public class MainActivity extends Activity {

    private static final int BG = 0xFF121212;
    private static final int CARD = 0xFF1D1D1F;
    private static final int FG = 0xFFEDEDED;
    private static final int DIM = 0xFF8A8A8A;
    private static final int ACCENT = 0xFF3482FF;

    private EditText etSources;
    private EditText etTarget;
    private EditText etSourceName;
    private EditText etTargetName;
    private EditText etSearch;
    private TextView tvStatus;
    private Switch swEnabled;

    private final List<Device> all = new ArrayList<Device>();
    private DeviceAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        loadDevices();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG);
        root.setPadding(dp(18), dp(18) + statusBarHeight(), dp(18), dp(10));

        TextView title = text("手表身份替换", 22, FG, true);
        root.addView(title);
        root.addView(text("小米运动健康 · 作用域 com.mi.health", 12, DIM, false));

        tvStatus = text("", 13, ACCENT, false);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        statusLp.topMargin = dp(10);
        root.addView(tvStatus, statusLp);

        swEnabled = new Switch(this);
        swEnabled.setText("启用替换");
        swEnabled.setTextColor(FG);
        swEnabled.setTextSize(14);
        swEnabled.setPadding(0, dp(6), 0, dp(2));
        swEnabled.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                Config.setEnabled(MainActivity.this, isChecked);
                updateStatus();
            }
        });
        root.addView(swEnabled);

        etSources = field(root, "源型号（逗号分隔，可多个）", Config.DEF_SOURCES, false);
        etTarget = field(root, "目标型号", Config.DEF_TARGET, false);
        etSourceName = field(root, "源显示名前缀", Config.DEF_SOURCE_NAME, false);
        etTargetName = field(root, "目标显示名", Config.DEF_TARGET_NAME, false);

        LinearLayout btnRow = new LinearLayout(this);
        btnRow.setOrientation(LinearLayout.HORIZONTAL);
        Button save = button("保存");
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveConfig();
            }
        });
        Button reset = button("恢复默认");
        reset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Config.reset(MainActivity.this);
                Config.setEnabled(MainActivity.this, true);
                loadConfigToViews();
                Toast.makeText(MainActivity.this, "已恢复默认", Toast.LENGTH_SHORT).show();
            }
        });
        btnRow.addView(save, weightLp(1));
        btnRow.addView(reset, weightLp(1));
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        btnLp.topMargin = dp(10);
        root.addView(btnRow, btnLp);

        root.addView(text("点下面的设备即可设为目标（79 款，来自小米运动健康产品表）", 12, DIM, false));

        etSearch = new EditText(this);
        etSearch.setHint("搜索名称或型号");
        etSearch.setTextSize(13);
        etSearch.setTextColor(FG);
        etSearch.setHintTextColor(DIM);
        etSearch.setSingleLine(true);
        etSearch.setInputType(InputType.TYPE_CLASS_TEXT);
        etSearch.setBackgroundColor(CARD);
        etSearch.setPadding(dp(10), dp(6), dp(10), dp(6));
        LinearLayout.LayoutParams searchLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        searchLp.topMargin = dp(4);
        root.addView(etSearch, searchLp);
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int st, int c, int a) {
            }

            @Override
            public void onTextChanged(CharSequence s, int st, int b, int c) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                adapter.filter(etSearch.getText().toString());
            }
        });

        ListView list = new ListView(this);
        list.setDividerHeight(0);
        list.setBackgroundColor(BG);
        adapter = new DeviceAdapter(new ArrayList<Device>());
        list.setAdapter(adapter);
        adapter.filter("");
        list.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                Device d = adapter.getItem(position);
                etTarget.setText(d.model);
                etTargetName.setText(d.name);
                saveConfig();
                Toast.makeText(MainActivity.this,
                        "目标已设为 " + d.name + "，请强行停止小米运动健康后重开",
                        Toast.LENGTH_LONG).show();
            }
        });
        LinearLayout.LayoutParams listLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        listLp.topMargin = dp(6);
        root.addView(list, listLp);

        TextView open = text("打开小米运动健康 →", 13, ACCENT, false);
        open.setGravity(Gravity.CENTER);
        open.setPadding(0, dp(10), 0, dp(4));
        open.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = getPackageManager().getLaunchIntentForPackage("com.mi.health");
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(i);
                } else {
                    Toast.makeText(MainActivity.this, "没有找到小米运动健康", Toast.LENGTH_SHORT).show();
                }
            }
        });
        root.addView(open);

        setContentView(root);
        root.setFocusableInTouchMode(true);
        root.requestFocus();
        getWindow().setSoftInputMode(
                android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN
                        | android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        loadConfigToViews();
    }

    // ------------------------------------------------------------------ 配置读写

    private void loadConfigToViews() {
        etSources.setText(Config.sources(this));
        etTarget.setText(Config.target(this));
        etSourceName.setText(Config.sourceName(this));
        etTargetName.setText(Config.targetName(this));
        swEnabled.setChecked(Config.isEnabled(this));
        updateStatus();
    }

    private void saveConfig() {
        String target = etTarget.getText().toString().trim();
        String targetName = etTargetName.getText().toString().trim();
        if (target.isEmpty()) {
            Toast.makeText(this, "目标型号不能为空", Toast.LENGTH_SHORT).show();
            return;
        }
        Config.save(this,
                etSources.getText().toString(),
                target,
                etSourceName.getText().toString(),
                targetName);
        updateStatus();
        Toast.makeText(this, "已保存，请强行停止小米运动健康后重新打开", Toast.LENGTH_LONG).show();
    }

    private void updateStatus() {
        boolean on = Config.isEnabled(this);
        List<String> srcs = Config.sourceList(this);
        String src = srcs.isEmpty() ? "-" : srcs.get(0)
                + (srcs.size() > 1 ? " 等 " + srcs.size() + " 个" : "");
        tvStatus.setText((on ? "生效中：" : "已停用：")
                + Config.sourceName(this) + "  [" + src + "]\n"
                + "→ " + Config.targetName(this) + "  [" + Config.target(this) + "]");
    }

    private int statusBarHeight() {
        int id = getResources().getIdentifier("status_bar_height", "dimen", "android");
        return id > 0 ? getResources().getDimensionPixelSize(id) : dp(24);
    }

    // ------------------------------------------------------------------ 视图工具

    private EditText field(LinearLayout parent, String hint, String def, boolean multiline) {
        TextView label = text(hint, 12, DIM, false);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        parent.addView(label, lp);

        EditText et = new EditText(this);
        et.setTextSize(13);
        et.setTextColor(FG);
        et.setHintTextColor(DIM);
        et.setHint(def);
        et.setSingleLine(!multiline);
        et.setBackgroundColor(CARD);
        et.setPadding(dp(10), dp(6), dp(10), dp(6));
        parent.addView(et);
        return et;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(14);
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        b.setBackgroundColor(0xFF2A2A2E);
        return b;
    }

    private LinearLayout.LayoutParams weightLp(float w) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, w);
        lp.rightMargin = dp(6);
        return lp;
    }

    private TextView text(String s, int sp, int color, boolean bold) {
        TextView tv = new TextView(this);
        tv.setText(s);
        tv.setTextSize(sp);
        tv.setTextColor(color);
        if (bold) {
            tv.setTypeface(tv.getTypeface(), android.graphics.Typeface.BOLD);
        }
        return tv;
    }

    private int dp(int v) {
        return (int) (getResources().getDisplayMetrics().density * v + 0.5f);
    }

    // ------------------------------------------------------------------ 设备列表

    private void loadDevices() {
        try {
            InputStream in = getAssets().open("devices.json");
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[8192];
            int n;
            while ((n = in.read(buf)) > 0) {
                bos.write(buf, 0, n);
            }
            in.close();
            JSONArray a = new JSONArray(new String(bos.toByteArray(), "UTF-8"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o == null) {
                    continue;
                }
                String model = o.optString("model", "");
                if (model.isEmpty()) {
                    continue;
                }
                all.add(new Device(model, o.optString("name", model), o.optInt("pd_id", 0)));
            }
        } catch (Throwable t) {
            Toast.makeText(this, "读取设备列表失败：" + t, Toast.LENGTH_LONG).show();
        }
    }

    static final class Device {
        final String model;
        final String name;
        final int pdId;

        Device(String model, String name, int pdId) {
            this.model = model;
            this.name = name;
            this.pdId = pdId;
        }
    }

    private final class DeviceAdapter extends BaseAdapter {

        private final List<Device> items;

        DeviceAdapter(List<Device> items) {
            this.items = items;
        }

        void filter(String q) {
            String key = q == null ? "" : q.trim().toLowerCase(Locale.ROOT);
            items.clear();
            for (Device d : all) {
                if (key.isEmpty()
                        || d.name.toLowerCase(Locale.ROOT).contains(key)
                        || d.model.toLowerCase(Locale.ROOT).contains(key)
                        || String.valueOf(d.pdId).contains(key)) {
                    items.add(d);
                }
            }
            notifyDataSetChanged();
        }

        @Override
        public int getCount() {
            return items.size();
        }

        @Override
        public Device getItem(int position) {
            return items.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            LinearLayout row;
            if (convertView instanceof LinearLayout) {
                row = (LinearLayout) convertView;
            } else {
                row = new LinearLayout(MainActivity.this);
                row.setOrientation(LinearLayout.VERTICAL);
                row.setPadding(dp(10), dp(8), dp(10), dp(8));
                row.setBackgroundColor(CARD);
                TextView name = text("", 15, FG, false);
                TextView sub = text("", 11, DIM, false);
                row.addView(name);
                row.addView(sub);
                row.setTag(new TextView[]{name, sub});
            }
            Device d = items.get(position);
            TextView[] tvs = (TextView[]) row.getTag();
            tvs[0].setText(d.name);
            tvs[1].setText(d.model + "   pd_id=" + d.pdId);
            return row;
        }
    }
}
