package com.chinashb.www.mobileerp.bean;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;
import java.util.List;

/**
 * codex by john 2026-11-28 - 新版计划 Options 返回
 */
public class PlanOptionsBean implements Serializable {

    @SerializedName("Groups")
    private List<PlanGroupBean> groups;
    @SerializedName("Lines")
    private List<PlanLineBean> lines;

    public List<PlanGroupBean> getGroups() {
        return groups;
    }

    public List<PlanLineBean> getLines() {
        return lines;
    }
}
