package com.chinashb.www.mobileerp.warehouse;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.text.InputType;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.chinashb.www.mobileerp.BaseActivity;
import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.commonactivity.CustomScannerActivity;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.ToastUtil;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.UUID;

/**
 * codex by john 2026-12-15 - 杭州胜华波无纸化盘点 Android 首期工作台。
 *
 * 物控管理仓保留原 V3 入口；杭州各类任务走同一个服务端接口。
 */
public class HangzhouStocktakeMainActivity extends BaseActivity {
    // 杭州入口固定业务范围；登录人仍由服务端校验是否有该范围的盘点权限。
    static final int STOCKTAKE_BU_ID = 198;
    static final int STOCKTAKE_AC_TYPE = 1;
    private static final int COLOR_NAVY = Color.rgb(29, 68, 112);
    private static final int COLOR_BRAND = Color.rgb(40, 91, 145);
    private static final int COLOR_BRAND_LIGHT = Color.rgb(234, 242, 252);
    private static final int COLOR_INK = Color.rgb(25, 44, 65);
    private static final int COLOR_MUTED = Color.rgb(91, 108, 126);
    private static final int COLOR_LINE = Color.rgb(219, 227, 237);
    private JSONObject taskForScan;
    private boolean taskRequestRunning;
    // 当前扫码所选任务分类，回调时仍须由服务器核对方案和区域。
    private String taskModeForScan;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.rgb(243, 246, 250));

        root.addView(buildTopBar());

        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dip(14), dip(12), dip(14), dip(18));
        scrollView.addView(content, new ScrollView.LayoutParams(
                ScrollView.LayoutParams.MATCH_PARENT,
                ScrollView.LayoutParams.MATCH_PARENT));
        root.addView(scrollView, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f));

        content.addView(sectionTitle("当前人员与范围"));
        content.addView(infoPanel("操作人", UserSingleton.get().getHRName()));
        content.addView(infoPanel("BU", STOCKTAKE_BU_ID + "  杭州胜华波"));

        content.addView(sectionTitle("我的盘点任务"));
        content.addView(modeButton("我的任务", "杭州物控仓 · 不停线派发试点", true,
                v -> requestTaskOperation(1, "", null, null)));
        content.addView(modeButton(
                "物控管理仓",
                "EOS 零件账 + 金蝶三方核对",
                true,
                v -> openMaterialWarehouseCount()));
        content.addView(modeButton(
                "车间线边仓",
                "线边仓待办与区域核对",
                true,
                v -> openCaptureTasks("LINE")));
        content.addView(modeButton(
                "在制品",
                "在制品待办与区域核对",
                true,
                v -> openCaptureTasks("WIP")));

        content.addView(sectionTitle("杭州方案关键规则"));
        content.addView(rulePanel(new String[]{
                "停线盘必须先冻结库存并生成同一时点快照。",
                "临时、抽样盘不锁库，不生成方案快照，仅作核查。",
                "明盘、暗盘由方案控制，现场不能自行切换。",
                "未盘不等于零；空位必须单独确认。",
                "线边仓先扫临时货位，再识别物料。",
                "在产品只录产品、工序和数量，由服务端还原原料。",
                "金蝶盘盈使用其他入库，盘亏使用其他出库，类型均为期初库存调整。"
        }));

        setContentView(root);

    }

    private View buildTopBar() {
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER_VERTICAL);
        topBar.setBackgroundColor(COLOR_NAVY);
        topBar.setPadding(0, 0, 0, 0);

        Button backButton = new Button(this);
        backButton.setText("返回");
        backButton.setAllCaps(false);
        backButton.setTextColor(Color.WHITE);
        backButton.setBackgroundColor(Color.TRANSPARENT);
        backButton.setMinWidth(0);
        backButton.setMinHeight(0);
        backButton.setPadding(dip(12), 0, dip(12), 0);
        backButton.setOnClickListener(v -> finish());
        topBar.addView(backButton, new LinearLayout.LayoutParams(dip(64), dip(52)));

        TextView title = new TextView(this);
        title.setText("杭州胜华波盘点");
        title.setTextColor(Color.WHITE);
        title.setTextSize(18);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setGravity(Gravity.CENTER);
        topBar.addView(title, new LinearLayout.LayoutParams(0, dip(52), 1f));

        topBar.addView(new View(this), new LinearLayout.LayoutParams(dip(64), dip(52)));
        return topBar;
    }

    private TextView sectionTitle(String text) {
        TextView title = new TextView(this);
        title.setText(text);
        title.setTextColor(COLOR_INK);
        title.setTextSize(17);
        title.setTypeface(Typeface.DEFAULT_BOLD);
        title.setPadding(0, dip(14), 0, dip(6));
        return title;
    }

    private View infoPanel(String label, String value) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.HORIZONTAL);
        panel.setPadding(dip(12), dip(9), dip(12), dip(9));
        panel.setBackground(panelBackground(Color.WHITE, COLOR_LINE, 8));

        TextView labelView = new TextView(this);
        labelView.setText(label);
        labelView.setTextColor(COLOR_MUTED);
        labelView.setTextSize(14);
        panel.addView(labelView, new LinearLayout.LayoutParams(dip(86), LinearLayout.LayoutParams.WRAP_CONTENT));

        TextView valueView = new TextView(this);
        valueView.setText(value == null ? "" : value);
        valueView.setTextColor(COLOR_INK);
        valueView.setTextSize(15);
        valueView.setGravity(Gravity.END);
        panel.addView(valueView, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return withBottomMargin(panel, 7);
    }

    private View modeButton(String title, String subtitle, boolean enabled, View.OnClickListener listener) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dip(14), dip(13), dip(14), dip(13));
        panel.setBackground(panelBackground(
                enabled ? COLOR_BRAND_LIGHT : Color.rgb(238, 242, 245),
                enabled ? Color.rgb(183, 206, 232) : COLOR_LINE,
                8));

        TextView titleView = new TextView(this);
        titleView.setText(title);
        titleView.setTextColor(enabled ? COLOR_BRAND : COLOR_MUTED);
        titleView.setTextSize(17);
        titleView.setTypeface(Typeface.DEFAULT_BOLD);
        panel.addView(titleView);

        TextView subtitleView = new TextView(this);
        subtitleView.setText(subtitle);
        subtitleView.setTextColor(COLOR_MUTED);
        subtitleView.setTextSize(13);
        subtitleView.setPadding(0, dip(4), 0, 0);
        panel.addView(subtitleView);

        if (enabled) {
            panel.setOnClickListener(listener);
        } else {
            panel.setOnClickListener(listener);
            panel.setAlpha(0.58f);
        }
        return withBottomMargin(panel, 9);
    }

    private View rulePanel(String[] rules) {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dip(12), dip(10), dip(12), dip(10));
        panel.setBackground(panelBackground(Color.WHITE, COLOR_LINE, 8));
        for (String rule : rules) {
            TextView ruleView = new TextView(this);
            ruleView.setText("- " + rule);
            ruleView.setTextColor(COLOR_INK);
            ruleView.setTextSize(14);
            ruleView.setLineSpacing(0, 1.15f);
            ruleView.setPadding(0, dip(4), 0, dip(4));
            panel.addView(ruleView);
        }
        return panel;
    }

    private GradientDrawable panelBackground(int fillColor, int strokeColor, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fillColor);
        drawable.setStroke(dip(1), strokeColor);
        drawable.setCornerRadius(dip(radiusDp));
        return drawable;
    }

    private View withBottomMargin(View view, int marginDp) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dip(marginDp);
        view.setLayoutParams(params);
        return view;
    }

    private void openMaterialWarehouseCount() {
        Intent intent = new Intent(this, StockCheckPartInvCommonNewActivity.class);
        intent.putExtra("Hangzhou_Mode", true);
        startActivity(intent);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result == null) {
            super.onActivityResult(requestCode, resultCode, data);
            return;
        }
        JSONObject task = taskForScan;
        String mode = taskModeForScan;
        taskForScan = null;
        taskModeForScan = null;
        if (task != null && !TextUtils.isEmpty(result.getContents())) {
            requestTaskOperation(1, mode, task, result.getContents().trim());
        }
    }

    private void requestTaskOperation(int page, String mode, JSONObject task, String barcode) {
        if (taskRequestRunning) {
            return;
        }
        String token = UserSingleton.get().getHangzhouStocktakeToken();
        if (TextUtils.isEmpty(token)) {
            String error = UserSingleton.get().getHangzhouStocktakeError();
            ToastUtil.showFailureLong(TextUtils.isEmpty(error) ? "请退出并使用 EOS 账号密码登录一次" : error);
            return;
        }
        taskRequestRunning = true;
        new AsyncTask<Void, Void, JSONObject>() {
            private String failure;

            @Override
            protected JSONObject doInBackground(Void... params) {
                try {
                    JSONObject query = new JSONObject();
                    query.put("Bu_ID", STOCKTAKE_BU_ID);
                    if (!TextUtils.isEmpty(mode)) {
                        query.put("CaptureMode", mode);
                    }
                    if (task != null) {
                        query.put("Warehouse_ID", task.getInt("Warehouse_ID"));
                    } else if (TextUtils.isEmpty(mode)) {
                        query.put("Warehouse_ID", loadPilotWarehouse());
                    }
                    WsResult reply;
                    if (task == null) {
                        query.put("Page", page);
                        reply = WebServiceUtil.callHangzhouStocktake("MyTasks", token, query.toString());
                    } else {
                        query.put("Plan_ID", task.getString("Plan_ID"));
                        query.put("Task_ID", task.getString("Task_ID"));
                        query.put("PlanVersion", task.getInt("PlanVersion"));
                        query.put("LocationBarcode", barcode);
                        reply = WebServiceUtil.callHangzhouStocktake("ResolveContext", token, query.toString());
                    }
                    return readTaskReply(reply);
                } catch (IllegalStateException e) {
                    failure = e.getMessage();
                } catch (Exception e) {
                    failure = "未能读取杭州盘点服务，请稍后重试";
                }
                return null;
            }

            @Override
            protected void onPostExecute(JSONObject result) {
                taskRequestRunning = false;
                if (isFinishing() || isDestroyed()
                        || !token.equals(UserSingleton.get().getHangzhouStocktakeToken())) {
                    return;
                }
                if (result == null) {
                    if (failure != null && failure.contains("盘点登录状态已失效")) {
                        UserSingleton.get().setHangzhouStocktakeSession(null, failure);
                    } else if (failure != null && failure.contains("受保护的内网")) {
                        failure = "当前服务连接未通过传输校验，请连接公司内网或使用已配置的 HTTPS 服务地址";
                    }
                    ToastUtil.showFailureLong(failure);
                } else if (task == null) {
                    showMyTasks(result, page, mode);
                } else if (result.optBoolean("CanInput")) {
                    showCaptureForm(mode, task, barcode);
                } else if (result.optBoolean("LocationVerified")) {
                    ToastUtil.showSuccessShort("区域已核对：" + result.optString("Area", ""));
                }
            }
        }.execute();
    }

    // 暂存请求按站点、登录人、对象隔离；只记业务请求，不记票据或密码。
    private String pendingCaptureKey(String mode) {
        UserSingleton user = UserSingleton.get();
        return "pending_" + user.getHRID() + "_" + user.isTestEnvironment() + "_" + mode;
    }

    private void openCaptureTasks(String mode) {
        String key = pendingCaptureKey(mode);
        String pending = getPreferences(MODE_PRIVATE).getString(key, "");
        if (!TextUtils.isEmpty(pending)) {
            new AlertDialog.Builder(this)
                    .setTitle("上次暂存尚未确认")
                    .setMessage("核对后才能继续登记，避免同一笔实盘重复写入。")
                    .setNegativeButton("关闭", null)
                    .setPositiveButton("核对并重试", (dialog, which) -> submitCapture(mode, key, pending))
                    .show();
            return;
        }
        requestTaskOperation(1, mode, null, null);
    }

    private void showCaptureForm(String mode, JSONObject task, String barcode) {
        boolean line = "LINE".equals(mode);
        LinearLayout fields = new LinearLayout(this);
        fields.setOrientation(LinearLayout.VERTICAL);
        fields.setPadding(dip(24), 0, dip(24), dip(10));
        int number = InputType.TYPE_CLASS_NUMBER;
        EditText item = captureField(fields, line ? "金蝶物料编码" : "产品 ID",
                line ? InputType.TYPE_CLASS_TEXT : number);
        EditText detail = captureField(fields, line ? "批次（无批次可留空）" : "工序 ID",
                line ? InputType.TYPE_CLASS_TEXT : number);
        EditText qty = captureField(fields, "实盘数量", number | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        EditText unit = captureField(fields, "单位", InputType.TYPE_CLASS_TEXT);
        ScrollView scroller = new ScrollView(this);
        scroller.addView(fields);
        AlertDialog form = new AlertDialog.Builder(this)
                .setTitle(line ? "线边仓实盘暂存" : "在制品实盘暂存")
                .setMessage(task.optString("Area"))
                .setView(scroller)
                .setNegativeButton("取消", null)
                .setPositiveButton("暂存", null)
                .create();
        form.setOnShowListener(window -> form.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String itemValue = item.getText().toString().trim();
            String detailValue = detail.getText().toString().trim();
            String qtyValue = qty.getText().toString().trim().replace(',', '.');
            String unitValue = unit.getText().toString().trim();
            try {
                if (!qtyValue.matches("[0-9]{1,13}(\\.[0-9]{1,6})?")
                        || new java.math.BigDecimal(qtyValue).signum() <= 0) {
                    qty.setError("填写大于零、最多六位小数的数量");
                    return;
                }
                if (unitValue.isEmpty() || unitValue.length() > 32) {
                    unit.setError("请填写正确单位");
                    return;
                }
                JSONObject query = new JSONObject();
                query.put("Request_ID", UUID.randomUUID().toString());
                query.put("Bu_ID", STOCKTAKE_BU_ID);
                query.put("Warehouse_ID", task.getInt("Warehouse_ID"));
                query.put("Plan_ID", task.getString("Plan_ID"));
                query.put("Task_ID", task.getString("Task_ID"));
                query.put("PlanVersion", task.getInt("PlanVersion"));
                query.put("LocationBarcode", barcode);
                query.put("Qty", qtyValue);
                query.put("UnitCode", unitValue);
                if (line) {
                    if (itemValue.isEmpty() || itemValue.length() > 64 || detailValue.length() > 80) {
                        item.setError("请核对物料编码和批次");
                        return;
                    }
                    query.put("KisMaterialCode", itemValue);
                    if (!detailValue.isEmpty()) {
                        query.put("LotNo", detailValue);
                    }
                } else {
                    int product = Integer.parseInt(itemValue);
                    int process = Integer.parseInt(detailValue);
                    if (product <= 0 || process <= 0) {
                        detail.setError("产品和工序必须是正整数 ID");
                        return;
                    }
                    query.put("Product_ID", product);
                    query.put("Process_ID", process);
                }
                String key = pendingCaptureKey(mode);
                String pending = query.toString();
                if (!getPreferences(MODE_PRIVATE).edit().putString(key, pending).commit()) {
                    ToastUtil.showFailureLong("未能保存请求编号，暂未发送");
                    return;
                }
                form.dismiss();
                submitCapture(mode, key, pending);
            } catch (NumberFormatException e) {
                detail.setError("请核对产品和工序 ID");
            } catch (org.json.JSONException e) {
                ToastUtil.showFailureLong("任务信息不完整，请刷新后重扫");
            }
        }));
        form.show();
    }

    private EditText captureField(LinearLayout fields, String hint, int inputType) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setSingleLine(true);
        field.setInputType(inputType);
        fields.addView(field, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        return field;
    }

    private void submitCapture(String mode, String key, String pending) {
        String token = UserSingleton.get().getHangzhouStocktakeToken();
        if (taskRequestRunning || TextUtils.isEmpty(token)) {
            if (TextUtils.isEmpty(token)) {
                ToastUtil.showFailureLong("请重新登录 EOS 后核对上次暂存");
            }
            return;
        }
        taskRequestRunning = true;
        String action = "LINE".equals(mode) ? "LineSave" : "WipSave";
        new AsyncTask<Void, Void, WsResult>() {
            @Override
            protected WsResult doInBackground(Void... params) {
                return WebServiceUtil.callHangzhouStocktake(action, token, pending);
            }

            @Override
            protected void onPostExecute(WsResult reply) {
                taskRequestRunning = false;
                boolean confirmed = reply.getResult() && reply.getID() != null && reply.getID() > 0;
                if (confirmed || "CaptureNotWritten".equals(reply.getInfo())) {
                    // 即便 Activity 已离开，也应收掉已确认的原请求，不影响其他账号或后续请求。
                    android.content.SharedPreferences prefs = getPreferences(MODE_PRIVATE);
                    if (pending.equals(prefs.getString(key, ""))) {
                        prefs.edit().remove(key).apply();
                    }
                }
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                if (confirmed) {
                    ToastUtil.showSuccessShort("已暂存，待核对。编号：" + reply.getID());
                } else if ("CaptureNotWritten".equals(reply.getInfo())) {
                    ToastUtil.showFailureLong(reply.getErrorInfo());
                } else {
                    ToastUtil.showFailureLong(reply.getErrorInfo() + "。已保留原请求，可从本入口核对重试。");
                }
            }
        }.execute();
    }

    private int loadPilotWarehouse() throws Exception {
        JSONObject query = new JSONObject();
        query.put("Bu_ID", STOCKTAKE_BU_ID);
        query.put("Ac_Type", STOCKTAKE_AC_TYPE);
        JSONObject response = readTaskReply(WebServiceUtil.op_CheckInventory_ProductWarehousesV3_New(query.toString()));
        JSONArray warehouses = response.optJSONArray("Warehouses");
        if (warehouses != null && warehouses.length() == 1) {
            JSONObject option = warehouses.getJSONObject(0);
            int id = option.getInt("Warehouse_ID");
            if (id > 0 && option.optInt("Bu_ID") == STOCKTAKE_BU_ID
                    && option.optInt("Ac_Type") == STOCKTAKE_AC_TYPE) {
                return id;
            }
        }
        throw new IllegalStateException("请确认杭州试点只配置一个有效零件仓和账本");
    }

    private JSONObject readTaskReply(WsResult reply) throws Exception {
        if (reply == null) {
            throw new IllegalStateException("杭州盘点服务未返回结果");
        }
        if (!reply.getResult()) {
            throw new IllegalStateException(reply.getErrorInfo());
        }
        return new JSONObject(reply.getInfo());
    }

    private void showMyTasks(JSONObject result, int page, String mode) {
        JSONArray tasks = result.optJSONArray("Tasks");
        if (tasks == null) {
            ToastUtil.showFailureLong("服务未返回任务列表");
            return;
        }
        String[] rows = new String[tasks.length()];
        for (int i = 0; i < tasks.length(); i++) {
            JSONObject task = tasks.optJSONObject(i);
            if (task != null) {
                rows[i] = task.optString("Area") + "  ›\n"
                        + task.optString("PlanName", task.optString("Plan_ID")) + " · "
                        + ("REVIEW".equals(task.optString("Role")) ? "复核" : "初盘")
                        + ("INITIAL_PENDING".equals(task.optString("PolicyCode")) ? " · 初盘未完成" : " · 待扫区域");
            }
        }
        String title = "我的任务";
        if ("LINE".equals(mode)) {
            title = "车间线边仓";
        } else if ("WIP".equals(mode)) {
            title = "在制品";
        }
        AlertDialog.Builder dialog = new AlertDialog.Builder(this)
                .setTitle(title + " · 第 " + page + " 页")
                .setNegativeButton(page > 1 ? "上一页" : "关闭", (window, which) -> {
                    if (page > 1) {
                        requestTaskOperation(page - 1, mode, null, null);
                    }
                });
        if (rows.length == 0) {
            dialog.setMessage("目前没有待办任务");
        } else {
            dialog.setItems(rows, (window, which) -> {
                taskForScan = tasks.optJSONObject(which);
                if (taskForScan != null) {
                    taskModeForScan = mode;
                    new IntentIntegrator(this).setCaptureActivity(CustomScannerActivity.class).initiateScan();
                }
            });
        }
        if (result.optBoolean("HasMore")) {
            dialog.setPositiveButton("下一页", (window, which) -> requestTaskOperation(page + 1, mode, null, null));
        }
        dialog.show();
    }

    private int dip(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }
}
