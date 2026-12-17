package com.chinashb.www.mobileerp.warehouse;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.chinashb.www.mobileerp.BaseActivity;
import com.chinashb.www.mobileerp.basicobject.UserInfoEntity;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.ToastUtil;

/**
 * codex by john 2026-12-15 - 杭州胜华波无纸化盘点 Android 首期工作台。
 *
 * 物控管理仓复用现有 V3 盘点接口；线边仓与在产品依赖方案、临时位、金蝶代理等
 * 尚未发布的服务端能力，本页先明确入口与状态，避免现场误操作。
 */
public class HangzhouStocktakeMainActivity extends BaseActivity {
    private static final int COLOR_NAVY = Color.rgb(29, 68, 112);
    private static final int COLOR_BRAND = Color.rgb(40, 91, 145);
    private static final int COLOR_BRAND_LIGHT = Color.rgb(234, 242, 252);
    private static final int COLOR_INK = Color.rgb(25, 44, 65);
    private static final int COLOR_MUTED = Color.rgb(91, 108, 126);
    private static final int COLOR_LINE = Color.rgb(219, 227, 237);

    private int buId;
    private int warehouseId;
    private TextView warehouseValueView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        readUserContext();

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
        content.addView(infoPanel("BU", String.valueOf(buId)
                + "  " + safeBuName(UserSingleton.get().getUserInfo())));
        content.addView(warehousePanel());

        content.addView(sectionTitle("盘点对象"));

        content.addView(modeButton(
                "物控管理仓",
                "EOS 零件账 + 金蝶三方核对；先设置杭州零件仓 ID",
                true,
                v -> openMaterialWarehouseCount()));
        content.addView(modeButton(
                "车间线边仓",
                "仅金蝶账两方核对，等待 EOS 金蝶代理接口",
                false,
                v -> ToastUtil.showFailureShort("线边仓服务端接口尚未发布")));
        content.addView(modeButton(
                "在产品",
                "暗盘登记产品、工序和数量，等待方案与 WipSave 接口",
                false,
                v -> ToastUtil.showFailureShort("在产品服务端接口尚未发布")));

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

    private void readUserContext() {
        UserInfoEntity userInfo = UserSingleton.get().getUserInfo();
        buId = userInfo == null ? 0 : userInfo.getBu_ID();
        warehouseId = resolvePartWarehouseId(buId);
    }

    private int resolvePartWarehouseId(int value) {
        switch (value) {
            case 1:
                return 2;
            case 81:
                return 131;
            case 149:
                return 218;
            default:
                return 0;
        }
    }

    private String safeBuName(UserInfoEntity userInfo) {
        if (userInfo == null) {
            return "";
        }
        return userInfo.getBu_Name() == null ? "" : userInfo.getBu_Name();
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

        View rightSpacer = new View(this);
        topBar.addView(rightSpacer, new LinearLayout.LayoutParams(dip(64), dip(52)));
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

    private View warehousePanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.HORIZONTAL);
        panel.setGravity(Gravity.CENTER_VERTICAL);
        panel.setPadding(dip(12), dip(7), dip(8), dip(7));
        panel.setBackground(panelBackground(Color.WHITE, COLOR_LINE, 8));

        TextView labelView = new TextView(this);
        labelView.setText("零件仓 ID");
        labelView.setTextColor(COLOR_MUTED);
        labelView.setTextSize(14);
        panel.addView(labelView, new LinearLayout.LayoutParams(dip(86), LinearLayout.LayoutParams.WRAP_CONTENT));

        warehouseValueView = new TextView(this);
        warehouseValueView.setText(warehouseId > 0
                ? String.valueOf(warehouseId)
                : "待设置");
        warehouseValueView.setTextColor(COLOR_INK);
        warehouseValueView.setTextSize(15);
        warehouseValueView.setGravity(Gravity.END);
        panel.addView(warehouseValueView, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button editButton = new Button(this);
        editButton.setText("修改");
        editButton.setAllCaps(false);
        editButton.setTextSize(13);
        editButton.setPadding(dip(10), 0, dip(10), 0);
        editButton.setOnClickListener(v -> showWarehouseIdDialog());
        panel.addView(editButton);
        return withBottomMargin(panel, 7);
    }

    private void showWarehouseIdDialog() {
        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(warehouseId));
        new AlertDialog.Builder(this)
                .setTitle("设置零件仓 ID")
                .setView(input)
                .setPositiveButton("确定", (dialog, which) -> {
                    int value = parsePositiveInt(input.getText().toString());
                    if (value <= 0) {
                        ToastUtil.showFailureShort("请输入正确的仓库 ID");
                        return;
                    }
                    warehouseId = value;
                    if (warehouseValueView != null) {
                        warehouseValueView.setText(String.valueOf(warehouseId));
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private int parsePositiveInt(String value) {
        try {
            return Integer.parseInt(value.trim());
        } catch (Exception e) {
            return 0;
        }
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
        if (warehouseId <= 0) {
            ToastUtil.showFailureShort("请先设置杭州零件仓 ID");
            return;
        }
        Intent intent = new Intent(this, StockCheckPartInvCommonNewActivity.class);
        intent.putExtra("Ac_Type", 1);
        intent.putExtra("Hangzhou_Mode", true);
        intent.putExtra("Hangzhou_Warehouse_ID", warehouseId);
        startActivity(intent);
    }

    private int dip(int value) {
        return Math.round(getResources().getDisplayMetrics().density * value);
    }
}
