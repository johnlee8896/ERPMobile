package com.chinashb.www.mobileerp.utils;

import android.text.TextUtils;

import com.chinashb.www.mobileerp.bean.MobileFeatureItemBean;
import com.chinashb.www.mobileerp.bean.MobileFeatureMenuBean;
import com.chinashb.www.mobileerp.singleton.SPSingleton;

/**
 * codex by john 2026-11-21 - 人员功能按钮结果缓存
 */
public class MobileFeaturePermissionStore {

    private static final String PREF_NAME = "mobile_feature_permission";
    private static final String KEY_MENU_PREFIX = "menu_hr_";

    private MobileFeaturePermissionStore() {
    }

    public static void save(int hrId, MobileFeatureMenuBean menu) {
        if (menu == null) {
            return;
        }
        SPSingleton.get(PREF_NAME)
                .putString(KEY_MENU_PREFIX + hrId, JsonUtil.objectToJson(menu));
    }

    public static MobileFeatureMenuBean load(int hrId) {
        String json = SPSingleton.get(PREF_NAME).getString(KEY_MENU_PREFIX + hrId);
        if (TextUtils.isEmpty(json)) {
            return null;
        }
        try {
            return JsonUtil.parseJsonToObject(json, MobileFeatureMenuBean.class);
        } catch (Exception e) {
            return null;
        }
    }

    public static boolean isPolicyEnabled(int hrId) {
        MobileFeatureMenuBean menu = load(hrId);
        return menu != null && menu.isPolicyEnabled();
    }

    public static boolean isFeatureAllowed(int hrId, String groupCode, String featureCode) {
        MobileFeatureMenuBean menu = load(hrId);
        if (menu == null || !menu.isPolicyEnabled()) {
            return true;
        }
        if (menu.getFeatures() == null) {
            return false;
        }
        for (MobileFeatureItemBean item : menu.getFeatures()) {
            if (item != null
                    && TextUtils.equals(groupCode, item.getGroupCode())
                    && TextUtils.equals(featureCode, item.getFeatureCode())) {
                return true;
            }
        }
        return false;
    }

    public static void clear(int hrId) {
        SPSingleton.get(PREF_NAME).removeKey(KEY_MENU_PREFIX + hrId);
    }
}
