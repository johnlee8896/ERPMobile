package com.chinashb.www.mobileerp.warehouse;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.support.design.widget.FloatingActionButton;
import android.support.v7.widget.RecyclerView;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.chinashb.www.mobileerp.BaseActivity;
import com.chinashb.www.mobileerp.BuPlanGoodsActivity;
import com.chinashb.www.mobileerp.GetPhotoFromServerActivity;
import com.chinashb.www.mobileerp.NewLogisticsManageActivity;
import com.chinashb.www.mobileerp.PartWorkLinePutActivity;
import com.chinashb.www.mobileerp.PhotoCameraActivity;
import com.chinashb.www.mobileerp.PickGoodsNewShowActivity;
import com.chinashb.www.mobileerp.R;
import com.chinashb.www.mobileerp.SendGoodsManagerActivity;
import com.chinashb.www.mobileerp.SupplierOrSelfReturnActivity;
import com.chinashb.www.mobileerp.basicobject.QueryAsyncTask;
import com.chinashb.www.mobileerp.basicobject.UserInfoEntity;
import com.chinashb.www.mobileerp.funs.CommonUtil;
import com.chinashb.www.mobileerp.funs.OnLoadDataListener;
import com.chinashb.www.mobileerp.logistics.LogisticsIncomeCheckActivity;
import com.chinashb.www.mobileerp.logistics.StockLogisticsInActivity;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.talk.ShbTcpTest;
import com.chinashb.www.mobileerp.utils.IntentConstant;
import com.chinashb.www.mobileerp.utils.MobileFeaturePermissionStore;
import com.chinashb.www.mobileerp.warehouse.menu.WarehouseMenuRegistry;
import com.google.gson.JsonObject;

import java.util.HashMap;
import java.util.List;

