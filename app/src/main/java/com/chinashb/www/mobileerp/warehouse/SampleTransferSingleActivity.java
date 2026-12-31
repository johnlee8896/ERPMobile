package com.chinashb.www.mobileerp.warehouse;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.chinashb.www.mobileerp.BaseActivity;
import com.chinashb.www.mobileerp.R;
import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.bean.InnerSelectBuBean;
import com.chinashb.www.mobileerp.commonactivity.CustomScannerActivity;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.IntentConstant;
import com.chinashb.www.mobileerp.utils.TextWatcherImpl;
import com.chinashb.www.mobileerp.utils.ToastUtil;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** 两个独立入口共用扫码页面；账类、数量、待入库状态全部由 SOAP 服务提供。 */
public class SampleTransferSingleActivity extends BaseActivity {
    static final String EXTRA_RECEIPT = "sample_transfer_receipt";
    private boolean receipt;
    private boolean busy;
    private boolean scanLocation;
    private boolean canCommit;
    private int otherBuId;
    private long outSid;
    private String checkedCode;
    private String checkedAccount;
    private String requestId;
    private EditText reference;
    private EditText location;
    private TextView details;
    private Button chooseBu;
    private Button scanReference;
    private Button scanLocationButton;
    private Button query;
    private Button commit;
    private Button retryKis;
    // 只保存本次已过账单中可以安全重试的回传任务。
    private final java.util.ArrayList<Long> retryWorkIds = new java.util.ArrayList<>();
    private String postedSummary;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sample_transfer_single);
        receipt = getIntent().getBooleanExtra(EXTRA_RECEIPT, false);
        TextView title = findViewById(R.id.sample_transfer_title);
        title.setText(receipt ? "样件调拨入" : "样件调拨出");
        reference = findViewById(R.id.sample_transfer_reference);
        location = findViewById(R.id.sample_transfer_location);
        details = findViewById(R.id.sample_transfer_details);
        chooseBu = findViewById(R.id.sample_transfer_choose_bu);
        scanReference = findViewById(R.id.sample_transfer_scan_reference);
        scanLocationButton = findViewById(R.id.sample_transfer_scan_location);
        query = findViewById(R.id.sample_transfer_query);
        commit = findViewById(R.id.sample_transfer_commit);
        retryKis = findViewById(R.id.sample_transfer_retry_kis);
        retryKis.setOnClickListener(view -> retryKis());
        commit.setText(receipt ? "确认入库" : "确认出库");
        if (receipt) {
            reference.setHint("待入库出库单号");
            chooseBu.setVisibility(View.GONE);
        } else {
            location.setVisibility(View.GONE);
            scanLocationButton.setVisibility(View.GONE);
        }
        chooseBu.setOnClickListener(view -> {
            Intent intent = new Intent(this, InnerSaleBuSelectActivity.class);
            int request = IntentConstant.Intent_Request_Code_Part_Allocate_Transfer_to_Bu;
            intent.putExtra(IntentConstant.Intent_Extra_to_inner_company_bu_from, request);
            startActivityForResult(intent, request);
        });
        scanReference.setOnClickListener(view -> startScan(false));
        scanLocationButton.setOnClickListener(view -> startScan(true));
        query.setOnClickListener(view -> runSoap(false));
        commit.setOnClickListener(view -> new AlertDialog.Builder(this)
                .setMessage(receipt ? "确认将这张待入库单入库？" : "确认调拨出库？")
                .setNegativeButton("取消", null)
                .setPositiveButton("确认", (dialog, which) -> runSoap(true))
                .show());
        reference.setOnEditorActionListener((view, id, event) -> {
            if (id == EditorInfo.IME_ACTION_SEARCH || (event != null
                    && event.getKeyCode() == KeyEvent.KEYCODE_ENTER && event.getAction() == KeyEvent.ACTION_DOWN)) {
                runSoap(false);
                return true;
            }
            return false;
        });
        reference.addTextChangedListener(new TextWatcherImpl() {
            @Override
            protected void onTextChangedSafe(CharSequence text) {
                clearPreview();
            }
        });
    }

    private void startScan(boolean locationCode) {
        scanLocation = locationCode;
        new IntentIntegrator(this).setCaptureActivity(CustomScannerActivity.class).initiateScan();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == IntentConstant.Intent_Request_Code_Part_Allocate_Transfer_to_Bu) {
            if (resultCode == IntentConstant.Intent_Request_Code_Part_Allocate_Transfer_to_Bu && data != null) {
                InnerSelectBuBean selected = data.getParcelableExtra(IntentConstant.Intent_Extra_select_bu_bean);
                if (selected != null) {
                    otherBuId = selected.getBuID();
                    chooseBu.setText(selected.getBuName());
                    clearPreview();
                }
            }
            return;
        }
        IntentResult scanned = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (scanned == null || scanned.getContents() == null) {
            return;
        }
        if (scanLocation) {
            location.setText(scanned.getContents());
        } else {
            reference.setText(scanned.getContents());
            runSoap(false);
        }
    }

    private void clearPreview() {
        checkedCode = null;
        checkedAccount = "";
        requestId = null;
        outSid = 0;
        canCommit = false;
        retryWorkIds.clear();
        postedSummary = "";
        retryKis.setVisibility(View.GONE);
        details.setText("");
        commit.setEnabled(false);
    }

    private void setBusy(boolean value) {
        busy = value;
        reference.setEnabled(!value);
        location.setEnabled(!value);
        chooseBu.setEnabled(!value);
        scanReference.setEnabled(!value);
        scanLocationButton.setEnabled(!value);
        query.setEnabled(!value);
        commit.setEnabled(!value && canCommit && checkedCode != null);
        retryKis.setEnabled(!value);
    }

    // 兼容老服务的纯文本回执。正式回执只展示EOS单号和金蝶状态，不把JSON直接显示给仓管。
    private void showPosted(String info) {
        try {
            JSONObject answer = new JSONObject(info);
            postedSummary = answer.optString("Summary");
            JSONArray tasks = answer.optJSONArray("KisTasks");
            boolean needsReview = false;
            if (tasks != null) {
                for (int index = 0; index < tasks.length(); index++) {
                    JSONObject task = tasks.getJSONObject(index);
                    int state = task.optInt("WorkState");
                    long id = task.optLong("WorkID");
                    if (id > 0 && (state == 1 || state == 4)) {
                        retryWorkIds.add(id);
                    } else if (state == 2 || state == 5) {
                        needsReview = true;
                    }
                }
            }
            showKisStatus(needsReview);
        } catch (JSONException e) {
            details.setText(info);
        }
    }

    private void showKisStatus(boolean needsReview) {
        String status = postedSummary;
        if (needsReview) {
            status += "\n部分金蝶回传结果待核对，请勿重做出入库。";
        }
        if (!retryWorkIds.isEmpty()) {
            status += "\n待回传：" + retryWorkIds.size() + " 项";
        }
        details.setText(status);
        retryKis.setVisibility(retryWorkIds.isEmpty() ? View.GONE : View.VISIBLE);
    }

    // 例如EOS已经扣了一个小箱，金蝶失败时只补发送对应任务，绝不再调用Commit。
    private void retryKis() {
        if (busy || retryWorkIds.isEmpty()) {
            return;
        }
        final String token = UserSingleton.get().getHangzhouStocktakeToken();
        if (token == null || token.isEmpty()) {
            ToastUtil.showToastLong("登录状态已失效，请重新登录 EOS。");
            return;
        }
        final int buId = UserSingleton.get().getUserInfo().getBu_ID();
        final long workId = retryWorkIds.get(0);
        setBusy(true);
        new AsyncTask<Void, Void, WsResult>() {
            @Override
            protected WsResult doInBackground(Void... ignored) {
                JSONObject params = new JSONObject();
                try {
                    params.put("BuID", buId);
                    params.put("WorkID", workId);
                } catch (JSONException e) {
                    return null;
                }
                return WebServiceUtil.callSampleTransferSingle(receipt, "RetryKis", token, params.toString());
            }

            @Override
            protected void onPostExecute(WsResult result) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setBusy(false);
                if (result == null) {
                    ToastUtil.showToastLong("未收到金蝶回执，请勿重做出入库。");
                    return;
                }
                try {
                    JSONObject answer = new JSONObject(result.getInfo());
                    String state = answer.optString("KisState");
                    if ("Succeeded".equals(state)) {
                        retryWorkIds.remove(Long.valueOf(workId));
                        postedSummary += "\n已回传金蝶：" + answer.optString("KisBillNo");
                        showKisStatus(false);
                    } else if ("Unknown".equals(state) || "Sending".equals(state)) {
                        retryWorkIds.remove(Long.valueOf(workId));
                        postedSummary += "\n有金蝶回传结果待核对，请勿重做出入库。";
                        showKisStatus(false);
                    } else {
                        ToastUtil.showToastLong(result.getResult() ? "金蝶任务仍待发送。" : result.getErrorInfo());
                    }
                } catch (JSONException e) {
                    ToastUtil.showToastLong(result.getErrorInfo());
                }
            }
        }.execute();
    }

    private void runSoap(boolean save) {
        if (busy) {
            return;
        }
        final String code = reference.getText().toString().trim();
        final String place = location.getText().toString().trim();
        if (code.isEmpty() || (!receipt && otherBuId <= 0)) {
            ToastUtil.showToastLong(receipt ? "请扫待入库出库单号" : "请选择接收车间并扫描标签");
            return;
        }
        if (save && (!canCommit || !code.equals(checkedCode) || (receipt && (outSid <= 0 || place.isEmpty())))) {
            ToastUtil.showToastLong(receipt ? "请先查询待入库单，再扫描接收库位" : "请先查询标签");
            return;
        }
        final String token = UserSingleton.get().getHangzhouStocktakeToken();
        if (token == null || token.isEmpty()) {
            ToastUtil.showToastLong("登录状态已失效，请重新登录 EOS。");
            return;
        }
        if (!save) {
            clearPreview();
        }
        final JSONObject params = new JSONObject();
        try {
            params.put("BuID", UserSingleton.get().getUserInfo().getBu_ID());
            params.put("OtherBuID", otherBuId);
            params.put("Reference", code);
            if (save) {
                params.put("OutSID", outSid);
                params.put("LocationCode", place);
                params.put("AccountType", checkedAccount);
                params.put("RequestID", requestId);
            }
        } catch (JSONException e) {
            ToastUtil.showToastLong("无法准备调拨请求");
            return;
        }
        setBusy(true);
        new AsyncTask<Void, Void, WsResult>() {
            @Override
            protected WsResult doInBackground(Void... ignored) {
                return WebServiceUtil.callSampleTransferSingle(receipt, save ? "Commit" : "Read", token, params.toString());
            }

            @Override
            protected void onPostExecute(WsResult result) {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                setBusy(false);
                if (result == null || !result.getResult()) {
                    ToastUtil.showToastLong(result == null ? "未收到调拨回执" : result.getErrorInfo());
                    return;
                }
                if (save) {
                    clearPreview();
                    reference.setText("");
                    location.setText("");
                    showPosted(result.getInfo());
                    reference.requestFocus();
                    return;
                }
                try {
                    JSONObject answer = new JSONObject(result.getInfo());
                    if (receipt && !"Pending".equals(answer.getString("Status"))) {
                        ToastUtil.showToastLong("该单据不是待入库状态");
                        return;
                    }
                    String summary = answer.getString("Summary");
                    outSid = answer.optLong("OutSID", 0);
                    checkedAccount = answer.getString("AccountType");
                    requestId = java.util.UUID.randomUUID().toString();
                    checkedCode = code;
                    canCommit = answer.optBoolean("CanCommit", false);
                    details.setText(summary);
                    commit.setEnabled(canCommit);
                    if (receipt) {
                        location.requestFocus();
                    }
                } catch (JSONException e) {
                    clearPreview();
                    ToastUtil.showToastLong("调拨回执格式不正确");
                }
            }
        }.execute();
    }
}
