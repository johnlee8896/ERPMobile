package com.chinashb.www.mobileerp.bean;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * codex by john 2026-11-21 - 冻结小箱批量投料返回信息
 */
public class FrozenIssueBatchInfoBean {

    @SerializedName("TotalCount")
    private int totalCount;
    @SerializedName("SuccessCount")
    private int successCount;
    @SerializedName("FailureCount")
    private int failureCount;
    @SerializedName("DuplicateCount")
    private int duplicateCount;
    @SerializedName("Message")
    private String message;
    @SerializedName("Items")
    private List<FrozenIssueItemResultBean> items;

    public int getTotalCount() {
        return totalCount;
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public int getDuplicateCount() {
        return duplicateCount;
    }

    public String getMessage() {
        return message;
    }

    public List<FrozenIssueItemResultBean> getItems() {
        return items;
    }
}
