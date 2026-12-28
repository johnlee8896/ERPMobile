package com.chinashb.www.mobileerp.warehouse;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.chinashb.www.mobileerp.BaseActivity;
import com.chinashb.www.mobileerp.basicobject.UserInfoEntity;
import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.commonactivity.CustomScannerActivity;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.UUID;

public class StocktakeFinanceActivity extends BaseActivity {
    // BU名称只控制入口路由，不给权限；认证和公司范围均由专用接口核验。
    public static boolean openForFinance(Activity activity, int accountType) {
        UserInfoEntity user = UserSingleton.get().getUserInfo();
        if (user == null || user.getBu_Name() == null || !user.getBu_Name().contains("财务")) {
            return false;
        }
        Intent intent = new Intent(activity, StocktakeFinanceActivity.class);
        intent.putExtra("Ac_Type", accountType);
        activity.startActivity(intent);
        return true;
    }

    private final Runnable scannerIdle = this::consumeScannerInput;
    private final ArrayList<EditText> quantities = new ArrayList<>();
    private int accountType;
    private int loginHrId;
    private String token = "";
    private boolean busy;
    private String taskBarcode = "";
    private String pendingSave = "";
    private JSONArray lines;
    private JSONObject task;
    private EditText scanner;
    private TextView status;
    private TextView taskTitle;
    private LinearLayout inputs;
    private Button scanButton;
    private Button saveButton;
    private Button loginButton;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        accountType = getIntent().getIntExtra("Ac_Type", 0);
        loginHrId = UserSingleton.get().getHRID();
        if (!UserSingleton.get().hasLogin() || (accountType != 1 && accountType != 2)) {
            finish();
            return;
        }
        token = UserSingleton.get().getFinanceStocktakeToken();
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        TextView title = text("‹  " + (accountType == 1 ? "零件盘点（新）" : "成品盘点（新）") + " · 财务抽盘", 20);
        title.setTextColor(Color.WHITE);
        title.setBackgroundColor(Color.rgb(153, 32, 35));
        title.setOnClickListener(view -> onBackPressed());
        page.addView(title);
        status = text("", 16);
        page.addView(status);
        loginButton = button("验证财务账号", this::showLogin);
        page.addView(loginButton);
        scanner = new EditText(this);
        scanner.setSingleLine(true);
        if (Build.VERSION.SDK_INT >= 21) {
            scanner.setShowSoftInputOnFocus(false);
        }
        scanner.setImeOptions(EditorInfo.IME_ACTION_DONE);
        scanner.setHint("扫描任务码");
        scanner.setOnEditorActionListener((view, action, event) -> {
            if (action == EditorInfo.IME_ACTION_DONE || (event != null && event.getAction() == KeyEvent.ACTION_DOWN
                    && (event.getKeyCode() == KeyEvent.KEYCODE_ENTER || event.getKeyCode() == KeyEvent.KEYCODE_TAB))) {
                consumeScannerInput();
                return true;
            }
            return false;
        });
        scanner.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence value, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence value, int start, int before, int count) {
                scanner.removeCallbacks(scannerIdle);
                if (value.length() > 0) {
                    scanner.postDelayed(scannerIdle, 200L);
                }
            }
            @Override public void afterTextChanged(Editable value) { }
        });
        page.addView(scanner);
        scanButton = button("相机扫码", () -> new IntentIntegrator(this)
                .setCaptureActivity(CustomScannerActivity.class).initiateScan());
        page.addView(scanButton);
        taskTitle = text("", 16);
        page.addView(taskTitle);
        ScrollView scroll = new ScrollView(this);
        inputs = new LinearLayout(this);
        inputs.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(inputs);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        saveButton = button("提交抽盘", this::saveAudit);
        page.addView(saveButton);
        setContentView(page);
        updateControls();
        if (token.isEmpty()) {
            showLogin();
        } else {
            status.setText("扫描任务码");
        }
    }

    private TextView text(String value, int size) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(size);
        int pad = Math.round(12 * getResources().getDisplayMetrics().density);
        view.setPadding(pad, pad / 2, pad, pad / 2);
        return view;
    }

    private Button button(String title, Runnable click) {
        Button button = new Button(this);
        button.setText(title);
        button.setOnClickListener(view -> click.run());
        return button;
    }

    private void showLogin() {
        if (busy) {
            return;
        }
        EditText password = new EditText(this);
        password.setSingleLine(true);
        password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        password.setHint("EOS 登录密码");
        new AlertDialog.Builder(this).setTitle("验证财务账号").setView(password)
                .setPositiveButton("验证", (dialog, which) -> {
                    String secret = password.getText().toString();
                    password.getText().clear();
                    if (!secret.isEmpty()) {
                        new Request("LoginSession", UserSingleton.get().getHRName()).execute(secret);
                    }
                }).setNegativeButton("取消", null).show();
    }

    private void updateControls() {
        boolean ready = !token.isEmpty() && !busy;
        boolean open = task != null;
        loginButton.setVisibility(token.isEmpty() ? View.VISIBLE : View.GONE);
        loginButton.setEnabled(!busy);
        scanner.setVisibility(ready && !open ? View.VISIBLE : View.GONE);
        scanButton.setVisibility(ready && !open ? View.VISIBLE : View.GONE);
        saveButton.setVisibility(open ? View.VISIBLE : View.GONE);
        saveButton.setEnabled(ready && open);
        saveButton.setText(pendingSave.isEmpty() ? "提交抽盘" : "重试本次提交");
        for (EditText input : quantities) {
            input.setEnabled(ready && pendingSave.isEmpty());
        }
        if (ready && !open) {
            scanner.requestFocus();
        }
    }

    private void consumeScannerInput() {
        scanner.removeCallbacks(scannerIdle);
        String barcode = scanner.getText().toString().trim();
        scanner.getText().clear();
        readTask(barcode);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult scan = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (scan == null) {
            super.onActivityResult(requestCode, resultCode, data);
        } else if (scan.getContents() != null) {
            readTask(scan.getContents().trim());
        }
    }

    private JSONObject taskRequest(String barcode) throws JSONException {
        return new JSONObject().put("Ac_Type", accountType).put("TaskBarcode", barcode);
    }

    private void readTask(String barcode) {
        token = UserSingleton.get().getFinanceStocktakeToken();
        if (busy || token.isEmpty() || task != null || barcode.isEmpty()) {
            return;
        }
        try {
            new Request("ReadTask", barcode).execute(taskRequest(barcode).toString());
        } catch (JSONException e) {
            status.setText("任务码参数无效");
        }
    }

    private void displayTask(JSONObject header, JSONArray rows) throws JSONException {
        clearTask();
        task = header;
        lines = rows;
        taskTitle.setText(header.optString("CountSession_Name") + "\n" + header.optString("CI_Name")
                + " · 任务 " + header.optString("TaskNo") + "\n库位：" + header.optString("LocationName"));
        for (int i = 0; i < rows.length(); i++) {
            JSONObject item = rows.getJSONObject(i);
            inputs.addView(text(item.optString("Item_Name") + " " + item.optString("Item_DrawNo")
                    + "\nItem_ID：" + item.optString("Item_ID") + "  批次：" + item.optString("Lot", "")
                    + "\n标签：" + item.optString("ScanCode", ""), 15));
            EditText qty = new EditText(this);
            qty.setSingleLine(true);
            qty.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            qty.setHint("实盘数量");
            inputs.addView(qty);
            quantities.add(qty);
        }
        status.setText("");
    }

    private void saveAudit() {
        token = UserSingleton.get().getFinanceStocktakeToken();
        if (busy || task == null || token.isEmpty()) {
            return;
        }
        try {
            if (pendingSave.isEmpty()) {
                JSONArray counted = new JSONArray();
                for (int i = 0; i < quantities.size(); i++) {
                    EditText input = quantities.get(i);
                    String value = input.getText().toString().trim();
                    if (!value.matches("[0-9]{1,24}(\\.[0-9]{1,4})?")) {
                        input.setError("请输入非负数量，最多四位小数");
                        input.requestFocus();
                        return;
                    }
                    JSONObject line = lines.getJSONObject(i);
                    counted.put(new JSONObject().put("CII_ID", line.getLong("CII_ID"))
                            .put("SourceVersion", line.getLong("SourceVersion"))
                            .put("Qty", new BigDecimal(value).toPlainString()));
                }
                // 网络超时重试提交同一份数量和请求号，不能再记一次。
                pendingSave = taskRequest(taskBarcode)
                        .put("UnitVersion", task.getString("UnitVersion"))
                        .put("Request_ID", UUID.randomUUID().toString()).put("Lines", counted).toString();
            }
            InputMethodManager keyboard = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
            if (keyboard != null) {
                keyboard.hideSoftInputFromWindow(saveButton.getWindowToken(), 0);
            }
            new Request("SaveAudit", "").execute(pendingSave);
        } catch (JSONException e) {
            status.setText("不能准备本次抽盘，请重新扫码");
        }
    }

    private void clearTask() {
        task = null;
        lines = null;
        taskBarcode = "";
        pendingSave = "";
        taskTitle.setText("");
        quantities.clear();
        inputs.removeAllViews();
    }

    private class Request extends AsyncTask<String, Void, WsResult> {
        private final String action;
        private final String context;

        Request(String action, String context) {
            this.action = action;
            this.context = context;
        }

        @Override
        protected void onPreExecute() {
            busy = true;
            if ("LoginSession".equals(action)) {
                status.setText("正在验证财务账号…");
            }
            updateControls();
        }

        @Override
        protected WsResult doInBackground(String... value) {
            if ("LoginSession".equals(action)) {
                return WebServiceUtil.openFinanceStocktakeSession(getApplicationContext(), context, value[0]);
            }
            return WebServiceUtil.callFinanceStocktake(getApplicationContext(), action, token, value[0]);
        }

        @Override
        protected void onPostExecute(WsResult result) {
            if (isFinishing() || (Build.VERSION.SDK_INT >= 17 && isDestroyed())) {
                return;
            }
            busy = false;
            if (!UserSingleton.get().hasLogin() || loginHrId != UserSingleton.get().getHRID()) {
                finish();
                return;
            }
            try {
                if (result == null || !result.getResult()) {
                    String error = result == null ? "服务未响应" : result.getErrorInfo();
                    status.setText(error);
                    if (error != null && error.contains("登录已失效")) {
                        token = "";
                        UserSingleton.get().setFinanceStocktakeToken("");
                        showLogin();
                    } else if ("SaveAudit".equals(action) && error != null
                            && (error.contains("请重新扫") || error.contains("初盘未完成"))) {
                        clearTask();
                    }
                    return;
                }
                JSONObject data = new JSONObject(result.getInfo());
                if ("LoginSession".equals(action)) {
                    if (result.getID() == null || result.getID().longValue() != loginHrId) {
                        status.setText("财务账号与手机当前登录人员不一致");
                        return;
                    }
                    token = data.getString("SessionToken");
                    UserSingleton.get().setFinanceStocktakeToken(token);
                    status.setText(task == null ? "扫描任务码" : "已验证，可重试本次提交");
                } else if ("ReadTask".equals(action)) {
                    displayTask(data.getJSONArray("Task").getJSONObject(0), data.getJSONArray("Lines"));
                    taskBarcode = context;
                } else {
                    int differences = data.getJSONArray("Receipt").getJSONObject(0).getInt("DifferenceCount");
                    clearTask();
                    status.setText(differences == 0 ? "抽盘一致，已记录。请扫下一张"
                            : "与初盘不一致：" + differences + " 条，已登记异常。请扫下一张");
                    status.announceForAccessibility(status.getText());
                }
            } catch (JSONException e) {
                status.setText("财务抽盘回执不完整，请重试");
            } finally {
                updateControls();
            }
        }
    }

    @Override
    public void onBackPressed() {
        if (busy) {
            return;
        }
        if (task == null) {
            super.onBackPressed();
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("退出当前任务")
                .setMessage(pendingSave.isEmpty() ? "未提交的实盘数量不会保留。"
                        : "本次提交的结果尚未确认，建议先重试，避免重复抽盘。")
                .setPositiveButton("退出任务", (dialog, which) -> {
                    clearTask();
                    status.setText("扫描任务码");
                    updateControls();
                }).setNegativeButton("返回", null).show();
    }

    @Override
    protected void onPause() {
        if (scanner != null) {
            scanner.removeCallbacks(scannerIdle);
            scanner.getText().clear();
        }
        super.onPause();
    }
}
