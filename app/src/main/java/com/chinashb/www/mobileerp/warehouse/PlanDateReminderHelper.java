package com.chinashb.www.mobileerp.warehouse;

import android.app.Dialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.View;

import com.chinashb.www.mobileerp.basicobject.MpiWcBean;
import com.chinashb.www.mobileerp.widget.CommAlertDialog;
import com.chinashb.www.mobileerp.widget.OnDialogViewClickListener;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * codex by john 2026-11-25 - 计划日期不是当天时的出库确认提示
 */
public class PlanDateReminderHelper {

    private static final Pattern MICROSOFT_DATE_PATTERN =
            Pattern.compile("/Date\\((\\d+)(?:[+-]\\d+)?\\)/");
    private static final Pattern STANDARD_DATE_PATTERN =
            Pattern.compile("(\\d{4})[-/](\\d{1,2})[-/](\\d{1,2})");

    private PlanDateReminderHelper() {
    }

    public static void confirmIfNeeded(Context context, MpiWcBean mpiWcBean,
                                       final Runnable onContinue, final Runnable onCancel) {
        String planDate = normalizePlanDate(mpiWcBean == null ? null : mpiWcBean.getMPI_Date());
        if (TextUtils.isEmpty(planDate) || planDate.equals(today())) {
            if (onContinue != null) {
                onContinue.run();
            }
            return;
        }

        CommAlertDialog.DialogBuilder builder = new CommAlertDialog.DialogBuilder(context)
                .setTitle("计划日期提示")
                .setMessage("当前计划日期为 " + planDate + "，不是今天。请确认是否继续出库？")
                .setLeftText("继续出库")
                .setRightText("取消本次")
                .setCancelAble(false)
                .setTouchOutsideCancel(false);
        builder.setOnViewClickListener(new OnDialogViewClickListener() {
            @Override
            public void onViewClick(Dialog dialog, View v, int tag) {
                dialog.dismiss();
                if (tag == CommAlertDialog.TAG_CLICK_LEFT && onContinue != null) {
                    onContinue.run();
                } else if (tag == CommAlertDialog.TAG_CLICK_RIGHT && onCancel != null) {
                    onCancel.run();
                }
            }
        });
        builder.create().show();
    }

    private static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    private static String normalizePlanDate(String raw) {
        if (TextUtils.isEmpty(raw)) {
            return "";
        }
        String value = raw.trim();
        Matcher microsoftDate = MICROSOFT_DATE_PATTERN.matcher(value);
        if (microsoftDate.find()) {
            try {
                long timestamp = Long.parseLong(microsoftDate.group(1));
                return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date(timestamp));
            } catch (NumberFormatException ignored) {
            }
        }
        Matcher standardDate = STANDARD_DATE_PATTERN.matcher(value);
        if (standardDate.find()) {
            try {
                int year = Integer.parseInt(standardDate.group(1));
                int month = Integer.parseInt(standardDate.group(2));
                int day = Integer.parseInt(standardDate.group(3));
                return String.format(Locale.US, "%04d-%02d-%02d", year, month, day);
            } catch (NumberFormatException ignored) {
            }
        }
        return "";
    }
}
