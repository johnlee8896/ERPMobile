package com.chinashb.www.mobileerp.bean;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * codex by john 2026-11-28 - 成品仓 V3 仓库列表
 */
public class ProductWarehouseListBean {

    @SerializedName("Warehouses")
    private List<ProductWarehouseOptionBean> warehouses;

    public List<ProductWarehouseOptionBean> getWarehouses() {
        return warehouses;
    }
}
