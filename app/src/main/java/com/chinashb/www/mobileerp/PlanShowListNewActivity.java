package com.chinashb.www.mobileerp;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import com.chinashb.www.mobileerp.adapter.PlanManageRowAdapter;
import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.bean.PlanGroupBean;
import com.chinashb.www.mobileerp.bean.PlanLineBean;
import com.chinashb.www.mobileerp.bean.PlanManageRowBean;
import com.chinashb.www.mobileerp.funs.OnItemClickListener;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.plan.PlanCredentialSession;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.OnViewClickListener;
import com.chinashb.www.mobileerp.utils.ToastUtil;
import com.chinashb.www.mobileerp.utils.UnitFormatUtil;
import com.chinashb.www.mobileerp.widget.CustomRecyclerView;
import com.chinashb.www.mobileerp.widget.TimePickerManager;
import com.chinashb.www.mobileerp.widget.TitleLayoutManagerView;
import com.google.gson.reflect.TypeToken;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.Serializable;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * codex by john 2026-11-28 - 新版生产计划列表
 */
public class PlanShowListNewActivity extends BaseActivity implements OnViewClickListener {

    @BindView(R.id.plan_show_list_work_center_select_textView)
    TextView workLineSelectTextView;
    @BindView(R.id.plan_show_list_time_select_start_textView)
    TextView startTimeTextView;
    @BindView(R.id.plan_show_list_time_select_end_textView)
    TextView endTimeTextView;
    @BindView(R.id.plan_main_recyclerView)
    CustomRecyclerView recyclerView;
    @BindView(R.id.plan_show_list_title_managerView)
    TitleLayoutManagerView titleManagerView;

