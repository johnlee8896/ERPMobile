package com.chinashb.www.mobileerp.bean;

import com.google.gson.annotations.SerializedName;

import java.io.Serializable;

/**
 * codex by john 2026-11-28 - 新版计划列表行
 */
public class PlanManageRowBean implements Serializable {

    @SerializedName("MPIWC_ID")
    private long mpiwcId;
    @SerializedName("WC_ID")
    private long wcId;
    @SerializedName("WC_Name")
    private String wcName;
    @SerializedName("MPI_Date")
    private String mpiDate;
    @SerializedName("Shift_No")
    private int shiftNo;
    @SerializedName("ModelCode")
    private String modelCode;
    @SerializedName("ModelName")
    private String modelName;
    @SerializedName("ModelVersion")
    private String modelVersion;
    @SerializedName("Qty")
    private double qty;
    @SerializedName("Remark")
    private String remark;
    @SerializedName("IsRework")
    private boolean isRework;
    @SerializedName("KisBillNo")
    private String kisBillNo;
    @SerializedName("PlanStatus")
    private String planStatus;
    @SerializedName("PS_ID")
    private long psId;
    @SerializedName("Product_ID")
    private long productId;
    @SerializedName("Item_ID")
    private long itemId;
    @SerializedName("IV_ID")
    private long ivId;

    public long getMpiwcId() {
        return mpiwcId;
    }

    public long getWcId() {
        return wcId;
    }

    public String getWcName() {
        return wcName;
    }

    public String getMpiDate() {
        return mpiDate;
    }

    public int getShiftNo() {
        return shiftNo;
    }

    public String getModelCode() {
        return modelCode;
    }

    public String getModelName() {
        return modelName;
    }

    public String getModelVersion() {
        return modelVersion;
    }

    public double getQty() {
        return qty;
    }

    public String getRemark() {
        return remark;
    }

    public boolean isRework() {
        return isRework;
    }

    public String getKisBillNo() {
        return kisBillNo;
    }

    public String getPlanStatus() {
        return planStatus;
    }

    public long getPsId() {
        return psId;
    }

    public long getProductId() {
        return productId;
    }

    public long getItemId() {
        return itemId;
    }

    public long getIvId() {
        return ivId;
    }
}
