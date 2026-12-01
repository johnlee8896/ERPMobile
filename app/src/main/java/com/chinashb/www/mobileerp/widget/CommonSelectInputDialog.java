package com.chinashb.www.mobileerp.widget;

import android.content.Context;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chinashb.www.mobileerp.APP;
import com.chinashb.www.mobileerp.R;
import com.chinashb.www.mobileerp.bean.CompanyBean;
import com.chinashb.www.mobileerp.utils.AutoI18nUtil;
import com.chinashb.www.mobileerp.utils.OnViewClickListener;
import com.chinashb.www.mobileerp.utils.ScreenUtil;
import com.chinashb.www.mobileerp.utils.UnitFormatUtil; //2026-12-01 16:49 ----workbuddy by john

import java.util.ArrayList;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

/***
 * @date 创建时间 2019/11/20 14:42
 * @author 作者: xxblwf
 * @description 选择或添加备注
 */

public class CommonSelectInputDialog<T> extends BaseDialog {
    @BindView(R.id.stock_out_more_remark_EditText) EditText remarkEditText;
    @BindView(R.id.dialog_select_remark_recyclerView) CustomRecyclerView recyclerView;
    @BindView(R.id.dialog_remark_confirm_Button) Button confirmButton;
    @BindView(R.id.dialog_remark_cancel_Button) Button cancelButton;
    @BindView(R.id.dialog_remark_title_textView) TextView titleTextView;
    @BindView(R.id.dialog_remark_bottom_button_layout) LinearLayout buttonLayout;
    private OnViewClickListener onViewClickListener;
    private SelectUseAdapter adapter;

    private String title;
    private boolean selectOnly;
    private boolean inputOnly;
    //2026-12-01 16:49 ----workbuddy by john
    private boolean recyclerGone;

    public CommonSelectInputDialog(@NonNull Context context) {
        super(context);
    }

    //2026-12-01 16:49 ----workbuddy by john 只记录状态，统一在 applyVisibility() 里处理，避免 onCreate 前控件为 null 崩溃
    public CommonSelectInputDialog setSelectOnly(boolean selectOnly) {
        this.selectOnly = selectOnly;
        applyVisibility();
        return this;
    }

    //2026-12-01 16:49 ----workbuddy by john
    public CommonSelectInputDialog setInputOnly(boolean inputOnly) {
        this.inputOnly = inputOnly;
        applyVisibility();
        return this;
    }

    /***
     * 根据 selectOnly / inputOnly / recyclerGone 的状态显示或隐藏对应的控件，
     * 并重新计算列表可用的最大高度（小屏手机必需，否则弹窗会超出屏幕导致下面的内容看不到也滑不到）
     * 2026-12-01 16:49 ----workbuddy by john
     */
    private void applyVisibility() {
        //还没走到 onCreate 绑定控件时先只记录状态，等 onCreate 里再统一处理
        if (remarkEditText == null || buttonLayout == null || recyclerView == null || titleTextView == null) {
            return;
        }
        remarkEditText.setVisibility(selectOnly ? View.GONE : View.VISIBLE);
        buttonLayout.setVisibility(selectOnly ? View.GONE : View.VISIBLE);
        recyclerView.setVisibility((inputOnly || recyclerGone) ? View.GONE : View.VISIBLE);
        titleTextView.setVisibility(inputOnly ? View.GONE : View.VISIBLE);
        updateListMaxHeight();
    }

