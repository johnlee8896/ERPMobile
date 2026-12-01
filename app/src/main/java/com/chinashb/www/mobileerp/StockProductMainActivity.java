package com.chinashb.www.mobileerp;

import android.content.Intent;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.view.View;
import android.widget.TextView;

import com.chinashb.www.mobileerp.basicobject.QueryAsyncTask;
import com.chinashb.www.mobileerp.funs.OnLoadDataListener;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.MobileFeaturePermissionStore;
import com.chinashb.www.mobileerp.warehouse.BuWarehouseAccountOutActivity;
import com.chinashb.www.mobileerp.warehouse.BuWarehouseAccountTailInActivity;
import com.chinashb.www.mobileerp.warehouse.ScanIstFindProductActivity;
import com.chinashb.www.mobileerp.warehouse.StockProductDepartmentInActivity;
import com.chinashb.www.mobileerp.warehouse.ProductShipWorkMainActivity;
import com.chinashb.www.mobileerp.warehouse.ProductShipWorkCreateActivity;
import com.chinashb.www.mobileerp.warehouse.StockCheckPartInvCommonNewActivity;
import com.chinashb.www.mobileerp.warehouse.menu.WarehouseMenuRegistry;
import com.google.gson.JsonObject;

import java.util.HashMap;
import java.util.List;

import butterknife.BindView;
import butterknife.ButterKnife;

/***
 * @date 创建时间 2019/7/24 16:42
 * @author 作者: xxblwf
 * @description 成品库管理主界面
 */

public class StockProductMainActivity extends BaseActivity implements View.OnClickListener {