public class StockPartMainActivity extends BaseActivity implements View.OnClickListener {
    public static Bitmap userpic;
    RecyclerView mRecyclerView;
    private TextView tvTitle;
    private TextView tvusername;
    private Button scanToStockButton;//扫描入库
    private Button scanToStockWithDateButton;//扫描入库（可指定日期）
    private Button moveStockAreaButton;//移动库位
    private Button freezeStockButton;//冻结库存
    private Button productSupplyButton;//生产投料
    private Button returnWCButton;//返工出库
    private Button departMentInButton;//部门领料
    private Button partStockCheckButton;//零部件盘点
    private Button partStockCheckNewButton;//零件盘点（新）
    private Button hangzhouStocktakeButton;//杭州胜华波盘点
    private Button makingProductButton;//在制品盘存
    private Button selfProductButton;//自制车间成品盘点
    private Button completeProductButton;//成品库存
    private Button partStockInButton;//零部件库存
    private Button workLineInButton;//生产线领料
    private Button innerSaleOutButton;//集团内销售出库
    private Button buPlanGoodsButton;//车间要货计划
    private Button supplierReturnGoodsButton;//供应商退货
    private Button selfProductReturnGoodsButton;//自制车间退货
    private Button sendGoodsManageButton;//发货管理
    private Button lookQRButton;
    private Button zaiZhiPinCheckButton;
    private Button logisticsReceiveButton;
    private Button packPackageButton;//编辑拆解包装内容
    private Button unpackPackageButton;//编辑拆解包
    private Button photoCameraButton;//图片上传测试
    private Button scanIstButton;//扫描库位查看物料
    private Button findMoveRecordButton;//查询移库记录
    private Button partAllocateSameCompanyButton;//同公司零件调拨
    private Button sampleTransferOutButton;
    private Button sampleTransferInButton;
    private Button getPictureButton;//获取图片，从服务器，为打印作准备
    private Button pickGoodsButton;//拣货任务，为供货准备
    private Button freezeRecordButton;//拣货任务，为供货准备
    private Button getSendInfoButton;//扫描标签获取发货及入库信息
    private Button stockInCompany29Button;//零部件公司的入库三个结算中心
    private Button logisticsReceiveManageNewButton;//物流接收新，可扫送货单或发货
    // codex by john 2026-09-10 10:52 - 物流来料检索按钮
    private Button logisticsIncomeCheckButton;
    // codex by john 2026-09-16 16:04 - 冻结投料按钮
    private Button freezeFeedButton;
    // codex by john 2026-11-12 - 来料待入库拣货按钮
    private Button pendingWarehousePickingButton;
    // codex by john 2026-11-12 - 物料使用线别查询按钮
    private Button itemUsageLineQueryButton;
    private FloatingActionButton floatButton;
    //    private ProgressBar pbScan;
    private UserInfoEntity userInfo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_part_main_layout);
        tvTitle = (TextView) findViewById(R.id.tv_stock_system_title);

        scanToStockButton = (Button) findViewById(R.id.btn_scan_to_stock_in);
        scanToStockWithDateButton = (Button) findViewById(R.id.btn_scan_to_stock_in_set_date);
        productSupplyButton = (Button) findViewById(R.id.btn_product_supply);
        moveStockAreaButton = (Button) findViewById(R.id.btn_move_stock_area);
        freezeStockButton = (Button) findViewById(R.id.btn_freeze_inv);
        returnWCButton = (Button) findViewById(R.id.btn_product_return);
        departMentInButton = (Button) findViewById(R.id.btn_stock_out_dep);
        lookQRButton = (Button) findViewById(R.id.look_qr_button);
        makingProductButton = (Button) findViewById(R.id.btn_check_inv_worksite);
        partStockCheckButton = (Button) findViewById(R.id.btn_check_part_inv);
        partStockCheckNewButton = (Button) findViewById(R.id.btn_check_part_inv_new);
        hangzhouStocktakeButton = (Button) findViewById(R.id.btn_hangzhou_stocktake);
        selfProductButton = (Button) findViewById(R.id.btn_check_pro_part_inv);
        completeProductButton = (Button) findViewById(R.id.btn_query_product_inv);
        partStockInButton = (Button) findViewById(R.id.btn_query_part_inv);
        workLineInButton = findViewById(R.id.btn_check_part_workline_in);
        innerSaleOutButton = findViewById(R.id.btn_inner_sale_out);
        buPlanGoodsButton = findViewById(R.id.btn_check_part_plan_goods);
        supplierReturnGoodsButton = findViewById(R.id.btn_return_goods_supplier);
        selfProductReturnGoodsButton = findViewById(R.id.btn_return_goods_self_produce);
        sendGoodsManageButton = findViewById(R.id.btn_send_goods_manage);
        logisticsReceiveButton = findViewById(R.id.btn_logistics_receive);
        packPackageButton = findViewById(R.id.btn_part_package_pack);
        unpackPackageButton = findViewById(R.id.btn_part_package_unpack);
        photoCameraButton = findViewById(R.id.btn_photo_camera);
        scanIstButton = findViewById(R.id.btn_part_scan_ist);
        findMoveRecordButton = findViewById(R.id.btn_find_move_area);
        getPictureButton = findViewById(R.id.btn_get_image_from_server);
        partAllocateSameCompanyButton = findViewById(R.id.btn_part_allocate_inner_company);
        sampleTransferOutButton = findViewById(R.id.btn_sample_transfer_out);
        sampleTransferInButton = findViewById(R.id.btn_sample_transfer_in);
        pickGoodsButton = findViewById(R.id.btn_pick_goods_task);
        freezeRecordButton = findViewById(R.id.btn_get_freeze_record);
        getSendInfoButton = findViewById(R.id.btn_get_diii_by_code);
        stockInCompany29Button = findViewById(R.id.btn_stock_in_company29);
        logisticsReceiveManageNewButton = findViewById(R.id.btn_stock_logistics_manage_new);
        // codex by john 2026-09-10 10:52 - 物流来料检索按钮
        logisticsIncomeCheckButton = findViewById(R.id.btn_logistics_income_check);
        // codex by john 2026-09-16 16:04 - 冻结投料按钮
        freezeFeedButton = findViewById(R.id.btn_freeze_feed);
        // codex by john 2026-11-12 - 来料待入库拣货按钮
        pendingWarehousePickingButton = findViewById(R.id.btn_pending_warehouse_picking);
        // codex by john 2026-11-12 - 物料使用线别查询按钮
        itemUsageLineQueryButton = findViewById(R.id.btn_item_usage_line_query);

