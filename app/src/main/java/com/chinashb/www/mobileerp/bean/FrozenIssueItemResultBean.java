package com.chinashb.www.mobileerp.bean;

import com.google.gson.annotations.SerializedName;

/**
 * codex by john 2026-11-21 - 冻结小箱单条处理结果
 */
public class FrozenIssueItemResultBean {

    @SerializedName("Success")
    private boolean success;
    @SerializedName("Message")
    private String message;
    @SerializedName("AllowID")
    private long allowId;
    @SerializedName("SMLI_ID")
    private long smliId;
    @SerializedName("LotID")
    private long lotId;
    @SerializedName("Item_ID")
    private int itemId;
    @SerializedName("IV_ID")
    private int ivId;
    @SerializedName("AllowQty")
    private double allowQty;
    @SerializedName("Active")
    private boolean active;

    public boolean isSuccess() {
        return success;
    }

    public String getMessage() {
        return message;
    }

    public long getAllowId() {
        return allowId;
    }

    public long getSmliId() {
        return smliId;
    }

    public long getLotId() {
        return lotId;
    }

    public int getItemId() {
        return itemId;
    }

    public int getIvId() {
        return ivId;
    }

    public double getAllowQty() {
        return allowQty;
    }

    public boolean isActive() {
        return active;
    }
}