    @BindView(R.id.product_main_sale_out_textView) TextView saleOutTextView;
    @BindView(R.id.product_main_sale_out_code_box_textView) TextView saleOutCodeBoxTextView;
    @BindView(R.id.product_main_other_out_textView) TextView otherOutTextView;
    @BindView(R.id.product_main_scan_box_textView) TextView scanBoxInTextView;
    @BindView(R.id.product_main_scan_ist_get_item_textView) TextView scanIstGetItemTextView;
    @BindView(R.id.product_main_bu_warehouse_textView) TextView buWarehouseInTextView;//车间仓
    @BindView(R.id.product_main_bu_warehouse_out_textView) TextView buWarehouseOutTextView;//车间仓出库
    @BindView(R.id.product_main_scan_code_box_textView) TextView codeBoxTextView;//成品标签
    @BindView(R.id.product_main_scan_code_box_manu_textView) TextView codeBoxManuTextView;//成品补打标签
    @BindView(R.id.product_main_product_dp_order_textView) TextView dpOrderTextView;//发货指令查询
    @BindView(R.id.product_main_product_rework_pallet_textView) TextView reworkPalletTextView;//成品整托返工
    @BindView(R.id.product_main_product_move_record_textView) TextView moveRecordTextView;//成品移库记录查询
    @BindView(R.id.product_main_check_inventory_common_all_box_textView) TextView checkInventoryCommonAllTextView;//成品标签统一盘点
    @BindView(R.id.product_main_check_inventory_common_all_box_new_textView) TextView checkInventoryCommonAllNewTextView;//成品统一盘点（新）
    @BindView(R.id.product_main_product_department_in_textView) TextView departmentInTextView;//成品部门领料
    @BindView(R.id.product_main_product_ship_work_new_textView) TextView shipWorkNewTextView;//成品发货管理新
    @BindView(R.id.product_main_product_ship_work_h5oa_textView) TextView shipWorkH5OaTextView;//成品发货管理H5OA

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_product_main_layout);
        ButterKnife.bind(this);

        setViewsListener();
        handleGetDepartment();
        applyMobileFeaturePermissions();
    }

    private void setViewsListener() {

        otherOutTextView.setOnClickListener(this);
        saleOutTextView.setOnClickListener(this);
        saleOutCodeBoxTextView.setOnClickListener(this);
        scanBoxInTextView.setOnClickListener(this);
        scanIstGetItemTextView.setOnClickListener(this);
        buWarehouseInTextView.setOnClickListener(this);
        buWarehouseOutTextView.setOnClickListener(this);
        codeBoxTextView.setOnClickListener(this);
        codeBoxManuTextView.setOnClickListener(this);
        dpOrderTextView.setOnClickListener(this);
        reworkPalletTextView.setOnClickListener(this);
        moveRecordTextView.setOnClickListener(this);
        departmentInTextView.setOnClickListener(this);
        shipWorkNewTextView.setOnClickListener(this);
        shipWorkH5OaTextView.setOnClickListener(this);
        checkInventoryCommonAllTextView.setOnClickListener(this);
        checkInventoryCommonAllNewTextView.setOnClickListener(this);
    }

    @Override
    public void onClick(View v) {
        if (v == saleOutTextView) {
            Intent intent = new Intent(this, ProductSaleOutMESActivity.class);
            startActivity(intent);
        } else if (v == saleOutCodeBoxTextView) {
            Intent intent = new Intent(this, ProductSaleOutCodeBoxActivity.class);
            startActivity(intent);
        } else if (v == scanBoxInTextView) {
            Intent intent = new Intent(this, ProductScanBoxInActivity.class);
            startActivity(intent);
        } else if (v == scanIstGetItemTextView) {
            Intent intent = new Intent(this, ScanIstFindProductActivity.class);
            startActivity(intent);
        } else if (v == buWarehouseInTextView) {
            Intent intent = new Intent(this, BuWarehouseAccountTailInActivity.class);
            startActivity(intent);
        } else if (v == buWarehouseOutTextView) {
//            ToastUtil .showToastShort("暂不可用");
            Intent intent = new Intent(this, BuWarehouseAccountOutActivity.class);
//            Intent intent = new Intent(this, BuWarehouseTailReleaseOutActivity.class);
            startActivity(intent);

        } else if (v == codeBoxTextView) {
            Intent intent = new Intent(this, ProductCodeBoxManagementActivity.class);
            startActivity(intent);
        } else if (v == codeBoxManuTextView) {
            Intent intent = new Intent(this, ProductManuCodeBoxManagementActivity.class);
            startActivity(intent);
        } else if (v == dpOrderTextView) {
            Intent intent = new Intent(this, DeliveryOrderActivity.class);
            startActivity(intent);
        } else if (v == reworkPalletTextView) {
            Intent intent = new Intent(this, ProductReworkPalletActivity.class);
            startActivity(intent);
        } else if (v == moveRecordTextView) {
            Intent intent = new Intent(this, ProductMoveRecordActivity.class);
            startActivity(intent);

        } else if (v == departmentInTextView) {
            Intent intent = new Intent(this, StockProductDepartmentInActivity.class);
            startActivity(intent);

        } else if (v == shipWorkNewTextView) {
            Intent intent = new Intent(this, ProductShipWorkMainActivity.class);
            startActivity(intent);

        } else if (v == shipWorkH5OaTextView) {
            Intent intent = new Intent(this, ProductShipWorkCreateActivity.class);
            startActivity(intent);

        } else if (v == checkInventoryCommonAllTextView) {
            Intent intent = new Intent(this, ProductCheckInventoryCommonAllActivity.class);
            startActivity(intent);

        } else if (v == checkInventoryCommonAllNewTextView) {
            Intent intent = new Intent(this, StockCheckPartInvCommonNewActivity.class);
            intent.putExtra("Ac_Type", 2);
            startActivity(intent);

        }
    }

    private void handleGetDepartment() {
        String sql = "select department_id,department_name from department";
        if (!(UserSingleton.get().getDepartmentMap() != null && UserSingleton.get().getDepartmentMap().keySet().size() > 0)) {
            QueryAsyncTask query = new QueryAsyncTask();
            query.execute(sql);
            query.setLoadDataCompleteListener(new OnLoadDataListener() {
                @Override
                public void loadComplete(List<JsonObject> jsonObjectList) {
                    if (jsonObjectList != null && jsonObjectList.size() > 0) {
                        HashMap<Integer, String> departmentIDNameMap = new HashMap<>();
                        for (JsonObject jsonObject : jsonObjectList) {
                            int departmentID = jsonObject.get("department_id").getAsInt();
                            String departmentName = jsonObject.get("department_name").getAsString();
                            departmentIDNameMap.put(departmentID, departmentName);
                        }
                        UserSingleton.get().setDepartmentMap(departmentIDNameMap);
                    }
                }
            });
        }
    }

    /**
     * codex by john 2026-11-21 - 按人员功能按钮结果隐藏成品仓菜单。
     * 策略未启用或没有成功缓存时保持原菜单。
     */
    private void applyMobileFeaturePermissions() {
        int hrId = UserSingleton.get().getHRID();
        if (!MobileFeaturePermissionStore.isPolicyEnabled(hrId)) {
            return;
        }
        applyProductFeature(saleOutTextView, WarehouseMenuRegistry.MENU_PRODUCT_SALE_OUT);
        applyProductFeature(saleOutCodeBoxTextView, WarehouseMenuRegistry.MENU_PRODUCT_SALE_OUT_PALLET);
        applyProductFeature(scanBoxInTextView, WarehouseMenuRegistry.MENU_PRODUCT_SCAN_BOX_IN);
        applyProductFeature(scanIstGetItemTextView, WarehouseMenuRegistry.MENU_PRODUCT_SCAN_IST);
        applyProductFeature(buWarehouseInTextView, WarehouseMenuRegistry.MENU_PRODUCT_BU_WAREHOUSE_IN);
        applyProductFeature(buWarehouseOutTextView, WarehouseMenuRegistry.MENU_PRODUCT_BU_WAREHOUSE_OUT);
        applyProductFeature(codeBoxTextView, WarehouseMenuRegistry.MENU_PRODUCT_CODE_BOX);
        applyProductFeature(codeBoxManuTextView, WarehouseMenuRegistry.MENU_PRODUCT_CODE_BOX_MANU);
        applyProductFeature(dpOrderTextView, WarehouseMenuRegistry.MENU_PRODUCT_DELIVERY_ORDER);
        applyProductFeature(reworkPalletTextView, WarehouseMenuRegistry.MENU_PRODUCT_REWORK_PALLET);
        applyProductFeature(moveRecordTextView, WarehouseMenuRegistry.MENU_PRODUCT_MOVE_RECORD);
        applyProductFeature(checkInventoryCommonAllTextView, WarehouseMenuRegistry.MENU_PRODUCT_CHECK_ALL);
        applyProductFeature(checkInventoryCommonAllNewTextView, WarehouseMenuRegistry.MENU_PRODUCT_CHECK_NEW);
        applyProductFeature(departmentInTextView, WarehouseMenuRegistry.MENU_PRODUCT_DEPARTMENT_IN);
        applyProductFeature(shipWorkNewTextView, WarehouseMenuRegistry.MENU_PRODUCT_SHIP_WORK_NEW);
        applyProductFeature(shipWorkH5OaTextView, WarehouseMenuRegistry.MENU_PRODUCT_SHIP_WORK_H5OA);
    }

    private void applyProductFeature(TextView view, String featureCode) {
        if (view == null) {
            return;
        }
        boolean visible = MobileFeaturePermissionStore.isFeatureAllowed(
                UserSingleton.get().getHRID(),
                WarehouseMenuRegistry.MODULE_PRODUCT,
                featureCode);
        if (!visible) {
            // 原页面自身设置为 GONE 的入口保持原状，只按权限隐藏。
            view.setVisibility(View.GONE);
        }
    }
}