    private String planKind = "Part";
    private PlanGroupBean group;
    private List<PlanLineBean> lines = new ArrayList<>();
    private long selectedWcId;
    private String startDate;
    private String endDate;
    private long nextCursor;
    private boolean loading;
    private final List<PlanManageRowBean> rows = new ArrayList<>();
    private PlanManageRowAdapter adapter;
    private TimePickerManager timePickerManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan_show_list_layout);
        ButterKnife.bind(this);

        if (!PlanCredentialSession.hasCredential()) {
            ToastUtil.showToastShort("计划凭据已失效，请重新进入");
            finish();
            return;
        }

        planKind = getIntent().getStringExtra("plan_kind");
        if (!"Product".equals(planKind)) {
            planKind = "Part";
        }
        group = (PlanGroupBean) getIntent().getSerializableExtra("plan_group");
        Serializable lineExtra = getIntent().getSerializableExtra("plan_lines");
        if (lineExtra instanceof List) {
            lines = (List<PlanLineBean>) lineExtra;
        }
        if (group == null) {
            finish();
            return;
        }

        titleManagerView.setTitle("新版计划 - " + group.getListName());
        startDate = UnitFormatUtil.formatTimeToDay(System.currentTimeMillis());
        endDate = startDate;
        startTimeTextView.setText(startDate);
        endTimeTextView.setText(endDate);

        timePickerManager = new TimePickerManager(this);
        adapter = new PlanManageRowAdapter(rows);
        adapter.setOnItemClickListener(this::onRowClick);
        recyclerView.setAdapter(adapter);

        workLineSelectTextView.setOnClickListener(v -> showWorkLineDialog());
        startTimeTextView.setOnClickListener(v -> showTimePickerDialog(TimePickerManager.PICK_TYPE_START));
        endTimeTextView.setOnClickListener(v -> showTimePickerDialog(TimePickerManager.PICK_TYPE_END));

        RecyclerView.LayoutManager layoutManager = recyclerView.getLayoutManager();
        if (layoutManager instanceof LinearLayoutManager) {
            final LinearLayoutManager linearLayoutManager = (LinearLayoutManager) layoutManager;
            recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
                @Override
                public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                    if (!loading && nextCursor != 0
                            && linearLayoutManager.findLastVisibleItemPosition()
                            >= adapter.getItemCount() - 2) {
                        loadRows(nextCursor);
                    }
                }
            });
        }
        loadRows(0);
    }

    private void showWorkLineDialog() {
        final List<PlanLineBean> options = new ArrayList<>();
        options.add(null);
        if (lines != null) {
            options.addAll(lines);
        }
        String[] names = new String[options.size()];
        names[0] = "全部产线";
        for (int i = 1; i < options.size(); i++) {
            names[i] = options.get(i).getWcName();
        }
        new AlertDialog.Builder(this)
                .setTitle("选择产线")
                .setItems(names, (dialog, which) -> {
                    selectedWcId = options.get(which) == null ? 0 : options.get(which).getWcId();
                    workLineSelectTextView.setText(which == 0 ? "全部产线" : names[which]);
                    loadRows(0);
                })
                .show();
    }

    private void showTimePickerDialog(String pickType) {
        timePickerManager
                .setOnViewClickListener(this)
                .showDialog(pickType);
    }

    @Override
    public <T> void onClickAction(View v, String tag, T date) {
        if (tag.equals(TimePickerManager.PICK_TYPE_START)) {
            startDate = getText((Date) date);
            startTimeTextView.setText(startDate);
            loadRows(0);
        } else if (tag.equals(TimePickerManager.PICK_TYPE_END)) {
            endDate = getText((Date) date);
            endTimeTextView.setText(endDate);
            loadRows(0);
        }
    }

    private String getText(Date date) {
        return UnitFormatUtil.sdf_YMD.format(date);
    }

    private void loadRows(long cursor) {
        if (loading) {
            return;
        }
        loading = true;
        new ListAsyncTask(cursor).execute();
    }

    private void onRowClick(View view, int position) {
        PlanManageRowBean row = rows.get(position);
        Intent intent = new Intent(this, PlanItemDetailNewActivity.class);
        intent.putExtra("plan_kind", planKind);
        intent.putExtra("MPIWC_ID", row.getMpiwcId());
        intent.putExtra("wc_name", row.getWcName());
        startActivity(intent);
    }

    private class ListAsyncTask extends AsyncTask<Void, Void, ListPlanResult> {
        private final long cursor;

        ListAsyncTask(long cursor) {
            this.cursor = cursor;
        }

        @Override
        protected ListPlanResult doInBackground(Void... voids) {
            try {
                JSONObject json = new JSONObject();
                json.put("Action", "List");
                json.put("PlanKind", planKind);
                json.put("Bu_ID", UserSingleton.get().getUserInfo() == null
                        ? 0 : UserSingleton.get().getUserInfo().getBu_ID());
                json.put("LID", group.getLid());
                json.put("WC_ID", selectedWcId);
                json.put("DateFrom", startDate);
                json.put("DateTo", endDate);
                json.put("Cursor", cursor);

                WsResult result = WebServiceUtil.opAndroidPlanManageQuery(
                        PlanCredentialSession.getEncryptedHrName(),
                        PlanCredentialSession.getEncryptedPw(),
                        json.toString());
                if (result == null || !result.getResult()) {
                    return ListPlanResult.failure(result == null
                            ? "网络请求失败" : result.getErrorInfo());
                }
                JSONObject root = new JSONObject(result.getInfo());
                JSONArray rowsJson = root.optJSONArray("Rows");
                if (rowsJson == null) {
                    return ListPlanResult.success(new ArrayList<PlanManageRowBean>(),
                            root.optLong("NextCursor", 0));
                }
                Type type = new TypeToken<List<PlanManageRowBean>>() {
                }.getType();
                List<PlanManageRowBean> newRows =
                        new com.google.gson.Gson().fromJson(rowsJson.toString(), type);
                long next = root.optLong("NextCursor", 0);
                return ListPlanResult.success(newRows == null
                        ? new ArrayList<PlanManageRowBean>() : newRows, next);
            } catch (Exception e) {
                return ListPlanResult.failure("计划列表解析失败：" + e.getMessage());
            }
        }

        @Override
        protected void onPostExecute(ListPlanResult result) {
            loading = false;
            if (result == null || !result.success) {
                ToastUtil.showToastShort(result == null ? "加载失败" : result.message);
                return;
            }
            if (cursor == 0) {
                rows.clear();
            }
            rows.addAll(result.rows);
            nextCursor = result.nextCursor;
            adapter.setData(rows);
            if (rows.isEmpty()) {
                ToastUtil.showToastShort("没有查询到计划");
            }
        }
    }

    private static class ListPlanResult {
        final boolean success;
        final String message;
        final List<PlanManageRowBean> rows;
        final long nextCursor;

        ListPlanResult(boolean success, String message,
                       List<PlanManageRowBean> rows, long nextCursor) {
            this.success = success;
            this.message = message;
            this.rows = rows;
            this.nextCursor = nextCursor;
        }

        static ListPlanResult success(List<PlanManageRowBean> rows, long nextCursor) {
            return new ListPlanResult(true, "", rows, nextCursor);
        }

        static ListPlanResult failure(String message) {
            return new ListPlanResult(false, message,
                    new ArrayList<PlanManageRowBean>(), 0);
        }
    }
}
