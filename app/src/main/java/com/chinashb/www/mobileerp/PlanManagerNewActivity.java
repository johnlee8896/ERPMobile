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
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chinashb.www.mobileerp.adapter.PlanGroupAdapter;
import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.bean.PlanGroupBean;
import com.chinashb.www.mobileerp.bean.PlanLineBean;
import com.chinashb.www.mobileerp.bean.PlanOptionsBean;
import com.chinashb.www.mobileerp.funs.OnItemClickListener;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.plan.PlanCredentialSession;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.JsonUtil;
import com.chinashb.www.mobileerp.utils.ToastUtil;

import org.json.JSONObject;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

/**
 * codex by john 2026-11-28 - 新版生产计划管理入口
 */
public class PlanManagerNewActivity extends BaseActivity {

    @BindView(R.id.plan_part_product_switch_textView)
    TextView switchTextView;
    @BindView(R.id.plan_main_recyclerView)
    RecyclerView recyclerView;

    private String planKind = "Part";
    private List<PlanGroupBean> groups = new ArrayList<>();
    private List<PlanLineBean> lines = new ArrayList<>();
    private PlanGroupAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_plan_manage_layout);
        ButterKnife.bind(this);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        switchTextView.setText("切换为成品");
        switchTextView.setOnClickListener(v -> {
            if ("Part".equals(planKind)) {
                planKind = "Product";
                switchTextView.setText("切换为部件");
            } else {
                planKind = "Part";
                switchTextView.setText("切换为成品");
            }
            if (PlanCredentialSession.hasCredential()) {
                loadOptions();
            }
        });

        if (PlanCredentialSession.hasCredential()) {
            loadOptions();
        } else {
            showCredentialDialog();
        }
    }

    private void showCredentialDialog() {
        final EditText nameEdit = new EditText(this);
        nameEdit.setText(UserSingleton.get().getHRName());
        nameEdit.setHint("HR_Name");
        final EditText pwEdit = new EditText(this);
        pwEdit.setHint("密码");
        pwEdit.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(12, 8, 12, 8);
        panel.addView(nameEdit);
        panel.addView(pwEdit);

        new AlertDialog.Builder(this)
                .setTitle("验证计划管理账号")
                .setView(panel)
                .setPositiveButton("确定", (dialog, which) -> {
                    String name = nameEdit.getText().toString().trim();
                    String pw = pwEdit.getText().toString();
                    if (TextUtils.isEmpty(name) || TextUtils.isEmpty(pw)) {
                        ToastUtil.showToastShort("请输入账号和密码");
                        return;
                    }
                    if (pw.length() < 8) {
                        ToastUtil.showToastShort("密码长度不能少于8位");
                        return;
                    }
                    PlanCredentialSession.set(name, pw);
                    loadOptions();
                })
                .setNegativeButton("取消", (dialog, which) -> finish())
                .setCancelable(false)
                .show();
    }

    private void loadOptions() {
        new OptionsAsyncTask().execute();
    }

    private class OptionsAsyncTask extends AsyncTask<Void, Void, PlanOptionsBean> {
        private String errorInfo;

        @Override
        protected PlanOptionsBean doInBackground(Void... voids) {
            try {
                JSONObject json = new JSONObject();
                json.put("Action", "Options");
                json.put("PlanKind", planKind);
                json.put("Bu_ID", UserSingleton.get().getUserInfo() == null
                        ? 0 : UserSingleton.get().getUserInfo().getBu_ID());
                WsResult result = WebServiceUtil.opAndroidPlanManageQuery(
                        PlanCredentialSession.getEncryptedHrName(),
                        PlanCredentialSession.getEncryptedPw(),
                        json.toString());
                if (result == null || !result.getResult()) {
                    errorInfo = result == null ? "网络请求失败" : result.getErrorInfo();
                    return null;
                }
                return JsonUtil.parseJsonToObject(result.getInfo(), PlanOptionsBean.class);
            } catch (Exception e) {
                errorInfo = e.getMessage();
                return null;
            }
        }

        @Override
        protected void onPostExecute(PlanOptionsBean options) {
            if (options == null || options.getGroups() == null
                    || options.getGroups().isEmpty()) {
                PlanCredentialSession.clear();
                ToastUtil.showToastShort(TextUtils.isEmpty(errorInfo)
                        ? "没有可用计划产线" : errorInfo);
                showCredentialDialog();
                return;
            }
            groups = options.getGroups();
            lines = options.getLines() == null ? new ArrayList<>() : options.getLines();
            adapter = new PlanGroupAdapter(groups,
                    "Product".equals(planKind) ? "成品" : "部件");
            adapter.setOnItemClickListener(PlanManagerNewActivity.this::onGroupClick);
            recyclerView.setAdapter(adapter);
        }
    }

    private void onGroupClick(View view, int position) {
        PlanGroupBean group = groups.get(position);
        List<PlanLineBean> groupLines = new ArrayList<>();
        if (lines != null) {
            for (PlanLineBean line : lines) {
                if (line.getLid() == group.getLid()) {
                    groupLines.add(line);
                }
            }
        }
        Intent intent = new Intent(this, PlanShowListNewActivity.class);
        intent.putExtra("plan_kind", planKind);
        intent.putExtra("plan_group", (Serializable) group);
        intent.putExtra("plan_lines", (Serializable) groupLines);
        startActivity(intent);
    }

    @Override
    protected void onDestroy() {
        if (isFinishing()) {
            PlanCredentialSession.clear();
        }
        super.onDestroy();
    }
}
