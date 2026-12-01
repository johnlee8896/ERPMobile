package com.chinashb.www.mobileerp.bean;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * codex by john 2026-11-21 - 人员移动端功能菜单
 */
public class MobileFeatureMenuBean {

    @SerializedName("HR_ID")
    private int hrId;
    @SerializedName("HR_NO")
    private String hrNo;
    @SerializedName("HR_Name")
    private String hrName;
    @SerializedName("PolicyEnabled")
    private boolean policyEnabled;
    @SerializedName("SyncSuccess")
    private boolean syncSuccess;
    @SerializedName("SyncMessage")
    private String syncMessage;
    @SerializedName("Features")
    private List<MobileFeatureItemBean> features;

    public int getHrId() {
        return hrId;
    }

    public String getHrNo() {
        return hrNo;
    }

    public String getHrName() {
        return hrName;
    }

    public boolean isPolicyEnabled() {
        return policyEnabled;
    }

    public boolean isSyncSuccess() {
        return syncSuccess;
    }

    public String getSyncMessage() {
        return syncMessage;
    }

    public List<MobileFeatureItemBean> getFeatures() {
        return features;
    }
}
