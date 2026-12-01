package com.chinashb.www.mobileerp.bean;

import com.google.gson.annotations.SerializedName;

/**
 * codex by john 2026-11-21 - 人员功能按钮明细
 */
public class MobileFeatureItemBean {

    @SerializedName("FeatureID")
    private int featureId;
    @SerializedName("FeatureCode")
    private String featureCode;
    @SerializedName("FeatureName")
    private String featureName;
    @SerializedName("GroupCode")
    private String groupCode;
    @SerializedName("SortNo")
    private int sortNo;
    @SerializedName("SourceType")
    private String sourceType;
    @SerializedName("UseCount")
    private int useCount;
    @SerializedName("LastUsedTime")
    private String lastUsedTime;
    @SerializedName("Remark")
    private String remark;

    public int getFeatureId() {
        return featureId;
    }

    public String getFeatureCode() {
        return featureCode;
    }

    public String getFeatureName() {
        return featureName;
    }

    public String getGroupCode() {
        return groupCode;
    }

    public int getSortNo() {
        return sortNo;
    }

    public String getSourceType() {
        return sourceType;
    }

    public int getUseCount() {
        return useCount;
    }

    public String getLastUsedTime() {
        return lastUsedTime;
    }

    public String getRemark() {
        return remark;
    }
}
