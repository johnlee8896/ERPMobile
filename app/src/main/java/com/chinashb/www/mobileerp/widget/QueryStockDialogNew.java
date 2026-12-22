package com.chinashb.www.mobileerp.widget;

import android.content.Context;
import android.os.AsyncTask;
import android.support.annotation.NonNull;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Preserves the plan-day issue summary without enabling it in the stock-put flow. */
public final class QueryStockDialogNew extends QueryStockDialog {
    public QueryStockDialogNew(@NonNull Context context) {
        super(context);
    }

    // The caller must provide the existing authenticated request values. This dialog does not cache them at login.
    public void initiateSummary(int itemId, long planId, int buId,
                                String encryptedName, String encryptedPassword) {
        loadInventory(itemId);
        lineUsageTitleTextView.setText("该物料线别投料明细（查询中）");
        lineUsageRecyclerView.setAdapter(new SummaryAdapter(new ArrayList<>()));
        new AsyncTask<Void, Void, List<String>>() {
            private String errorMessage = "投料明细查询失败";

            @Override
            protected List<String> doInBackground(Void... ignored) {
                if (TextUtils.isEmpty(encryptedName) || TextUtils.isEmpty(encryptedPassword)) {
                    errorMessage = "请使用账号密码登录后查看投料明细";
                    return null;
                }
                try {
                    JSONObject request = new JSONObject();
                    request.put("Bu_ID", buId);
                    request.put("MW_ID", planId);
                    request.put("Item_ID", itemId);
                    WsResult response = WebServiceUtil.opAndroidStockPutLineIssueSummary(
                            encryptedName, encryptedPassword, request.toString());
                    if (response == null) {
                        return null;
                    }
                    if (!response.getResult()) {
                        String message = response.getErrorInfo();
                        if (message != null && !message.trim().isEmpty()) {
                            errorMessage = message;
                        }
                        return null;
                    }
                    JSONArray rows = new JSONObject(response.getInfo()).getJSONArray("Rows");
                    List<String> display = new ArrayList<>();
                    for (int index = 0; index < rows.length(); index++) {
                        JSONObject row = rows.getJSONObject(index);
                        display.add(row.getString("LineName") + " " + row.getString("ShiftName")
                                + " 计划数：" + quantityText(row, "PlanQty")
                                + "\n已投料：" + quantityText(row, "IssuedQty")
                                + "   差额：" + quantityText(row, "Difference"));
                    }
                    return display;
                } catch (Exception e) {
                    return null;
                }
            }

            @Override
            protected void onPostExecute(List<String> rows) {
                if (!isShowing()) {
                    return;
                }
                if (rows == null || rows.isEmpty()) {
                    lineUsageTitleTextView.setText(rows == null ? errorMessage : "该物料线别投料明细（暂无数据）");
                    lineUsageRecyclerView.setVisibility(View.GONE);
                    return;
                }
                lineUsageTitleTextView.setText("该物料线别投料明细");
                lineUsageRecyclerView.setAdapter(new SummaryAdapter(rows));
            }
        }.executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR);
    }

    private static String quantityText(JSONObject row, String field) throws JSONException {
        return new BigDecimal(row.getString(field)).stripTrailingZeros().toPlainString();
    }

    private static final class SummaryAdapter extends RecyclerView.Adapter<SummaryAdapter.RowHolder> {
        private final List<String> rows;

        SummaryAdapter(List<String> rows) {
            this.rows = rows;
        }

        @Override
        public RowHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            TextView text = (TextView) LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_1, parent, false);
            text.setSingleLine(false);
            text.setTextColor(0xffa9302b);
            text.setTextSize(14);
            return new RowHolder(text);
        }

        @Override
        public void onBindViewHolder(RowHolder holder, int position) {
            holder.text.setText(rows.get(position));
        }

        @Override
        public int getItemCount() {
            return rows.size();
        }

        private static final class RowHolder extends RecyclerView.ViewHolder {
            private final TextView text;

            RowHolder(TextView text) {
                super(text);
                this.text = text;
            }
        }
    }
}
