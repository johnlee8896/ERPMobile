package com.chinashb.www.mobileerp.bean;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

/**
 * codex by john 2026-11-28 - 新版计划产线
 */
public class PlanLineBean implements Serializable {

    @SerializedName("LID")
    private long lid;
    @SerializedName("WC_ID")
    private long wcId;
    @SerializedName("WC_Name")
    private String wcName;
    @SerializedName("List_No")
    private long listNo;

    public long getLid() {
        return lid;
    }

    public long getWcId() {
        return wcId;
    }

    public String getWcName() {
        return wcName;
    }

    public long getListNo() {
        return listNo;
    }
}
