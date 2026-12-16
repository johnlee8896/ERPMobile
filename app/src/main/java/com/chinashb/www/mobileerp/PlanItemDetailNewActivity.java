package com.chinashb.www.mobileerp;

import android.app.AlertDialog;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.plan.PlanCredentialSession;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.ToastUtil;
import com.chinashb.www.mobileerp.widget.CustomRecyclerView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * codex by john 2026-11-28 - 新版生产计划详情
 */
public class PlanItemDetailNewActivity extends BaseActivity {

    @BindView(R.id.plan_new_detail_summary)
    TextView summaryTextView;
    @BindView(R.id.plan_new_detail_remarks)
    TextView remarksTextView;
    @BindView(R.id.plan_new_edit_remark_button)
    Button editRemarkButton;
    @BindView(R.id.plan_new_material_inventory_button)
    Button materialInventoryButton;
    @BindView(R.id.plan_new_material_list)
    CustomRecyclerView materialList;

    private long mpiwcId;
    private String planKind = "Part";
    private String wcName = "";
    private String stateVersion = "";
    private String mineRemark = "";
    private String inventorySummaryText = "";
    private JSONObject planJson;
    private JSONArray remarksArray;
    private boolean saving;
    private boolean loadingInventory;
    private final List<MaterialRow> materialRows = new ArrayList<>();
    private MaterialAdapter materialAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan_manage_new_detail);
        ButterKnife.bind(this);

        if (!PlanCredentialSession.hasCredential()) {
            ToastUtil.showToastShort("计划凭据已失效，请重新进入");
            finish();
            return;
        }
        mpiwcId = getIntent().getLongExtra("MPIWC_ID", 0);
        planKind = getIntent().getStringExtra("plan_kind");
        if (!"Product".equals(planKind)) {
            planKind = "Part";
        }
        wcName = getIntent().getStringExtra("wc_name");
        if (mpiwcId <= 0) {
            finish();
            return;
        }

        materialAdapter = new MaterialAdapter(materialRows);
        materialList.setAdapter(materialAdapter);
        editRemarkButton.setOnClickListener(v -> showEditRemarkDialog());
        materialInventoryButton.setOnClickListener(v -> loadMaterialInventory());
        loadDetail();
    }

    private void loadDetail() {
        new DetailAsyncTask().execute();
    }

    private class DetailAsyncTask extends AsyncTask<Void, Void, Boolean> {
        private String errorInfo;

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                JSONObject json = new JSONObject();
                json.put("Action", "Detail");
                json.put("PlanKind", planKind);
                json.put("Bu_ID", UserSingleton.get().getUserInfo() == null
                        ? 0 : UserSingleton.get().getUserInfo().getBu_ID());
                json.put("MPIWC_ID", mpiwcId);
                WsResult result = WebServiceUtil.opAndroidPlanManageQuery(
                        PlanCredentialSession.getEncryptedHrName(),
                        PlanCredentialSession.getEncryptedPw(),
                        json.toString());
                if (result == null || !result.getResult()) {
                    errorInfo = result == null ? "网络请求失败" : result.getErrorInfo();
                    return false;
                }
                JSONObject root = new JSONObject(result.getInfo());
                planJson = root.optJSONObject("Plan");
                if (planJson == null) {
                    planJson = root;
                }
                stateVersion = planJson.optString("StateVersion", root.optString("StateVersion", ""));
                remarksArray = root.optJSONArray("Remarks");
                mineRemark = findMineRemark(remarksArray);
                return true;
            } catch (Exception e) {
                errorInfo = "计划详情解析失败：" + e.getMessage();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            if (Boolean.TRUE.equals(success)) {
                updateDetailUi();
            } else {
                ToastUtil.showToastShort(TextUtils.isEmpty(errorInfo) ? "查询失败" : errorInfo);
            }
        }
    }

    private void updateDetailUi() {
        StringBuilder summary = new StringBuilder(buildPlanSummary(planJson));
        if (!TextUtils.isEmpty(inventorySummaryText)) {
            if (summary.length() > 0) {
                summary.append("\n");
            }
            summary.append(inventorySummaryText);
        }
        summaryTextView.setText(summary.toString());
        remarksTextView.setText(buildRemarksText(remarksArray));
        editRemarkButton.setEnabled(!saving
                && planJson.optBoolean("CanEditRemark", true));
    }

    private String buildPlanSummary(JSONObject plan) {
        if (plan == null) {
            return "计划信息为空";
        }
        StringBuilder text = new StringBuilder();
        appendLine(text, "MPIWC_ID", plan.optString("MPIWC_ID", String.valueOf(mpiwcId)));
        appendLine(text, "产线", firstNonEmpty(wcName, plan.optString("WC_Name")));
        appendLine(text, "日期", plan.optString("MPI_Date"));
        int shift = plan.optInt("Shift_No", 0);
        if (shift > 0) {
            appendLine(text, "班次", shift == 1 ? "白班" : "晚班");
        }
        appendLine(text, "型号", firstNonEmpty(
                plan.optString("ModelCode"), plan.optString("ModelName")));
        appendLine(text, "版本", plan.optString("ModelVersion"));
        appendLine(text, "数量", formatQty(plan.optString("Qty")));
        appendLine(text, "状态", plan.optString("PlanStatus"));
        appendLine(text, "返工", plan.optBoolean("IsRework", false) ? "是" : "否");
        appendLine(text, "金蝶单号", plan.optString("KisBillNo"));
        appendLine(text, "PS_ID", plan.optString("PS_ID"));
        appendLine(text, "Product_ID", plan.optString("Product_ID"));
        appendLine(text, "Item_ID", plan.optString("Item_ID"));
        appendLine(text, "IV_ID", plan.optString("IV_ID"));
        appendLine(text, "CanEditPlan", String.valueOf(plan.optBoolean("CanEditPlan", false)));
        appendLine(text, "CanEditRework", String.valueOf(plan.optBoolean("CanEditRework", false)));
        appendLine(text, "CanPushKis", String.valueOf(plan.optBoolean("CanPushKis", false)));
        appendLine(text, "CanDeleteKis", String.valueOf(plan.optBoolean("CanDeleteKis", false)));
        return text.toString();
    }

    private String buildRemarksText(JSONArray remarks) {
        if (remarks == null || remarks.length() == 0) {
            return "暂无备注";
        }
        StringBuilder text = new StringBuilder("历史备注：");
        for (int i = 0; i < remarks.length(); i++) {
            JSONObject item = remarks.optJSONObject(i);
            if (item == null) {
                continue;
            }
            text.append("\n")
                    .append(item.optString("HR_Name", "-"))
                    .append("  ")
                    .append(item.optString("Remark", "-"))
                    .append("  时间:")
                    .append(item.optString("Last_Edit_Time", "-"));
            if (item.optBoolean("Mine", false)) {
                text.append("  [本人]");
            }
        }
        return text.toString();
    }

    private String findMineRemark(JSONArray remarks) {
        if (remarks != null) {
            for (int i = 0; i < remarks.length(); i++) {
                JSONObject item = remarks.optJSONObject(i);
                if (item != null && item.optBoolean("Mine", false)) {
                    return item.optString("Remark", "");
                }
            }
        }
        return "";
    }

    private void showEditRemarkDialog() {
        final EditText input = new EditText(this);
        input.setText(mineRemark);
        input.setHint("本人备注，最多500字");
        new AlertDialog.Builder(this)
                .setTitle("编辑本人备注")
                .setView(input)
                .setPositiveButton("保存", (dialog, which) -> {
                    String remark = input.getText().toString().trim();
                    if (remark.length() > 500) {
                        ToastUtil.showToastShort("备注不能超过500字");
                        return;
                    }
                    saveRemark(remark);
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void saveRemark(String remark) {
        if (saving) {
            return;
        }
        saving = true;
        editRemarkButton.setEnabled(false);
        new SaveRemarkAsyncTask(remark).execute();
    }

    private class SaveRemarkAsyncTask extends AsyncTask<Void, Void, Boolean> {
        private final String remark;
        private String errorInfo;

        SaveRemarkAsyncTask(String remark) {
            this.remark = remark;
        }

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                JSONObject json = new JSONObject();
                json.put("Action", "SaveRemark");
                json.put("PlanKind", planKind);
                json.put("Bu_ID", UserSingleton.get().getUserInfo() == null
                        ? 0 : UserSingleton.get().getUserInfo().getBu_ID());
                json.put("MPIWC_ID", mpiwcId);
                json.put("StateVersion", stateVersion);
                json.put("Remark", remark);
                WsResult result = WebServiceUtil.opAndroidPlanManageAction(
                        PlanCredentialSession.getEncryptedHrName(),
                        PlanCredentialSession.getEncryptedPw(),
                        json.toString());
                if (result == null || !result.getResult()) {
                    errorInfo = result == null ? "网络请求失败" : result.getErrorInfo();
                    return false;
                }
                JSONObject root = new JSONObject(result.getInfo());
                planJson = root.optJSONObject("Plan");
                if (planJson == null) {
                    planJson = root;
                }
                stateVersion = planJson.optString("StateVersion", stateVersion);
                remarksArray = root.optJSONArray("Remarks");
                mineRemark = findMineRemark(remarksArray);
                return true;
            } catch (Exception e) {
                errorInfo = e.getMessage();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            saving = false;
            editRemarkButton.setEnabled(true);
            if (Boolean.TRUE.equals(success)) {
                updateDetailUi();
                ToastUtil.showToastShort("备注保存成功");
            } else {
                ToastUtil.showToastShort(TextUtils.isEmpty(errorInfo)
                        ? "备注保存失败" : errorInfo);
                loadDetail();
            }
        }
    }

    private void loadMaterialInventory() {
        if (loadingInventory) {
            return;
        }
        loadingInventory = true;
        materialInventoryButton.setEnabled(false);
        new MaterialInventoryAsyncTask().execute();
    }

    private class MaterialInventoryAsyncTask extends AsyncTask<Void, Void, Boolean> {
        private String errorInfo;

        @Override
        protected Boolean doInBackground(Void... voids) {
            try {
                JSONObject json = new JSONObject();
                json.put("Action", "MaterialInventory");
                json.put("PlanKind", planKind);
                json.put("Bu_ID", UserSingleton.get().getUserInfo() == null
                        ? 0 : UserSingleton.get().getUserInfo().getBu_ID());
                json.put("MPIWC_ID", mpiwcId);
                WsResult result = WebServiceUtil.opAndroidPlanManageQuery(
                        PlanCredentialSession.getEncryptedHrName(),
                        PlanCredentialSession.getEncryptedPw(),
                        json.toString());
                if (result == null || !result.getResult()) {
                    errorInfo = result == null ? "网络请求失败" : result.getErrorInfo();
                    return false;
                }
                JSONObject root = new JSONObject(result.getInfo());
                inventorySummaryText = "投料库存\n"
                        + "数据库今日：" + root.optString("Today", "-")
                        + "  数据库明日：" + root.optString("Tomorrow", "-")
                        + "\n车间今日需求：" + root.optString("NeedToday", "-")
                        + "  今日已投：" + root.optString("IssuedToday", "-")
                        + "\n车间明日需求：" + root.optString("NeedTomorrow", "-")
                        + "  明日已投：" + root.optString("IssuedTomorrow", "-")
                        + "\n计算时间：" + root.optString("CalculatedAt", "-");
                JSONArray rows = root.optJSONArray("Rows");
                materialRows.clear();
                if (rows != null) {
                    for (int i = 0; i < rows.length(); i++) {
                        JSONObject item = rows.optJSONObject(i);
                        if (item != null) {
                            materialRows.add(new MaterialRow(item));
                        }
                    }
                }
                return true;
            } catch (Exception e) {
                errorInfo = "投料库存解析失败：" + e.getMessage();
                return false;
            }
        }

        @Override
        protected void onPostExecute(Boolean success) {
            loadingInventory = false;
            materialInventoryButton.setEnabled(true);
            if (Boolean.TRUE.equals(success)) {
                materialAdapter.notifyDataSetChanged();
                updateDetailUi();
                if (materialRows.isEmpty()) {
                    ToastUtil.showToastShort("没有投料库存数据");
                }
            } else {
                ToastUtil.showToastShort(TextUtils.isEmpty(errorInfo)
                        ? "投料库存查询失败" : errorInfo);
            }
        }
    }

    private static class MaterialRow {
        final String code;
        final String name;
        final String unit;
        final String need;
        final String available;
        final String today;
        final String tomorrow;
        final String todayShortage;
        final String tomorrowShortage;

        MaterialRow(JSONObject item) {
            code = item.optString("MaterialCode", String.valueOf(item.optLong("Item_ID", 0)));
            name = item.optString("MaterialName", "");
            unit = item.optString("Unit", "");
            need = formatQty(item.optString("PlanNeedQty"));
            available = formatQty(item.optString("AvailableQty"));
            today = formatQty(item.optString("TodayBalance"));
            tomorrow = formatQty(item.optString("TomorrowBalance"));
            todayShortage = formatQty(item.optString("TodayShortage"));
            tomorrowShortage = formatQty(item.optString("TomorrowShortage"));
        }
    }

    private static class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.Holder> {
        private final List<MaterialRow> data;

        MaterialAdapter(List<MaterialRow> data) {
            this.data = data;
        }

        @Override
        public Holder onCreateViewHolder(ViewGroup parent, int viewType) {
            TextView view = (TextView) LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_1, parent, false);
            return new Holder(view);
        }

        @Override
        public void onBindViewHolder(Holder holder, int position) {
            MaterialRow row = data.get(position);
            StringBuilder text = new StringBuilder();
            text.append(row.code).append("  ").append(row.name).append("\n");
            text.append("需求 ").append(row.need).append(row.unit)
                    .append("  可用 ").append(row.available).append(row.unit).append("\n");
            if (hasValue(row.todayShortage)) {
                text.append("今天缺 ").append(row.todayShortage).append(row.unit).append("  ");
            } else {
                text.append("今天不缺  ");
            }
            if (hasValue(row.tomorrowShortage)) {
                text.append("明天缺 ").append(row.tomorrowShortage).append(row.unit);
            } else {
                text.append("明天不缺");
            }
            holder.text.setText(text.toString());
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class Holder extends RecyclerView.ViewHolder {
            TextView text;

            Holder(View itemView) {
                super(itemView);
                text = (TextView) itemView;
            }
        }
    }

    private static boolean hasValue(String value) {
        if (TextUtils.isEmpty(value)) {
            return false;
        }
        try {
            return new BigDecimal(value).compareTo(BigDecimal.ZERO) > 0;
        } catch (Exception e) {
            return false;
        }
    }

    private static String formatQty(String value) {
        if (TextUtils.isEmpty(value)) {
            return "-";
        }
        try {
            return new BigDecimal(value).stripTrailingZeros().toPlainString();
        } catch (Exception e) {
            return value;
        }
    }

    private void appendLine(StringBuilder builder, String label, String value) {
        if (TextUtils.isEmpty(value) || "-".equals(value)) {
            return;
        }
        builder.append(label).append("：").append(value).append("\n");
    }

    private String firstNonEmpty(String... values) {
        for (String value : values) {
            if (!TextUtils.isEmpty(value)) {
                return value;
            }
        }
        return "";
    }
}
