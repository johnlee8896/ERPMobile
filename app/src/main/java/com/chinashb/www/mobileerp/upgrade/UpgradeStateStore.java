package com.chinashb.www.mobileerp.upgrade;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.chinashb.www.mobileerp.utils.JsonUtil;

import java.util.UUID;

/**
 * codex by john 2026-11-12 - 升级任务状态与设备 ID 本地存储
 */
public class UpgradeStateStore {
    private static final String PREFS_NAME = "mobile_upgrade_v2";
    private static final String KEY_DEVICE_ID = "upgrade_device_id";
    private static final String KEY_DOWNLOAD_STATE = "upgrade_download_state";

    // Codex by - John - 2026-12-15 16:43 +08:00 - 同一设备按目标版本保存稍后提醒，重启后仍有效。
    private static final String KEY_DEFERRED_VERSION = "deferred_upgrade_version";
    private static final String KEY_DEFERRED_UNTIL = "deferred_upgrade_until_ms";
    private static final long UPGRADE_DEFER_MS = 30 * 60 * 1000L;

    private static SharedPreferences preferences;

    private UpgradeStateStore() {
    }

    public static void init(Context context) {
        if (context != null) {
            preferences = context.getApplicationContext()
                    .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        }
    }

    private static SharedPreferences getPreferences() {
        if (preferences == null) {
            throw new IllegalStateException("UpgradeStateStore.init(Context) must be called first");
        }
        return preferences;
    }

    public static synchronized String getOrCreateDeviceId() {
        SharedPreferences sp = getPreferences();
        String deviceId = sp.getString(KEY_DEVICE_ID, null);
        if (TextUtils.isEmpty(deviceId)) {
            deviceId = UUID.randomUUID().toString();
            sp.edit().putString(KEY_DEVICE_ID, deviceId).apply();
        }
        return deviceId;
    }

    public static synchronized void saveState(UpgradeDownloadState state) {
        if (state == null) {
            return;
        }
        getPreferences().edit()
                .putString(KEY_DOWNLOAD_STATE, JsonUtil.objectToJson(state))
                .apply();
    }

    public static synchronized UpgradeDownloadState loadState() {
        String json = getPreferences().getString(KEY_DOWNLOAD_STATE, null);
        if (TextUtils.isEmpty(json)) {
            return null;
        }
        try {
            UpgradeDownloadState state = JsonUtil.parseJsonToObject(
                    json, UpgradeDownloadState.class);
            return state == null ? new UpgradeDownloadState() : state;
        } catch (Exception e) {
            return null;
        }
    }

    public static synchronized void clearState() {
        getPreferences().edit().remove(KEY_DOWNLOAD_STATE).apply();
    }

    // versionCode 是用户本次选择稍后的发布版本，不用每次检查返回的会话编号作为键。
    public static synchronized void deferUpgrade(long versionCode) {
        getPreferences().edit()
                .putLong(KEY_DEFERRED_VERSION, versionCode)
                .putLong(KEY_DEFERRED_UNTIL, System.currentTimeMillis() + UPGRADE_DEFER_MS)
                .apply();
    }

    // 例如 10:00 推迟 166，10:05 即使拿到新 sid 仍不弹；但 167 不受旧版本的稍后设置影响。
    public static synchronized boolean isUpgradeDeferred(long versionCode) {
        SharedPreferences sp = getPreferences();
        long remaining = sp.getLong(KEY_DEFERRED_UNTIL, 0L) - System.currentTimeMillis();
        return sp.getLong(KEY_DEFERRED_VERSION, 0L) == versionCode
                && remaining > 0L && remaining <= UPGRADE_DEFER_MS;
    }
}
