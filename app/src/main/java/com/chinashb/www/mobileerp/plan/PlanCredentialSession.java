package com.chinashb.www.mobileerp.plan;

import android.text.TextUtils;

import com.chinashb.www.mobileerp.funs.WebServiceUtil;

/**
 * codex by john 2026-11-28 - 新版计划管理登录凭据。
 * 只在进程内存保存加密值，不写入 SharedPreferences、日志或文件。
 */
public class PlanCredentialSession {

    private static String encryptedHrName = "";
    private static String encryptedPw = "";

    private PlanCredentialSession() {
    }

    public static void set(String hrName, String password) {
        encryptedHrName = WebServiceUtil.encryptPlanLoginValue(hrName);
        encryptedPw = WebServiceUtil.encryptPlanLoginValue(password);
    }

    public static boolean hasCredential() {
        return !TextUtils.isEmpty(encryptedHrName) && !TextUtils.isEmpty(encryptedPw);
    }

    public static String getEncryptedHrName() {
        return encryptedHrName;
    }

    public static String getEncryptedPw() {
        return encryptedPw;
    }

    public static void clear() {
        encryptedHrName = "";
        encryptedPw = "";
    }
}
