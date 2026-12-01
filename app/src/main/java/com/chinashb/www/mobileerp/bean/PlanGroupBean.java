package com.chinashb.www.mobileerp.bean;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

/**
 * codex by john 2026-11-28 - 新版计划产线组
 */
public class PlanGroupBean implements Serializable {

    @SerializedName("LID")
    private long lid;
    @SerializedName("ListName")
    private String listName;

    public long getLid() {
        return lid;
    }

    public String getListName() {
        return listName;
    }
}
