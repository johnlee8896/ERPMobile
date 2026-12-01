package com.chinashb.www.mobileerp.warehouse;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.RequiresApi;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.chinashb.www.mobileerp.BaseActivity;
import com.chinashb.www.mobileerp.R;
import com.chinashb.www.mobileerp.basicobject.UserInfoEntity;
import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.bean.FrozenIssueBatchInfoBean;
import com.chinashb.www.mobileerp.commonactivity.CustomScannerActivity;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.IntentConstant;
import com.chinashb.www.mobileerp.utils.JsonUtil;
import com.chinashb.www.mobileerp.utils.OnViewClickListener;
import com.chinashb.www.mobileerp.utils.TextWatcherImpl;
import com.chinashb.www.mobileerp.utils.ToastUtil;
import com.chinashb.www.mobileerp.widget.CommProgressDialog;
import com.chinashb.www.mobileerp.widget.CommonSelectInputDialog;
import com.chinashb.www.mobileerp.widget.CustomRecyclerView;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.util.ArrayList;
import java.util.List;

/**
 * codex by john 2026-11-21 - 冻结小箱批量投料授权
 */
public class FreezeFeedActivity extends BaseActivity {
    private static final int MAX_SCAN_COUNT = 10;

    private Button allowModeButton;
    private Button cancelModeButton;
    private Button scanSmallLabelButton;
    private Button addRemarkButton;
    private Button submitButton;
    private EditText inputEditText;
    private TextView userInfoTextView;
    private TextView countTextView;
    private TextView emptyTextView;
    private TextView remarkTextView;
    private CustomRecyclerView codeListRecyclerView;

    private final List<String> scanCodeList = new ArrayList<>();
    private ScanCodeAdapter adapter;
    private CommProgressDialog progressDialog;
    private CommonSelectInputDialog remarkDialog;
    private String remark = "";
    private long mwId;
    private boolean allowMode = true;
    private boolean submitting;