//        pbScan = (ProgressBar) findViewById(R.id.pb_scan_progressbar);
        floatButton = (FloatingActionButton) findViewById(R.id.fab_test_tcp_net);
        userInfo = UserSingleton.get().getUserInfo();
        System.out.println("***************** bu_id = " + userInfo.getBu_ID());
        userpic = CommonUtil.pictureBitmap;
        tvTitle.setText(userInfo.getBu_Name() + ":" + "仓库管理");
        String Test;
        setViewsListener();
        handleGetDepartment();

        handleGetBuAcAndInvTable();
        applyMobileFeaturePermissions();

    }

    @Override
    protected void onResume() {
        //设置为竖屏幕
        if (getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }


        super.onResume();
    }

    //获取bu 和最新ac_table和inv_table的对应关系并保存
    private void handleGetBuAcAndInvTable() {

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

    private void setViewsListener() {
        scanToStockButton.setOnClickListener(this);
        scanToStockWithDateButton.setOnClickListener(this);
        productSupplyButton.setOnClickListener(this);
        returnWCButton.setOnClickListener(this);
        departMentInButton.setOnClickListener(this);
        moveStockAreaButton.setOnClickListener(this);
        freezeStockButton.setOnClickListener(this);
        completeProductButton.setOnClickListener(this);
        partStockInButton.setOnClickListener(this);
        partStockCheckButton.setOnClickListener(this);
        partStockCheckNewButton.setOnClickListener(this);
        hangzhouStocktakeButton.setOnClickListener(this);
        selfProductButton.setOnClickListener(this);
        makingProductButton.setOnClickListener(this);
        workLineInButton.setOnClickListener(this);
        floatButton.setOnClickListener(this);
        innerSaleOutButton.setOnClickListener(this);
        buPlanGoodsButton.setOnClickListener(this);
        supplierReturnGoodsButton.setOnClickListener(this);
        selfProductReturnGoodsButton.setOnClickListener(this);
        sendGoodsManageButton.setOnClickListener(this);
        logisticsReceiveButton.setOnClickListener(this);
        packPackageButton.setOnClickListener(this);
        unpackPackageButton.setOnClickListener(this);
        photoCameraButton.setOnClickListener(this);
        scanIstButton.setOnClickListener(this);
        findMoveRecordButton.setOnClickListener(this);
        partAllocateSameCompanyButton.setOnClickListener(this);
        sampleTransferOutButton.setOnClickListener(this);
        sampleTransferInButton.setOnClickListener(this);
        getPictureButton.setOnClickListener(this);
        pickGoodsButton.setOnClickListener(this);
        freezeRecordButton.setOnClickListener(this);
        getSendInfoButton.setOnClickListener(this);
        stockInCompany29Button.setOnClickListener(this);
        logisticsReceiveManageNewButton.setOnClickListener(this);
        logisticsIncomeCheckButton.setOnClickListener(this);
        freezeFeedButton.setOnClickListener(this);
        pendingWarehousePickingButton.setOnClickListener(this);
        itemUsageLineQueryButton.setOnClickListener(this);
    }

    private void productSupply() {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先扫描职工二维码登录", Toast.LENGTH_LONG).show();
        } else {
            Intent intent = new Intent(StockPartMainActivity.this, StockPutActivity.class);
            startActivity(intent);
        }
    }

    private void scanToStock() {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先扫描职工二维码登录", Toast.LENGTH_LONG).show();
        } else {
            Intent intent = new Intent(StockPartMainActivity.this, StockInActivity.class);
            startActivity(intent);
        }
    }



    @Override
    public void onClick(View view) {
        if (view == scanToStockButton) {
            scanToStock();
        } else if (view == productSupplyButton) {
            productSupply();
        } else if (view == returnWCButton) {
            returnToWC();
        } else if (view == moveStockAreaButton) {
            moveStockArea();
        } else if (view == freezeStockButton) {
            freezeStock();
        } else if (view == departMentInButton) {
            departMentIn();
        } else if (view == completeProductButton) {
            completeProduct();
        } else if (view == partStockInButton) {
            partStockIn();
        } else if (view == makingProductButton) {
            makingProductCheck();
        } else if (view == partStockCheckButton) {
            partStockCheck(false);
        } else if (view == partStockCheckNewButton) {
            partStockCheckNew();
        } else if (view == selfProductButton) {
            selfProduct();
        } else if (view == lookQRButton) {
//            scanToStock();
        } else if (view == workLineInButton) {
            workLineIn();
        } else if (view == floatButton) {
            Intent intent = new Intent(StockPartMainActivity.this, ShbTcpTest.class);
            startActivity(intent);
        } else if (view == innerSaleOutButton) {
            Intent intent = new Intent(StockPartMainActivity.this, InnerSaleOutActivity.class);
            startActivity(intent);
        } else if (view == buPlanGoodsButton) {
            Intent intent = new Intent(StockPartMainActivity.this, BuPlanGoodsActivity.class);
            startActivity(intent);
        } else if (view == supplierReturnGoodsButton) {
            Intent intent = new Intent(StockPartMainActivity.this, SupplierOrSelfReturnActivity.class);
            startActivity(intent);
        } else if (view == selfProductReturnGoodsButton) {
            Intent intent = new Intent(StockPartMainActivity.this, SupplierOrSelfReturnActivity.class);
            intent.putExtra(IntentConstant.Intent_Extra_supplier_or_self_return_boolean, true);
            startActivity(intent);
        } else if (view == sendGoodsManageButton) {
            Intent intent = new Intent(StockPartMainActivity.this, SendGoodsManagerActivity.class);
            startActivity(intent);
        } else if (view == logisticsReceiveButton) {
            Intent intent = new Intent(StockPartMainActivity.this, StockLogisticsInActivity.class);
            startActivity(intent);
        } else if (view == scanToStockWithDateButton) {
            Intent intent = new Intent(StockPartMainActivity.this, StockInWithDateActivity.class);
            startActivity(intent);
        } else if (view == packPackageButton) {
            Intent intent = new Intent(StockPartMainActivity.this, PartPackPackageActivity.class);
            startActivity(intent);
        } else if (view == unpackPackageButton) {
//            Intent intent = new Intent(StockPartMainActivity.this, StockInWithDateActivity.class);
//            startActivity(intent);
        } else if (view == photoCameraButton) {
            Intent intent = new Intent(StockPartMainActivity.this, PhotoCameraActivity.class);
            startActivity(intent);
        } else if (view == scanIstButton) {
            Intent intent = new Intent(StockPartMainActivity.this, ScanIstFindItemActivity.class);
            startActivity(intent);
        } else if (view == findMoveRecordButton) {
            Intent intent = new Intent(StockPartMainActivity.this, PartMoveRecordActivity.class);
            startActivity(intent);
        } else if (view == sampleTransferOutButton || view == sampleTransferInButton) {
            Intent intent = new Intent(this, SampleTransferSingleActivity.class);
            intent.putExtra(SampleTransferSingleActivity.EXTRA_RECEIPT, view == sampleTransferInButton);
            startActivity(intent);
        } else if (view == partAllocateSameCompanyButton) {
            Intent intent = new Intent(StockPartMainActivity.this, PartAllocateTransferInnerCompanyActivity.class);
            startActivity(intent);
        } else if (view == getPictureButton){
            Intent intent = new Intent(StockPartMainActivity.this, GetPhotoFromServerActivity.class);
            startActivity(intent);
        }else if (view == pickGoodsButton){
//            Intent intent = new Intent(StockPartMainActivity.this, PickGoodsActivity.class);
            Intent intent = new Intent(StockPartMainActivity.this, PickGoodsNewShowActivity.class);
            startActivity(intent);
        }else if (view == freezeRecordButton){
            Intent intent = new Intent(StockPartMainActivity.this, FreezeRecordActivity.class);
            startActivity(intent);
        }else if (view == getSendInfoButton){
//            Intent intent = new Intent(StockPartMainActivity.this, GetSendInfoActivity.class);
//            startActivity(intent);
        }else if (view == stockInCompany29Button){
            Intent intent = new Intent(StockPartMainActivity.this,StockInZhuanKouActivity.class);
            startActivity(intent);

        }else if (view == logisticsReceiveManageNewButton){
            Intent intent = new Intent(StockPartMainActivity.this, NewLogisticsManageActivity.class);
            startActivity(intent);

        }else if (view == logisticsIncomeCheckButton){
            // codex by john 2026-09-10 10:52 - 物流来料检索
            Intent intent = new Intent(StockPartMainActivity.this, LogisticsIncomeCheckActivity.class);
            startActivity(intent);

        }else if (view == freezeFeedButton){
            // codex by john 2026-09-16 16:04 - 冻结投料
            Intent intent = new Intent(StockPartMainActivity.this, FreezeFeedActivity.class);
            startActivity(intent);

        }else if (view == pendingWarehousePickingButton){
            // codex by john 2026-11-12 - 来料待入库拣货
            Intent intent = new Intent(StockPartMainActivity.this, PendingWarehousePickingActivity.class);
            startActivity(intent);

        }else if (view == itemUsageLineQueryButton){
            // codex by john 2026-11-12 - 物料使用线别查询
            Intent intent = new Intent(StockPartMainActivity.this, ItemUsageLineQueryActivity.class);
            startActivity(intent);

        }else if (view == hangzhouStocktakeButton){
            Intent intent = new Intent(StockPartMainActivity.this, HangzhouStocktakeMainActivity.class);
            startActivity(intent);

        }

    }

    /**
     * 自制成品，与在制品共用一个页面，区别在于type不同
     */
    private void selfProduct() {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先登录", Toast.LENGTH_LONG).show();
        } else {
            Intent intent = new Intent(StockPartMainActivity.this, StockCheckPartInvActivity.class);
            intent.putExtra(IntentConstant.Intent_Extra_check_self_product, true);
            intent.putExtra("Ac_Type", 2);

            startActivity(intent);
        }
    }

    private void workLineIn() {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先登录", Toast.LENGTH_LONG).show();
        } else {
            Intent intent = new Intent(StockPartMainActivity.this, PartWorkLinePutActivity.class);
            startActivity(intent);
        }
    }

    private void partStockCheck(boolean fromZaiZhiPin) {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先登录", Toast.LENGTH_LONG).show();
        } else {
            Intent intent = new Intent(StockPartMainActivity.this, StockCheckPartInvActivity.class);
            intent.putExtra("Ac_Type", 1);
            intent.putExtra(IntentConstant.Intent_Extra_check_from_zaizhipin, fromZaiZhiPin);
            intent.putExtra(IntentConstant.Intent_Extra_check_part, true);
            startActivity(intent);
        }
    }

    private void partStockCheckNew() {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先登录", Toast.LENGTH_LONG).show();
        } else {
            // 2026-10-29 john：零件盘点（新）改走最新 V2/V3 _New 页面。
            Intent intent = new Intent(StockPartMainActivity.this, StockCheckPartInvCommonNewActivity.class);
            intent.putExtra("Ac_Type", 1);
            intent.putExtra(IntentConstant.Intent_Extra_check_part, true);
            startActivity(intent);
        }
    }

    private void partStockIn() {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先登录", Toast.LENGTH_LONG).show();
        } else {
            Intent intent = new Intent(StockPartMainActivity.this, StockQueryPartActivity.class);
            startActivity(intent);

        }
    }

    private void completeProduct() {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先登录", Toast.LENGTH_LONG).show();
        } else {
            Intent intent = new Intent(StockPartMainActivity.this, StockQueryProductActivity.class);
            startActivity(intent);
        }
    }

    private void departMentIn() {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先登录", Toast.LENGTH_LONG).show();
        } else {
            Intent intent = new Intent(StockPartMainActivity.this, StockPartDepartmentInActivity.class);
            startActivity(intent);
        }
    }

    private void freezeStock() {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先扫描职工二维码登录", Toast.LENGTH_LONG).show();
        } else {
            Intent intent = new Intent(StockPartMainActivity.this, StockFreezeActivity.class);
            startActivity(intent);
        }
    }

    private void moveStockArea() {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先扫描职工二维码登录", Toast.LENGTH_LONG).show();
        } else {
            Intent intent = new Intent(StockPartMainActivity.this, StockPartMoveActivity.class);
            startActivity(intent);
        }
    }

    private void makingProductCheck() {
        partStockCheck(true);
    }

    private void returnToWC() {
        if (userInfo == null) {
            Toast.makeText(StockPartMainActivity.this, "请先登录", Toast.LENGTH_LONG).show();
        } else {
            Intent intent = new Intent(StockPartMainActivity.this, StockReworkWCActivity.class);
            startActivity(intent);
        }
    }

    /**
     * codex by john 2026-11-21 - 按人员功能按钮结果隐藏零件仓菜单。
     * 策略未启用或没有成功缓存时保持原菜单。
     */
    private void applyMobileFeaturePermissions() {
        int hrId = UserSingleton.get().getHRID();
        if (!MobileFeaturePermissionStore.isPolicyEnabled(hrId)) {
            return;
        }
        applyPartFeature(scanToStockButton, WarehouseMenuRegistry.MENU_PART_STOCK_IN);
        applyPartFeature(scanToStockWithDateButton, WarehouseMenuRegistry.MENU_PART_STOCK_IN_WITH_DATE);
        applyPartFeature(productSupplyButton, WarehouseMenuRegistry.MENU_PART_PRODUCT_SUPPLY);
        applyPartFeature(returnWCButton, WarehouseMenuRegistry.MENU_PART_REWORK_OUT);
        applyPartFeature(moveStockAreaButton, WarehouseMenuRegistry.MENU_PART_MOVE);
        applyPartFeature(freezeStockButton, WarehouseMenuRegistry.MENU_PART_FREEZE);
        applyPartFeature(departMentInButton, WarehouseMenuRegistry.MENU_PART_DEPARTMENT_PICK);
        applyPartFeature(completeProductButton, WarehouseMenuRegistry.MENU_PART_PRODUCT_QUERY);
        applyPartFeature(partStockInButton, WarehouseMenuRegistry.MENU_PART_QUERY);
        applyPartFeature(makingProductButton, WarehouseMenuRegistry.MENU_PART_WIP_CHECK);
        applyPartFeature(partStockCheckButton, WarehouseMenuRegistry.MENU_PART_CHECK);
        applyPartFeature(partStockCheckNewButton, WarehouseMenuRegistry.MENU_PART_CHECK_NEW);
        applyPartFeature(hangzhouStocktakeButton, WarehouseMenuRegistry.MENU_PART_CHECK_NEW);
        applyPartFeature(selfProductButton, WarehouseMenuRegistry.MENU_PART_SELF_PRODUCT_CHECK);
        applyPartFeature(lookQRButton, WarehouseMenuRegistry.MENU_PART_LOOK_QR);
        applyPartFeature(workLineInButton, WarehouseMenuRegistry.MENU_PART_WORKLINE_PICK);
        applyPartFeature(innerSaleOutButton, WarehouseMenuRegistry.MENU_PART_INNER_SALE_OUT);
        applyPartFeature(buPlanGoodsButton, WarehouseMenuRegistry.MENU_PART_PLAN_GOODS);
        applyPartFeature(supplierReturnGoodsButton, WarehouseMenuRegistry.MENU_PART_SUPPLIER_RETURN);
        applyPartFeature(selfProductReturnGoodsButton, WarehouseMenuRegistry.MENU_PART_SELF_RETURN);
        applyPartFeature(sendGoodsManageButton, WarehouseMenuRegistry.MENU_PART_SEND_GOODS);
        applyPartFeature(logisticsReceiveButton, WarehouseMenuRegistry.MENU_PART_LOGISTICS_RECEIVE);
        applyPartFeature(logisticsReceiveManageNewButton, WarehouseMenuRegistry.MENU_PART_LOGISTICS_RECEIVE_NEW);
        applyPartFeature(packPackageButton, WarehouseMenuRegistry.MENU_PART_PACK);
        applyPartFeature(unpackPackageButton, WarehouseMenuRegistry.MENU_PART_UNPACK);
        applyPartFeature(photoCameraButton, WarehouseMenuRegistry.MENU_PART_PHOTO);
        applyPartFeature(scanIstButton, WarehouseMenuRegistry.MENU_PART_SCAN_IST);
        applyPartFeature(findMoveRecordButton, WarehouseMenuRegistry.MENU_PART_MOVE_RECORD);
        applyPartFeature(partAllocateSameCompanyButton, WarehouseMenuRegistry.MENU_PART_ALLOCATE_INNER_COMPANY);
        // 接收方可以是普通车间；只有样件车间显示发出入口，服务器还会复核。
        applyPartFeature(sampleTransferInButton, WarehouseMenuRegistry.MENU_PART_ALLOCATE_INNER_COMPANY);
        String currentBuName = UserSingleton.get().getUserInfo().getBu_Name();
        boolean sampleBu = currentBuName != null
                && (currentBuName.contains("样件") || currentBuName.contains("样品"));
        if (sampleBu) {
            applyPartFeature(sampleTransferOutButton, WarehouseMenuRegistry.MENU_PART_ALLOCATE_INNER_COMPANY);
        } else {
            sampleTransferOutButton.setVisibility(View.INVISIBLE);
        }
        applyPartFeature(getPictureButton, WarehouseMenuRegistry.MENU_PART_GET_PICTURE);
        applyPartFeature(pickGoodsButton, WarehouseMenuRegistry.MENU_PART_PICK_GOODS);
        applyPartFeature(freezeRecordButton, WarehouseMenuRegistry.MENU_PART_FREEZE_RECORD);
        applyPartFeature(getSendInfoButton, WarehouseMenuRegistry.MENU_PART_SEND_INFO);
        applyPartFeature(stockInCompany29Button, WarehouseMenuRegistry.MENU_PART_COMPANY29);
        applyPartFeature(logisticsIncomeCheckButton, WarehouseMenuRegistry.MENU_PART_LOGISTICS_INCOME_CHECK);
        applyPartFeature(freezeFeedButton, WarehouseMenuRegistry.MENU_PART_FREEZE_FEED);
        applyPartFeature(pendingWarehousePickingButton, WarehouseMenuRegistry.MENU_PART_PENDING_WAREHOUSE_PICKING);
        applyPartFeature(itemUsageLineQueryButton, WarehouseMenuRegistry.MENU_PART_ITEM_USAGE_LINE_QUERY);
    }

    private void applyPartFeature(Button button, String featureCode) {
        if (button == null) {
            return;
        }
        boolean visible = MobileFeaturePermissionStore.isFeatureAllowed(
                UserSingleton.get().getHRID(),
                WarehouseMenuRegistry.MODULE_PART,
                featureCode);
        button.setVisibility(visible ? View.VISIBLE : View.GONE);

        if (button.getParent() instanceof ViewGroup) {
            ViewGroup row = (ViewGroup) button.getParent();
            int buttonIndex = row.indexOfChild(button);
            if (buttonIndex > 0 && row.getChildAt(buttonIndex - 1) instanceof ImageView) {
                row.getChildAt(buttonIndex - 1).setVisibility(visible ? View.VISIBLE : View.GONE);
            }
            boolean rowHasVisibleButton = false;
            for (int i = 0; i < row.getChildCount(); i++) {
                View child = row.getChildAt(i);
                if (child instanceof Button && child.getVisibility() == View.VISIBLE) {
                    rowHasVisibleButton = true;
                    break;
                }
            }
            row.setVisibility(rowHasVisibleButton ? View.VISIBLE : View.GONE);
        }
    }
}