    /***
     * 让弹窗整体高度不超过屏幕的 80%，列表超出部分在列表内部滚动，
     * 避免小屏设备上列表底部的内容显示不全并且拉不到底
     * 2026-12-01 16:49 ----workbuddy by john
     */
    private void updateListMaxHeight() {
        if (recyclerView == null) {
            return;
        }
        //2026-12-01 16:49 ----workbuddy by john 弹窗最多占屏幕高度的 80%
        int maxDialogHeight = (int) (ScreenUtil.getScreenHeight() * 0.8f);

        int fixedHeight = UnitFormatUtil.dp2px(10); //根布局的 paddingTop
        if (remarkEditText != null && remarkEditText.getVisibility() == View.VISIBLE) {
            fixedHeight += UnitFormatUtil.dp2px(45); //输入框高度
        }
        if (buttonLayout != null && buttonLayout.getVisibility() == View.VISIBLE) {
            fixedHeight += UnitFormatUtil.dp2px(60); //按钮高度 50dp + 上间距 10dp
        }
        if (titleTextView != null && titleTextView.getVisibility() == View.VISIBLE) {
            fixedHeight += UnitFormatUtil.dp2px(50); //标题高度
        }

        int listMaxHeight = maxDialogHeight - fixedHeight;
        int minListHeight = UnitFormatUtil.dp2px(120); //最小也要能看到两三条，保证列表还能滑
        if (listMaxHeight < minListHeight) {
            listMaxHeight = minListHeight;
        }
        recyclerView.setMaxHeight(listMaxHeight);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_select_add_remark_layout);
        ButterKnife.bind(this);
        configDialog(Gravity.CENTER);
        setCanceledOnTouchOutside(false);
        if (title != null) {
            titleTextView.setText(AutoI18nUtil.translate(getContext(), title));
        }
        //处理控件的显示隐藏，并按屏幕高度限制列表的最大高度
        //2026-12-01 16:49 ----workbuddy by john
        applyVisibility();
        adapter = new SelectUseAdapter();
        recyclerView.setAdapter(adapter);
        setContentList();



        cancelButton.setOnClickListener(v -> {
            dismiss();
        });

        confirmButton.setOnClickListener(v -> {
            if (onViewClickListener != null) {
                onViewClickListener.onClickAction(v, null, remarkEditText.getText().toString());
            }
//            dismiss();
        });

    }

    private void setContentList() {
        String[] useArray = APP.get().getResources().getStringArray(R.array.select_remark_array);
        List<String> useList = new ArrayList<>();
        for (int i = 0; i < useArray.length; i++) {
            useList.add(useArray[i]);
        }
        adapter.setData(useList);
    }

    public void refreshContentList(List<CompanyBean> list){
        adapter.setData(list);
    }

    //2026-12-01 16:49 ----workbuddy by john 改为记录状态后统一处理
    public void setRecyclerViewGone() {
        recyclerGone = true;
        applyVisibility();
    }

    public void refreshCommonContentList(List<T> list){
        adapter.setData(list);
    }

    public void refreshContent(List<String> stringList) {
        adapter.setData(stringList);
    }

    protected void configDialog(int gravity) {
        WindowManager.LayoutParams wl = getWindow().getAttributes();
        wl.gravity = gravity;// 设置重力
        if (gravity != Gravity.CENTER) {
            getWindow().setWindowAnimations(R.style.bottomDialogWindowAnim);
        }
        getWindow().setAttributes(wl);
        getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        setCancelable(true);
        getWindow().setLayout((int) (ScreenUtil.getScreenWidth() * 0.75),
                WindowManager.LayoutParams.WRAP_CONTENT);

    }

    public CommonSelectInputDialog setTitle(String title) {
        this.title = title;
        if (titleTextView != null) {
            titleTextView.setText(AutoI18nUtil.translate(getContext(), title));
        }
        return this;
    }

    public void setOnViewClickListener(OnViewClickListener onViewClickListener) {
        this.onViewClickListener = onViewClickListener;
        adapter.setOnViewClickListener(onViewClickListener);
    }


    public void setInputTextHint(String hint) {
        if (remarkEditText != null) {
            remarkEditText.setHint(AutoI18nUtil.translate(getContext(), hint));
        }
    }

    public void setInputDialogTitle(String title) {
        this.title = title;
        if (titleTextView != null) {
            titleTextView.setText(AutoI18nUtil.translate(getContext(), title));
        }
    }
}
