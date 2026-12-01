package com.chinashb.www.mobileerp.bean;

import com.google.gson.annotations.SerializedName;

/**
 * codex by john 2026-11-28 - 成品仓 V3 可选仓库
 */
public class ProductWarehouseOptionBean {

    @SerializedName("Warehouse_ID")
    private long warehouseId;
    @SerializedName("Warehouse_Name")
    private String warehouseName;
    @SerializedName("Bu_ID")
    private int buId;
    @SerializedName("Ac_Type")
    private int acType;
    @SerializedName("Ac_Book_ID")
    private long acBookId;
    @SerializedName("Account_Name")
    private String accountName;

    public long getWarehouseId() {
        return warehouseId;
    }

    public String getWarehouseName() {
        return warehouseName;
    }

    public int getBuId() {
        return buId;
    }

    public int getAcType() {
        return acType;
    }

    public long getAcBookId() {
        return acBookId;
    }

    public String getAccountName() {
        return accountName;
    }
}