    private final OnViewClickListener onViewClickListener = new OnViewClickListener() {
        @Override
        public <T> void onClickAction(View v, String tag, T t) {
            if (t != null) {
                remark = String.valueOf(t);
                remarkTextView.setText(remark);
            }
            if (remarkDialog != null && remarkDialog.isShowing()) {
                remarkDialog.dismiss();
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_freeze_feed_layout);

        allowModeButton = findViewById(R.id.btn_freeze_allow_mode);
        cancelModeButton = findViewById(R.id.btn_freeze_cancel_mode);
        scanSmallLabelButton = findViewById(R.id.btn_freeze_scan_small_label);
        addRemarkButton = findViewById(R.id.btn_freeze_add_remark);
        submitButton = findViewById(R.id.btn_freeze_submit);
        inputEditText = findViewById(R.id.freeze_feed_input_EditText);
        userInfoTextView = findViewById(R.id.freeze_feed_user_info_TextView);
        countTextView = findViewById(R.id.freeze_feed_count_TextView);
        emptyTextView = findViewById(R.id.freeze_feed_empty_TextView);
        remarkTextView = findViewById(R.id.freeze_feed_remark_TextView);
        codeListRecyclerView = findViewById(R.id.freeze_feed_code_list);

        mwId = getIntent().getLongExtra("MW_ID",
                getIntent().getLongExtra(IntentConstant.Intent_Extra_backup_mpiwc_id, 0L));

        adapter = new ScanCodeAdapter(scanCodeList, this::removeScanCode);
        codeListRecyclerView.setAdapter(adapter);

        bindUserInfo();
        applyMode(true);
        updateListState();

        allowModeButton.setOnClickListener(v -> switchMode(true));
        cancelModeButton.setOnClickListener(v -> switchMode(false));

        scanSmallLabelButton.setOnClickListener(v -> {
            if (submitting) {
                return;
            }
            new IntentIntegrator(FreezeFeedActivity.this)
                    .setCaptureActivity(CustomScannerActivity.class)
                    .initiateScan();
        });

        addRemarkButton.setOnClickListener(v -> {
            if (submitting) {
                return;
            }
            if (remarkDialog == null) {
                remarkDialog = new CommonSelectInputDialog(FreezeFeedActivity.this);
            }
            remarkDialog.show();
            remarkDialog.setInputOnly(true);
            remarkDialog.setOnViewClickListener(onViewClickListener);
        });

        submitButton.setOnClickListener(v -> submitBatch());

        inputEditText.addTextChangedListener(new TextWatcherImpl() {
            @Override
            protected void onTextChangedSafe(CharSequence text) {
                if (!submitting && text != null && text.toString().contains("/")) {
                    processScanResult(text.toString());
                }
            }
        });
    }

    private void bindUserInfo() {
        UserInfoEntity userInfo = UserSingleton.get().getUserInfo();
        String buName = userInfo == null ? "" : String.valueOf(userInfo.getBu_Name());
        int buId = userInfo == null ? 0 : userInfo.getBu_ID();
        userInfoTextView.setText("BU:" + buId + " " + buName
                + "  操作人:" + UserSingleton.get().getHRName());
    }

    private void applyMode(boolean allow) {
        allowMode = allow;
        allowModeButton.setSelected(allow);
        cancelModeButton.setSelected(!allow);
        allowModeButton.setTextColor(allow ? Color.rgb(0, 102, 204) : Color.DKGRAY);
        cancelModeButton.setTextColor(allow ? Color.DKGRAY : Color.rgb(0, 102, 204));
    }

    private void switchMode(boolean allow) {
        if (submitting || allowMode == allow) {
            return;
        }
        if (scanCodeList.isEmpty()) {
            applyMode(allow);
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("切换操作")
                .setMessage("切换操作将清空当前已扫描标签，是否继续？")
                .setPositiveButton("确定", (dialog, which) -> {
                    scanCodeList.clear();
                    adapter.notifyDataSetChanged();
                    updateListState();
                    applyMode(allow);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null && result.getContents() != null) {
            processScanResult(result.getContents());
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    private void processScanResult(String result) {
        if (submitting) {
            return;
        }
        String code = result == null ? "" : result.trim();
        inputEditText.setText("");
        String upperCode = code.toUpperCase();
        if (!upperCode.startsWith("VE/") && !upperCode.startsWith("V9/")) {
            if (!TextUtils.isEmpty(code)) {
                ToastUtil.showToastShort("请扫小包装标签");
            }
            return;
        }

        for (String existCode : scanCodeList) {
            if (existCode.equalsIgnoreCase(code)) {
                ToastUtil.showToastShort("该标签已存在");
                inputEditText.setText("");
                return;
            }
        }
        if (scanCodeList.size() >= MAX_SCAN_COUNT) {
            ToastUtil.showToastShort("最多扫描10个小标签");
            inputEditText.setText("");
            return;
        }

        scanCodeList.add(code);
        adapter.notifyItemInserted(scanCodeList.size() - 1);
        updateListState();
        inputEditText.setText("");
        ToastUtil.showToastShort("扫描成功");
    }

    private void removeScanCode(int position) {
        if (submitting || position < 0 || position >= scanCodeList.size()) {
            return;
        }
        scanCodeList.remove(position);
        adapter.notifyItemRemoved(position);
        adapter.notifyItemRangeChanged(position, scanCodeList.size() - position);
        updateListState();
    }

    private void updateListState() {
        countTextView.setText("已扫描 " + scanCodeList.size() + "/" + MAX_SCAN_COUNT);
        boolean empty = scanCodeList.isEmpty();
        emptyTextView.setVisibility(empty ? View.VISIBLE : View.GONE);
        codeListRecyclerView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void submitBatch() {
        if (submitting) {
            return;
        }
        if (scanCodeList.isEmpty()) {
            ToastUtil.showToastShort("请先扫描小标签");
            return;
        }
        if (remark.length() > 500) {
            ToastUtil.showToastShort("备注不能超过500字");
            return;
        }
        new SubmitFrozenIssueTask().execute(JsonUtil.objectToJson(scanCodeList));
    }

    private void setSubmitting(boolean value) {
        submitting = value;
        scanSmallLabelButton.setEnabled(!value);
        addRemarkButton.setEnabled(!value);
        submitButton.setEnabled(!value);
        inputEditText.setEnabled(!value);
        allowModeButton.setEnabled(!value);
        cancelModeButton.setEnabled(!value);
        adapter.setDeletable(!value);
    }

    private void showProgress() {
        if (progressDialog == null) {
            progressDialog = new CommProgressDialog.Builder(this)
                    .setTitle("正在提交")
                    .setCancelable(false)
                    .setTouchOutsideCancel(false)
                    .create();
        }
        progressDialog.show();
    }

    private void dismissProgress() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.dismiss();
        }
    }

    private int getCurrentBuId() {
        UserInfoEntity userInfo = UserSingleton.get().getUserInfo();
        return userInfo == null ? 0 : userInfo.getBu_ID();
    }

    private String parseResultMessage(WsResult result) {
        if (result == null) {
            return "网络请求失败，请稍后检查记录后再试";
        }
        String info = result.getInfo();
        if (!TextUtils.isEmpty(info) && info.startsWith("{")) {
            try {
                FrozenIssueBatchInfoBean batchInfo =
                        JsonUtil.parseJsonToObject(info, FrozenIssueBatchInfoBean.class);
                if (batchInfo != null && !TextUtils.isEmpty(batchInfo.getMessage())) {
                    return batchInfo.getMessage();
                }
            } catch (Exception ignored) {
                // 返回内容不是批量结果时继续使用外层提示。
            }
        }
        if (!TextUtils.isEmpty(result.getErrorInfo())) {
            return result.getErrorInfo();
        }
        return result.getResult() ? "操作成功" : "操作失败";
    }

    private class SubmitFrozenIssueTask extends AsyncTask<String, Void, WsResult> {
        @Override
        protected WsResult doInBackground(String... params) {
            String scanCodesJson = params != null && params.length > 0 ? params[0] : "[]";
            return WebServiceUtil.op_MW_Frozen_Small_Box_Issue_Allow_Batch(
                    getCurrentBuId(),
                    mwId,
                    UserSingleton.get().getHRID(),
                    scanCodesJson,
                    allowMode ? "Allow" : "Cancel",
                    remark);
        }

        @Override
        protected void onPreExecute() {
            setSubmitting(true);
            showProgress();
        }

        @Override
        protected void onPostExecute(WsResult result) {
            dismissProgress();
            setSubmitting(false);
            String message = parseResultMessage(result);
            ToastUtil.showToastLong(message);

            if (result != null && result.getResult()) {
                scanCodeList.clear();
                adapter.notifyDataSetChanged();
                inputEditText.setText("");
                updateListState();
            }
        }

        @Override
        protected void onCancelled() {
            dismissProgress();
            setSubmitting(false);
        }
    }

    private static class ScanCodeAdapter extends RecyclerView.Adapter<ScanCodeAdapter.ViewHolder> {
        interface OnDeleteClickListener {
            void onDelete(int position);
        }

        private final List<String> data;
        private final OnDeleteClickListener listener;
        private boolean deletable = true;

        ScanCodeAdapter(List<String> data, OnDeleteClickListener listener) {
            this.data = data;
            this.listener = listener;
        }

        void setDeletable(boolean deletable) {
            this.deletable = deletable;
            notifyDataSetChanged();
        }

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_freeze_feed_scan_code, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            holder.codeTextView.setText((position + 1) + ". " + data.get(position));
            holder.deleteButton.setEnabled(deletable);
            holder.deleteButton.setVisibility(deletable ? View.VISIBLE : View.GONE);
            holder.deleteButton.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDelete(holder.getAdapterPosition());
                }
            });
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            final TextView codeTextView;
            final Button deleteButton;

            ViewHolder(View itemView) {
                super(itemView);
                codeTextView = itemView.findViewById(R.id.freeze_feed_code_TextView);
                deleteButton = itemView.findViewById(R.id.btn_freeze_feed_delete);
            }
        }
    }

    @Override
    protected void onResume() {
        if (getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }
        super.onResume();
    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN)
    @Override
    protected void onDestroy() {
        dismissProgress();
        super.onDestroy();
    }
}
