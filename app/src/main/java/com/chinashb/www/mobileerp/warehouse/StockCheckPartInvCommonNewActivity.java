package com.chinashb.www.mobileerp.warehouse;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.StateListDrawable;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.chinashb.www.mobileerp.BaseActivity;
import com.chinashb.www.mobileerp.R;
import com.chinashb.www.mobileerp.adapter.AdapterProInv;
import com.chinashb.www.mobileerp.basicobject.ProductsEntity;
import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.bean.ProductWarehouseListBean;
import com.chinashb.www.mobileerp.bean.ProductWarehouseOptionBean;
import com.chinashb.www.mobileerp.commonactivity.CustomScannerActivity;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.JsonUtil;
import com.chinashb.www.mobileerp.utils.TextWatcherImpl;
import com.chinashb.www.mobileerp.utils.ToastUtil;
import com.chinashb.www.mobileerp.widget.TitleLayoutManagerView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

/**
 * 零件盘点（新）
 *
 * 2026-10-29 john
 * 按《仓库盘点Android-WebService接口与开发流程.md》实现：
 * 1. 范围先定 V2 _New：草稿作业、扫描范围、查看范围。
 * 2. 现场盘点 V3 _New：作业/盘点表、扫描库位、解析物料、保存、完成。
 */
public class StockCheckPartInvCommonNewActivity extends BaseActivity {
    private static final String TASK_CODE_MODE_AUTO = "AutoByLocation";
    private static final String TASK_CODE_MODE_REQUIRED = "Required";
    private static final String TASK_CODE_MODE_DEFAULT = "Default";
    // 暂停大盘自动分配任务号，保留原代码供后续恢复；实体任务码仍用原服务端校验。
    private static final boolean AUTO_TASK_ASSIGNMENT_ENABLED = false;
    // 有回车后缀时立即提交；无后缀的扫码枪等整串输入稳定后再解析。
    private static final long SCANNER_IDLE_MS = 200L;
    private final Runnable pendingScannerInput = this::submitScannerInput;

    private TitleLayoutManagerView titleLayoutManagerView;
    private Button btnSelectCheckFile;
    private Button btnScanIst;
    private Button btnScanItem;
    private Button btnCommit;
    private Button btnCal;
    private EditText inputEditText;
    private EditText etN;
    private EditText etPN;
    private EditText etDQ;
    private EditText etRemark;
    private EditText etManualLotNo;
    private TextView realQtyTextView;
    private TextView tvIst;
    private TextView tvERPIst;
    private TextView tvItemCode;
    private TextView tvItemName;
    private TextView tvManuLotno;
    private TextView tvBookInventory;
    private EditText searchEditText;
    private Button searchButton;
    private View originalDataLayout;
    private View productSearchLayout;
    private RecyclerView productSearchRecyclerView;
    private List<ProductsEntity> productsEntityList;

    private Button btnSelectDraftSession;
    private Button btnScanScope;
    private Button btnViewScope;
    private Button btnCompleteLocation;
    private Button btnRefreshLocation;
    private TextView tvScopeSession;
    private TextView tvInventorySession;
    private TextView tvTaskInfo;
    private TextView tvRecords;
    private TextView warehouseContextTextView;
    private Button selectWarehouseButton;
    private Button taskModeSwitchButton;
    private Button advancedScanTaskButton;
    private Button advancedFinalizeLabelsButton;
    private Button advancedCompleteLocationButton;
    private Button advancedJobListButton;
    private Button advancedWorkbenchButton;
    private Button advancedResultButton;
    private Button advancedCloseJobButton;
    private Button advancedReopenButton;
    private Button advancedCorrectButton;
    private Button advancedVoidButton;
    private Button advancedRefreshLocationButton;
    private Button advancedSearchJobButton;
    private List<ProductWarehouseOptionBean> productWarehouseOptions;

    private int acType = 1;
    // 表的实际盘点类型只用于展示，SOAP请求仍使用作业/仓库归属的acType。
    private int workshopBoardType;
    private int buId;
    private int warehouseId;
    private boolean warehouseQueryRunning;
    private boolean openJobsAfterWarehouse;

    private long scopeSessionId;
    private String scopeSessionName = "";
    private boolean scopeEditable;

    private long countSessionId;
    private String countSessionName = "";
    private long ciId;
    private int purpose;

    private long countUnitId;
    private int compareMode;
    private boolean canInput;
    private long istId;
    private long subIstId;
    private String locationBarcode = "";
    private String locationStateVersion = "";
    private String sessionStateVersion = "";
    private long labelCiId;
    private int taskNo;
    private int countCategory;
    private int sessionStatus;
    private int jobQueryVersion;
    private List<JSONObject> currentRecords = new ArrayList<>();
    private List<JSONObject> currentItems = new ArrayList<>();
    private final Set<String> savedItemScanSet = new HashSet<>();
    private String pendingSaveRequestId;
    private String pendingCompleteRequestId;

    private long itemId;
    private long ivId;
    private long psId;
    private long productId;
    private long lotId;
    private long statusId;
    private String itemScanX = "";
    private String suggestedPerPackage = "";

    private String scanFor = "";
    private boolean legacyTaskScanRequired;
    private String taskCodeMode = TASK_CODE_MODE_AUTO;
    private boolean serverTaskCodeModeExplicit;
    private boolean manualTaskModeOverride;
    private boolean needsLocationForPolicy;
    private String pendingBindLocationBarcode = "";
    private String pendingBindRequestId = "";
    private boolean isProcessingScan;
    private boolean isSaving;
    private boolean isCompleting;
    // 通用盘点首扫确认的表名；作业号和表号沿用已保存的页面状态。
    private String taskFirstSheetName = "";
    // 只在零件盘点入口识别注塑；确认后 acType 改为任务所属账类，入口标识不随之改变。
    private boolean injectionStocktake;
    private boolean financeStocktake;
    private long financeLineId;
    // The newer SOAP contract returns the actual task account, not a legacy entry alias.
    private static final int REAL_TASK_SCOPE_VERSION = 2;
    private boolean financeLocationMismatch;
    private boolean financeUnmatchedLabel;
    private JSONObject workshopRecord;
    private String workshopLocationBarcode = "";
    private String workshopNewLabel = "";
    private boolean firstReviewAccepted;
    private String reviewPayload = "";
    private String reviewRequestId = "";

    // 财务和普通员工共用同一个盘点页面；门菜单只选择零件或成品，不授予权限。
    public static boolean openForFinance(android.app.Activity activity, int accountType) {
        if (!isFinanceBu()) {
            return false;
        }
        Intent intent = new Intent(activity, StockCheckPartInvCommonNewActivity.class);
        intent.putExtra("Ac_Type", accountType);
        activity.startActivity(intent);
        return true;
    }

    private static boolean isFinanceBu() {
        if (UserSingleton.get().hasAndroidEntryContext()) {
            return UserSingleton.get().isAndroidFinanceEntry();
        }
        if (UserSingleton.get().getUserInfo() == null) {
            return false;
        }
        String buName = UserSingleton.get().getUserInfo().getBu_Name();
        return buName != null && buName.contains("财务");
    }

    private WsResult callFinanceV3(String action, JSONObject json) throws JSONException {
        UserSingleton user = UserSingleton.get();
        // 首扫不传虚拟财务BU，服务端按已登录财务所属公司解析标签的实际BU。
        if ("V3Task".equals(action) && ciId <= 0) {
            json.put("Bu_ID", 0);
        }
        if (user.isAndroidFinanceEntry() && user.getUserInfo() != null) {
            json.put("FinanceCompany_ID", user.getUserInfo().getCompany_ID());
        }
        String token = user.getFinanceStocktakeToken();
        if (TextUtils.isEmpty(token)) {
            WsResult failure = new WsResult();
            failure.setResult(false);
            String error = user.getFinanceStocktakeError();
            failure.setErrorInfo(user.isFinanceStocktakePending() ? "正在连接，请稍后重扫任务码"
                    : (TextUtils.isEmpty(error) ? "本次登录未取得抽盘会话，请重新登录后扫码" : error));
            return failure;
        }
        return WebServiceUtil.callFinanceStocktake(getApplicationContext(), action, token, json.toString());
    }
    // 记住本页同一张表最近校验通过的库位码，不沿用上一任务的单元、版本或权限。
    private String injectionLocationBarcode = "";
    private String injectionLocationName = "";
    // 只比较本页已完成的同表任务；扫码或确认后尚未提交，不能作为下一次的基准。
    private int lastCompletedTaskNo;
    private String lastProcessedBarcode;
    private long lastProcessedBarcodeTime;
    private int savedItemCountInLocation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_check_part_inv);
        bindView();
        addMaterialEntryControls();
        setButtonClick();
        getExtras();
        addTopControls();
        restoreInstanceState(savedInstanceState);
        if (usesTaskFirstEntry()) {
            if (ciId <= 0) {
                scanFor = "Task";
            }
            updateInventorySessionText();
            requestScannerInputFocus();
        } else if (usesWarehouseOptions() && warehouseId <= 0) {
            queryProductWarehouses();
        }
    }


    private void getExtras() {
        financeStocktake = !isHangzhouMode() && isFinanceBu();
        if (isHangzhouMode()) {
            buId = HangzhouStocktakeMainActivity.STOCKTAKE_BU_ID;
            acType = HangzhouStocktakeMainActivity.STOCKTAKE_AC_TYPE;
        } else {
            acType = getIntent().getIntExtra("Ac_Type", 1);
            buId = UserSingleton.get().getUserInfo() == null ? 0 : UserSingleton.get().getUserInfo().getBu_ID();
            if (acType == 1 && UserSingleton.get().getUserInfo() != null) {
                String buName = UserSingleton.get().getUserInfo().getBu_Name();
                injectionStocktake = buName != null && buName.contains("注塑");
            }
        }
        resetTaskCodeModeToLocalDefault();
        // 新版现场盘点只保留扫描物料和无标签录入；库存搜索与录入是两个流程。
        findViewById(R.id.check_inv_search_layout).setVisibility(View.GONE);
        findViewById(R.id.check_part_inv_product_serarch_data_layout).setVisibility(View.GONE);
        if (titleLayoutManagerView != null) {
            titleLayoutManagerView.setTitle(isHangzhouMode()
                    ? "杭州胜华波盘点 - 物控仓"
                    : (acType == 2 ? "成品统一盘点（新）" : "零件盘点（新）")
                            + (financeStocktake ? " · 财务抽盘" : ""));
        }
    }

    private boolean isHangzhouMode() {
        return getIntent().getBooleanExtra("Hangzhou_Mode", false);
    }

    private boolean usesTaskFirstEntry() {
        return !isHangzhouMode();
    }

    // 通用入口和杭州都按各自的BU和账类读取有效账本；不从入口传入仓库ID。
    private boolean usesWarehouseOptions() {
        return acType == 1 || acType == 2;
    }

    private String warehouseTypeName() {
        return acType == 2 ? "成品仓" : "零件仓";
    }

    private void updateWarehouseContext() {
        if (warehouseContextTextView == null) {
            return;
        }
        String inventoryScope = ciId > 0 ? workshopBoardLabel(workshopBoardType) : "";
        if (inventoryScope.isEmpty()) {
            inventoryScope = "账类：" + (injectionStocktake && ciId <= 0 ? "扫任务码确定" : acTypeName(acType));
        }
        String text = inventoryScope + "  BU：" + buId;
        text += warehouseId > 0 ? "  仓库ID：" + warehouseId : "  仓库：未选择";
        warehouseContextTextView.setText(text);
    }

    private void queryProductWarehouses() {
        if (warehouseQueryRunning) {
            return;
        }
        warehouseQueryRunning = true;
        new ProductWarehouseQueryAsyncTask().execute();
    }

    private boolean ensureWarehouseReady() {
        if (warehouseId > 0) {
            return true;
        }
        if (usesWarehouseOptions()) {
            openJobsAfterWarehouse = true;
            queryProductWarehouses();
        } else {
            ToastUtil.showFailureShort("未取得盘点仓库，请返回盘点入口重新选择");
        }
        return false;
    }

    private void showProductWarehouseDialog(List<ProductWarehouseOptionBean> options) {
        if (options == null) {
            openJobsAfterWarehouse = false;
            ToastUtil.showFailureShort("查询盘点仓库失败，请重试或联系管理员");
            return;
        }

        List<ProductWarehouseOptionBean> uniqueOptions = new ArrayList<>();
        List<Long> ambiguousWarehouseIds = new ArrayList<>();
        for (ProductWarehouseOptionBean option : options) {
            if (option == null || option.getBuId() != buId || option.getAcType() != acType
                    || option.getWarehouseId() <= 0 || option.getWarehouseId() > Integer.MAX_VALUE) {
                continue;
            }
            boolean duplicated = false;
            for (ProductWarehouseOptionBean exist : uniqueOptions) {
                if (exist.getWarehouseId() == option.getWarehouseId()
                        && exist.getAcBookId() == option.getAcBookId()) {
                    duplicated = true;
                    break;
                }
            }
            if (!duplicated) {
                uniqueOptions.add(option);
            }
            for (ProductWarehouseOptionBean other : uniqueOptions) {
                if (other.getWarehouseId() == option.getWarehouseId()
                        && other.getAcBookId() != option.getAcBookId()
                        && !ambiguousWarehouseIds.contains(option.getWarehouseId())) {
                    ambiguousWarehouseIds.add(option.getWarehouseId());
                    break;
                }
            }
        }

        if (!ambiguousWarehouseIds.isEmpty()) {
            StringBuilder message = new StringBuilder("以下仓库挂接多本同类有效账本，请联系管理员核对：");
            for (Long warehouseIdValue : ambiguousWarehouseIds) {
                message.append("\n仓库ID ").append(warehouseIdValue);
            }
            ToastUtil.showFailureLong(message.toString());
        }

        final List<ProductWarehouseOptionBean> selectableOptions = new ArrayList<>();
        for (ProductWarehouseOptionBean option : uniqueOptions) {
            if (!ambiguousWarehouseIds.contains(option.getWarehouseId())) {
                selectableOptions.add(option);
            }
        }
        if (selectableOptions.isEmpty()) {
            openJobsAfterWarehouse = false;
            if (ambiguousWarehouseIds.isEmpty()) {
                ToastUtil.showFailureLong("未查到当前车间可用的" + warehouseTypeName()
                        + "，请核对有效账本、仓库挂接和盘点权限");
            }
            return;
        }
        if (selectableOptions.size() == 1) {
            selectProductWarehouse(selectableOptions.get(0));
            return;
        }

        String[] names = new String[selectableOptions.size()];
        for (int i = 0; i < selectableOptions.size(); i++) {
            ProductWarehouseOptionBean option = selectableOptions.get(i);
            names[i] = option.getWarehouseName() + " / " + option.getAccountName()
                    + "\n仓库ID：" + option.getWarehouseId()
                    + "  账本ID：" + option.getAcBookId();
        }
        new AlertDialog.Builder(this)
                .setTitle("选择" + warehouseTypeName())
                .setItems(names, (dialog, which) ->
                        selectProductWarehouse(selectableOptions.get(which)))
                .setOnCancelListener(dialog -> openJobsAfterWarehouse = false)
                .show();
    }

    private void selectProductWarehouse(ProductWarehouseOptionBean option) {
        if (option == null) {
            return;
        }
        boolean showJobs = openJobsAfterWarehouse || acType == 2;
        openJobsAfterWarehouse = false;
        int selectedWarehouseId = (int) option.getWarehouseId();
        if (selectedWarehouseId == warehouseId) {
            if (showJobs && countSessionId <= 0) {
                new JobQueryAsyncTask("Jobs").execute();
            }
            return;
        }
        warehouseId = selectedWarehouseId;
        updateWarehouseContext();
        countSessionId = 0;
        countSessionName = "";
        ciId = 0;
        purpose = 0;
        countCategory = 0;
        sessionStatus = 0;
        labelCiId = 0;
        taskNo = 0;
        legacyTaskScanRequired = false;
        resetTaskCodeModeToLocalDefault();
        needsLocationForPolicy = false;
        pendingBindLocationBarcode = "";
        pendingBindRequestId = "";
        applyCountCategoryUi();
        resetAllAfterComplete();
        updateTaskInfo();
        updateInventorySessionText();
        updateTaskModeSwitchButton();
        if (showJobs) {
            new JobQueryAsyncTask("Jobs").execute();
        }
    }

    private class ProductWarehouseQueryAsyncTask extends AsyncTask<Void, Void, List<ProductWarehouseOptionBean>> {
        @Override
        protected List<ProductWarehouseOptionBean> doInBackground(Void... voids) {
            try {
                JSONObject json = new JSONObject();
                json.put("Bu_ID", buId);
                json.put("Ac_Type", acType);
                WsResult result = WebServiceUtil.op_CheckInventory_ProductWarehousesV3_New(json.toString());
                if (result == null || !result.getResult() || TextUtils.isEmpty(result.getInfo())) {
                    return null;
                }
                ProductWarehouseListBean bean =
                        JsonUtil.parseJsonToObject(result.getInfo(), ProductWarehouseListBean.class);
                return bean == null ? null : bean.getWarehouses();
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(List<ProductWarehouseOptionBean> options) {
            warehouseQueryRunning = false;
            if (isFinishing() || isDestroyed()) {
                return;
            }
            productWarehouseOptions = options;
            showProductWarehouseDialog(options);
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean("restartReview", workshopRecord != null
                || (financeStocktake && taskNo > 0));
        outState.putString("scanFor", scanFor);
        outState.putBoolean("legacyTaskScanRequired", legacyTaskScanRequired);
        outState.putString("taskCodeMode", taskCodeMode);
        outState.putBoolean("serverTaskCodeModeExplicit", serverTaskCodeModeExplicit);
        outState.putBoolean("manualTaskModeOverride", manualTaskModeOverride);
        outState.putBoolean("needsLocationForPolicy", needsLocationForPolicy);
        outState.putInt("acType", acType);
        outState.putInt("workshopBoardType", workshopBoardType);
        outState.putInt("warehouseId", warehouseId);
        outState.putLong("scopeSessionId", scopeSessionId);
        outState.putString("scopeSessionName", scopeSessionName);
        outState.putBoolean("scopeEditable", scopeEditable);
        outState.putLong("countSessionId", countSessionId);
        outState.putString("countSessionName", countSessionName);
        outState.putLong("ciId", ciId);
        outState.putInt("purpose", purpose);
        outState.putLong("countUnitId", countUnitId);
        outState.putInt("compareMode", compareMode);
        outState.putBoolean("canInput", canInput);
        outState.putString("taskFirstSheetName", taskFirstSheetName);
        if (financeStocktake) {
            outState.putInt("financeTaskBuId", buId);
        }
        outState.putInt("lastCompletedTaskNo", lastCompletedTaskNo);
        outState.putString("injectionLocationBarcode", injectionLocationBarcode);
        outState.putString("injectionLocationName", injectionLocationName);
        outState.putLong("istId", istId);
        outState.putLong("subIstId", subIstId);
        outState.putString("locationBarcode", locationBarcode);
        outState.putString("locationStateVersion", locationStateVersion);
        outState.putString("sessionStateVersion", sessionStateVersion);
        outState.putLong("labelCiId", labelCiId);
        outState.putInt("taskNo", taskNo);
        outState.putInt("countCategory", countCategory);
        outState.putInt("sessionStatus", sessionStatus);
    }

    private void restoreInstanceState(Bundle savedInstanceState) {
        if (savedInstanceState == null) {
            return;
        }
        scanFor = savedInstanceState.getString("scanFor", "");
        legacyTaskScanRequired = savedInstanceState.getBoolean("legacyTaskScanRequired", false);
        taskCodeMode = savedInstanceState.getString("taskCodeMode", TASK_CODE_MODE_AUTO);
        serverTaskCodeModeExplicit = savedInstanceState.getBoolean("serverTaskCodeModeExplicit", false);
        manualTaskModeOverride = savedInstanceState.getBoolean("manualTaskModeOverride", false);
        needsLocationForPolicy = savedInstanceState.getBoolean("needsLocationForPolicy", false);
        acType = savedInstanceState.getInt("acType", acType);
        workshopBoardType = savedInstanceState.getInt("workshopBoardType", 0);
        warehouseId = savedInstanceState.getInt("warehouseId", warehouseId);
        scopeSessionId = savedInstanceState.getLong("scopeSessionId", 0);
        scopeSessionName = savedInstanceState.getString("scopeSessionName", "");
        scopeEditable = savedInstanceState.getBoolean("scopeEditable", false);
        countSessionId = savedInstanceState.getLong("countSessionId", 0);
        countSessionName = savedInstanceState.getString("countSessionName", "");
        ciId = savedInstanceState.getLong("ciId", 0);
        if (financeStocktake) {
            buId = savedInstanceState.getInt("financeTaskBuId", buId);
        }
        taskFirstSheetName = savedInstanceState.getString("taskFirstSheetName", "");
        lastCompletedTaskNo = savedInstanceState.getInt("lastCompletedTaskNo", 0);
        if (injectionStocktake && ciId > 0) {
            injectionLocationBarcode = savedInstanceState.getString("injectionLocationBarcode", "");
            injectionLocationName = savedInstanceState.getString("injectionLocationName", "");
        }
        updateWarehouseContext();
        purpose = savedInstanceState.getInt("purpose", 0);
        countUnitId = savedInstanceState.getLong("countUnitId", 0);
        compareMode = savedInstanceState.getInt("compareMode", 0);
        canInput = savedInstanceState.getBoolean("canInput", false);
        istId = savedInstanceState.getLong("istId", 0);
        subIstId = savedInstanceState.getLong("subIstId", 0);
        locationBarcode = savedInstanceState.getString("locationBarcode", "");
        locationStateVersion = savedInstanceState.getString("locationStateVersion", "");
        sessionStateVersion = savedInstanceState.getString("sessionStateVersion", "");
        labelCiId = savedInstanceState.getLong("labelCiId", 0);
        taskNo = savedInstanceState.getInt("taskNo", 0);
        countCategory = savedInstanceState.getInt("countCategory", 0);
        if (savedInstanceState.getBoolean("restartReview")) {
            resetAllAfterComplete();
            clearTaskCodeState();
            scanFor = "Task";
        }
        if (!AUTO_TASK_ASSIGNMENT_ENABLED && countCategory == 1 && !legacyTaskScanRequired) {
            // 旧自动分配的界面状态不能充当本次已经实扫的标签。
            legacyTaskScanRequired = true;
            labelCiId = 0;
            taskNo = 0;
            resetAllAfterComplete();
            scanFor = "Task";
        }
        sessionStatus = savedInstanceState.getInt("sessionStatus", 0);
        applyCountCategoryUi();
        updateTaskInfo();
        updateTaskModeSwitchButton();

        if (!TextUtils.isEmpty(scopeSessionName)) {
            tvScopeSession.setText("已选择：" + scopeSessionName
                    + (scopeEditable ? "（可扫范围）" : "（已启用/结束，仅可查看）"));
        }
        updateInventorySessionText();
    }

    private void bindView() {
        titleLayoutManagerView = findViewById(R.id.stock_check_part_titleLayout);
        btnSelectCheckFile = findViewById(R.id.btn_select_check_inv);
        btnScanIst = findViewById(R.id.btn_select_check_inv_scan_ist);
        btnScanItem = findViewById(R.id.btn_select_check_inv_add_item);
        btnCommit = findViewById(R.id.btn_affirm_qty);
        btnCal = findViewById(R.id.btn_check_inv_cal_qty);
        inputEditText = findViewById(R.id.content_stock_check_part_input_EditeText);
        if (android.os.Build.VERSION.SDK_INT >= 21) {
            inputEditText.setShowSoftInputOnFocus(false);
        }
        etN = findViewById(R.id.et_check_stock_box_n);
        // 共用旧版布局默认有1；只在新版盘点清空，不影响旧程序。
        etN.setText("");
        etPN = findViewById(R.id.et_check_stock_box_pn);
        etDQ = findViewById(R.id.et_check_stock_box_dq);
        etRemark = findViewById(R.id.et_check_stock_box_remark);
        etManualLotNo = findViewById(R.id.et_check_stock_manulotno);
        realQtyTextView = findViewById(R.id.et_check_stock_box_real_qty);
        tvIst = findViewById(R.id.tv_check_stock_ist);
        tvERPIst = findViewById(R.id.tv_check_stock_ist_erp);
        tvItemCode = findViewById(R.id.tv_check_stock_item_code);
        tvItemName = findViewById(R.id.tv_check_stock_item_name);
        tvManuLotno = findViewById(R.id.tv_check_stock_manulotno);
        tvBookInventory = findViewById(R.id.tv_check_stock_box_left_qty);

        btnSelectCheckFile.setText("选择作业/盘点表");
        btnScanIst.setText("扫描库位");
        btnScanItem.setText("扫描物料");
        btnCommit.setText("保存本条");
        btnCal.setText("计算数量");

        searchEditText = findViewById(R.id.check_inv_search_editText);
        searchButton = findViewById(R.id.btn_check_inv_search);
        originalDataLayout = findViewById(R.id.check_part_inv_original_data_layout);
        productSearchLayout = findViewById(R.id.check_part_inv_product_serarch_data_layout);
        productSearchRecyclerView = findViewById(R.id.check_part_inv_product_search_recyclerView);
        productSearchRecyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setButtonClick() {
        btnSelectCheckFile.setOnClickListener(v -> {
            if (isProcessingScan || isSaving || isCompleting) {
                return;
            }
            if (!ensureWarehouseReady()) {
                return;
            }
            // 隐藏搜索入口后也必须能换作业；旧作业失效时不能重复打开旧作业的表单。
            new JobQueryAsyncTask("Jobs").execute();
        });

        btnScanIst.setOnClickListener(v -> {
            if (isProcessingScan || isSaving) {
                return;
            }
            if (ciId <= 0) {
                ToastUtil.showToastShort(usesTaskFirstEntry()
                        ? "下一步：扫描任务码" : "下一步：选择作业和盘点表");
                return;
            }
            if (needsPrintedTask()) {
                ToastUtil.showFailureShort("请先扫描任务码");
                scanFor = "Task";
                initiateScan();
                return;
            }
            if (injectionStocktake && itemId > 0) {
                ToastUtil.showToastShort("请先提交当前物料，再换库位");
                return;
            }
            scanFor = "Location";
            initiateScan();
        });

        btnScanItem.setOnClickListener(v -> {
            if (isProcessingScan || isSaving) {
                return;
            }
            if (needsPrintedTask()) {
                ToastUtil.showFailureShort("请先扫描任务码");
                scanFor = "Task";
                initiateScan();
                return;
            }
            if (canReuseInjectionLocation()) {
                reuseInjectionLocation(() -> initiateScan());
                return;
            }
            if (!canStartItemEntry()) {
                return;
            }
            scanFor = "Item";
            initiateScan();
        });

        btnCommit.setOnClickListener(v -> saveCurrentItem());
        btnCal.setOnClickListener(v -> updateRealQty());
        TextWatcherImpl quantityChanged = new TextWatcherImpl() {
            @Override
            protected void onTextChangedSafe(CharSequence text) {
                realQtyTextView.setText("");
            }
        };
        etN.addTextChangedListener(quantityChanged);
        etPN.addTextChangedListener(quantityChanged);
        etDQ.addTextChangedListener(quantityChanged);

        searchButton.setOnClickListener(v -> {
            String keyword = searchEditText.getText().toString().trim();
            if (TextUtils.isEmpty(keyword)) {
                ToastUtil.showFailureShort("请输入Item_ID、PS_ID或物料名称");
                return;
            }
            new QueryProductStockAsyncTask().execute(keyword);
        });

        inputEditText.addTextChangedListener(new TextWatcherImpl() {
            @Override
            protected void onTextChangedSafe(CharSequence text) {
                inputEditText.removeCallbacks(pendingScannerInput);
                if (!TextUtils.isEmpty(text)) {
                    inputEditText.postDelayed(pendingScannerInput, SCANNER_IDLE_MS);
                }
            }
        });
        inputEditText.setOnEditorActionListener((view, action, event) -> {
            if (event != null && event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER) {
                if (event.getAction() == android.view.KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                    submitScannerInput();
                }
                return true;
            }
            if (event == null && (action == android.view.inputmethod.EditorInfo.IME_ACTION_DONE
                    || action == android.view.inputmethod.EditorInfo.IME_NULL)) {
                submitScannerInput();
                return true;
            }
            return false;
        });
        inputEditText.setOnKeyListener((view, key, event) -> {
            // 部分PDA用Tab结束条码；消费后缀，不让焦点跳到数量或备注框。
            if (key != android.view.KeyEvent.KEYCODE_TAB) {
                return false;
            }
            if (event.getAction() == android.view.KeyEvent.ACTION_DOWN && event.getRepeatCount() == 0) {
                submitScannerInput();
            }
            return true;
        });
    }

    private void addMaterialEntryControls() {
        // 共用旧布局只在新版页面重排。扫物料和无标签录入放在扫码输入框下方。
        LinearLayout scanButtons = (LinearLayout) btnScanItem.getParent();
        LinearLayout inputSection = (LinearLayout) inputEditText.getParent();
        scanButtons.removeView(btnScanItem);

        LinearLayout itemActions = new LinearLayout(this);
        itemActions.setOrientation(LinearLayout.HORIZONTAL);
        itemActions.addView(btnScanItem, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button manualItemButton = createSmallButton("输入 Item_ID", v -> showItemSearchDialog());
        manualItemButton.setTextSize(android.util.TypedValue.COMPLEX_UNIT_PX, btnScanItem.getTextSize());
        itemActions.addView(manualItemButton);
        inputSection.addView(itemActions, inputSection.indexOfChild(inputEditText) + 1,
                new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT));
    }

    private void addTopControls() {
        android.view.ViewGroup root = (android.view.ViewGroup) titleLayoutManagerView.getParent();
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(8, 4, 8, 4);

        warehouseContextTextView = new TextView(this);
        warehouseContextTextView.setPadding(8, 4, 8, 4);
        updateWarehouseContext();
        panel.addView(warehouseContextTextView);

        // 零件仓按 BU 查有效账本：唯一时自动选，多仓时沿用原选择弹框。
        if (acType == 2 && !usesTaskFirstEntry()) {
            selectWarehouseButton = new Button(this);
            selectWarehouseButton.setText("选择" + warehouseTypeName());
            selectWarehouseButton.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT));
            selectWarehouseButton.setOnClickListener(v -> queryProductWarehouses());
            panel.addView(selectWarehouseButton);
        }

        tvInventorySession = new TextView(this);
        tvInventorySession.setPadding(8, 8, 8, 4);
        allowCompleteJobName(tvInventorySession);
        tvInventorySession.setText("未选择盘点作业/表");
        panel.addView(tvInventorySession);

        tvTaskInfo = new TextView(this);
        tvTaskInfo.setPadding(8, 0, 8, 4);
        tvTaskInfo.setText("任务码：未扫描");
        panel.addView(tvTaskInfo);

        taskModeSwitchButton = new Button(this);
        taskModeSwitchButton.setAllCaps(false);
        taskModeSwitchButton.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        taskModeSwitchButton.setOnClickListener(v -> showTaskModeSwitchDialog());
        panel.addView(taskModeSwitchButton);

        tvRecords = new TextView(this);
        tvRecords.setPadding(8, 0, 8, 4);
        tvRecords.setText("本轮已保存：0条");
        panel.addView(tvRecords);

        // codex by john 2026-11-25 - 恢复显示高级快捷操作
        LinearLayout advancedActionsLayout = new LinearLayout(this);
        advancedActionsLayout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        row1.setGravity(android.view.Gravity.CENTER);
        advancedJobListButton = createSmallButton("作业列表", v -> {
            if (ensureWarehouseReady()) {
                new JobQueryAsyncTask("Jobs").execute();
            }
        });
        row1.addView(advancedJobListButton);
        advancedWorkbenchButton = createSmallButton("工作台", v -> {
            if (countSessionId > 0) {
                new JobQueryAsyncTask("Dashboard").execute();
            }
        });
        row1.addView(advancedWorkbenchButton);
        advancedResultButton = createSmallButton("结果", v -> showResultsViewDialog());
        row1.addView(advancedResultButton);
        advancedCloseJobButton = createSmallButton("结束作业", v -> showCloseJobDialog());
        row1.addView(advancedCloseJobButton);
        advancedActionsLayout.addView(row1);

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.setGravity(android.view.Gravity.CENTER);
        advancedScanTaskButton = createSmallButton("扫任务码", v -> {
            if (isProcessingScan || isSaving) {
                return;
            }
            if (ciId <= 0 && !usesTaskFirstEntry()) {
                ToastUtil.showFailureShort("请先选择盘点表");
                return;
            }
            if (istId > 0 || labelCiId > 0 || taskNo > 0) {
                ToastUtil.showFailureShort("当前盘点已开始，不能切换任务码模式");
                return;
            }
            if (!AUTO_TASK_ASSIGNMENT_ENABLED) {
                scanFor = "Task";
                initiateScan();
                return;
            }
            if (serverTaskCodeModeExplicit) {
                if (taskModeIsAuto()) {
                    ToastUtil.showFailureShort("服务端已指定免扫任务码");
                    return;
                }
                scanFor = "Task";
                initiateScan();
                return;
            }
            applyManualTaskCodeMode(TASK_CODE_MODE_REQUIRED);
            scanFor = "Task";
            initiateScan();
        });
        row2.addView(advancedScanTaskButton);
        advancedFinalizeLabelsButton = createSmallButton("结束贴号", v -> showFinalizeLabelsDialog());
        row2.addView(advancedFinalizeLabelsButton);
        advancedReopenButton = createSmallButton("重新盘点", v -> showReopenDialog());
        row2.addView(advancedReopenButton);
        advancedActionsLayout.addView(row2);

        LinearLayout row3 = new LinearLayout(this);
        row3.setOrientation(LinearLayout.HORIZONTAL);
        row3.setGravity(android.view.Gravity.CENTER);
        advancedCorrectButton = createSmallButton("更正记录", v -> showCorrectDialog());
        row3.addView(advancedCorrectButton);
        advancedVoidButton = createSmallButton("作废记录", v -> showVoidDialog());
        row3.addView(advancedVoidButton);
        advancedActionsLayout.addView(row3);

        LinearLayout row4 = new LinearLayout(this);
        row4.setOrientation(LinearLayout.HORIZONTAL);
        row4.setGravity(android.view.Gravity.CENTER);
        advancedRefreshLocationButton = createSmallButton("刷新库位", v -> refreshLocationResult());
        row4.addView(advancedRefreshLocationButton);
        advancedCompleteLocationButton = createSmallButton("完成库位", v -> completeLocation());
        row4.addView(advancedCompleteLocationButton);
        advancedActionsLayout.addView(row4);

        LinearLayout row5 = new LinearLayout(this);
        row5.setOrientation(LinearLayout.HORIZONTAL);
        row5.setGravity(android.view.Gravity.CENTER);
        advancedSearchJobButton = createSmallButton("搜索作业", v -> showJobSearchDialog());
        row5.addView(advancedSearchJobButton);
        advancedActionsLayout.addView(row5);

        advancedActionsLayout.setVisibility(View.VISIBLE);
        panel.addView(advancedActionsLayout);

        root.addView(panel, 1);
        applyCountCategoryUi();
    }

    // codex by john 2026-11-30 - 大盘与日常共用本页，按 CountCategory 切换按钮和提交文案。
    private void applyCountCategoryUi() {
        boolean isLargeCount = countCategory == 1;
        if (usesTaskFirstEntry()) {
            btnSelectCheckFile.setVisibility(View.GONE);
        }
        if (advancedJobListButton != null) {
            advancedJobListButton.setVisibility(View.GONE);
        }
        if (advancedWorkbenchButton != null) {
            advancedWorkbenchButton.setVisibility(View.GONE);
        }
        if (advancedResultButton != null) {
            advancedResultButton.setVisibility(View.GONE);
        }
        if (advancedCloseJobButton != null) {
            advancedCloseJobButton.setVisibility(View.GONE);
        }
        if (advancedScanTaskButton != null) {
            // 选作业前后都保留任务码入口；能否扫码仍按所选盘点表决定。
            advancedScanTaskButton.setVisibility(View.VISIBLE);
        }
        if (advancedFinalizeLabelsButton != null) {
            advancedFinalizeLabelsButton.setVisibility(View.GONE);
        }
        if (advancedReopenButton != null) {
            advancedReopenButton.setVisibility(View.GONE);
        }
        if (advancedCorrectButton != null) {
            advancedCorrectButton.setVisibility(View.GONE);
        }
        if (advancedVoidButton != null) {
            advancedVoidButton.setVisibility(View.GONE);
        }
        if (advancedRefreshLocationButton != null) {
            advancedRefreshLocationButton.setVisibility(View.GONE);
        }
        if (advancedCompleteLocationButton != null) {
            advancedCompleteLocationButton.setVisibility(View.GONE);
        }
        if (advancedSearchJobButton != null) {
            advancedSearchJobButton.setVisibility(View.GONE);
        }
        if (tvTaskInfo != null) {
            tvTaskInfo.setVisibility(isLargeCount || usesTaskFirstEntry() ? View.VISIBLE : View.GONE);
        }
        updateTaskModeSwitchButton();
        if (btnCommit != null) {
            btnCommit.setText(isLargeCount ? "提交当前物料" : "保存本条");
        }
    }

    private String workshopBoardLabel(int type) {
        switch (type) {
            case 13: return "盘点类型：线边仓原材料";
            case 14: return "盘点类型：线边仓在制品";
            default: return "";
        }
    }

    private String acTypeName(int type) {
        switch (type) {
            case 1: return "零件账";
            case 2: return "成品账";
            case 13: return "线边仓账";
            case 14: return injectionStocktake ? "在制品/半成品账" : "车间仓账";
            case 16: return "组件账";
            default: return "未知账类";
        }
    }

    private Button createSmallButton(String text, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(12);
        button.setAllCaps(false);
        button.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        button.setOnClickListener(listener);
        return button;
    }

    private void requestScannerInputFocus() {
        if (inputEditText == null) {
            return;
        }
        if (android.os.Build.VERSION.SDK_INT >= 21 || getResources().getConfiguration().keyboard
                != android.content.res.Configuration.KEYBOARD_NOKEYS) {
            inputEditText.requestFocus();
        }
    }

    private void initiateScan() {
        clearScannerInput();
        new IntentIntegrator(this).setCaptureActivity(CustomScannerActivity.class).initiateScan();
    }

    private void clearScannerInput() {
        inputEditText.removeCallbacks(pendingScannerInput);
        if (inputEditText.length() != 0) {
            inputEditText.setText("");
        }
    }

    private void submitScannerInput() {
        String barcode = inputEditText.getText().toString();
        // 忙碌、重复及失败时也先消费整帧，不能把它留在输入框和下条拼起来。
        clearScannerInput();
        onScanText(barcode);
    }

    private void onScanText(String text) {
        if (text == null || text.trim().isEmpty()) {
            return;
        }
        text = text.trim();
        if (isProcessingScan || isSaving || isCompleting) {
            ToastUtil.showToastShort("上一条正在处理，请等完成后重新扫码");
            return;
        }
        if (text.indexOf('\n') >= 0 || text.indexOf('\r') >= 0) {
            ToastUtil.showFailureShort("请一次只扫一个码");
            return;
        }
        long now = System.currentTimeMillis();
        if (text.equals(lastProcessedBarcode) && now - lastProcessedBarcodeTime < 1500L) {
            return;
        }
        lastProcessedBarcode = text;
        lastProcessedBarcodeTime = now;
        isProcessingScan = true;
        if (workshopRecord != null && "Location".equals(scanFor)) {
            String kind = detectScanKind(text);
            if ("Task".equals(kind) || "Item".equals(kind)) {
                isProcessingScan = false;
                ToastUtil.showFailureShort("请扫描库位标签");
                return;
            }
            workshopLocationBarcode = text;
            tvERPIst.setText("实扫库位：" + text);
            finishWorkshopReviewScan();
            return;
        }
        if (workshopRecord != null && "Item".equals(scanFor)) {
            String kind = detectScanKind(text);
            if ("Task".equals(kind) || "Location".equals(kind)) {
                isProcessingScan = false;
                ToastUtil.showFailureShort("请扫描物料标签");
                return;
            }
            String previous = workshopRecord.optString("ScanX", "");
            workshopNewLabel = previous.equals(text) ? "" : text;
            tvItemCode.setText(workshopNewLabel.isEmpty() ? previous : "实扫标签：" + text);
            finishWorkshopReviewScan();
            return;
        }
        System.out.println("InventoryScan scanFor=" + scanFor + " text=" + text);

        // 已确认的表不能被其他表的任务码覆盖，即使当前正处于扫库位或物料的步骤。
        if (usesTaskFirstEntry() && ciId > 0 && "Task".equals(detectScanKind(text))) {
            try {
                JSONObject task = parseTaskCode(text);
                if (task != null && task.optLong("LabelCI_ID") != ciId) {
                    isProcessingScan = false;
                    showTaskScopeMismatch();
                    return;
                }
            } catch (JSONException | NumberFormatException e) {
                isProcessingScan = false;
                ToastUtil.showFailureShort("无法识别任务码");
                return;
            }
        }

        if (needsPrintedTask()
                && ("Location".equals(scanFor) || "Item".equals(scanFor))) {
            isProcessingScan = false;
            inputEditText.setText("");
            ToastUtil.showFailureShort("请先扫描任务码");
            return;
        }
        if (injectionStocktake) {
            String kind = detectScanKind(text);
            if ("Location".equals(scanFor) && "Item".equals(kind) && canReuseInjectionLocation()) {
                String itemBarcode = text;
                reuseInjectionLocation(() -> {
                    isProcessingScan = true;
                    resolveItem(itemBarcode);
                });
                return;
            }
            if ("Item".equals(scanFor) && "Location".equals(kind) && itemId <= 0) {
                scanLocation(text);
                return;
            }
        }
        if (!checkScanOrder(text, scanFor)) {
            isProcessingScan = false;
            return;
        }

        if ("Scope".equals(scanFor)) {
            handleScopeScan(text);
        } else if ("Task".equals(scanFor)) {
            handleTaskScan(text);
        } else if ("Location".equals(scanFor)) {
            scanLocation(text);
        } else if ("Item".equals(scanFor)) {
            if (canStartItemEntry()) {
                resolveItem(text);
            } else {
                isProcessingScan = false;
            }
        } else {
            isProcessingScan = false;
            if (countCategory == 1 && TextUtils.isEmpty(scanFor)) {
                ToastUtil.showFailureShort("请先提交当前物料");
            }
        }
    }

    private boolean checkScanOrder(String text, String scanFor) {
        if (TextUtils.isEmpty(scanFor)) {
            if (countCategory == 1) {
                ToastUtil.showFailureShort("请先提交当前物料");
            }
            return false;
        }
        String actualKind = detectScanKind(text);
        if (TextUtils.isEmpty(actualKind)) {
            return true;
        }
        if ("Location".equals(scanFor)) {
            if ("Task".equals(actualKind)) {
                ToastUtil.showFailureShort("顺序错误，当前应先扫描库位");
                return false;
            }
            return true;
        }
        if (!actualKind.equals(scanFor)) {
            String expectedAction;
            if ("Task".equals(scanFor)) {
                expectedAction = "先扫描任务码";
            } else if ("Location".equals(scanFor)) {
                expectedAction = "先扫描库位";
            } else {
                expectedAction = "先扫描物料";
            }
            ToastUtil.showFailureShort("顺序错误，当前应" + expectedAction);
            return false;
        }
        return true;
    }

    private String detectScanKind(String text) {
        if (TextUtils.isEmpty(text)) {
            return "";
        }
        String value = text.trim().toLowerCase();
        if (value.contains("/ic/")
                || (value.contains("ci_id=") && value.contains("no="))) {
            return "Task";
        }
        if (value.contains("sub_ist_id") || value.contains("ist_id=") || value.startsWith("/ist_id/")
                || value.startsWith("/ist/") || value.startsWith("/sub_ist/")
                || value.contains("sub——ist——id") || value.contains("ist——id")
                || value.startsWith("/sub——ist——id/") || value.startsWith("/ist——id/")) {
            return "Location";
        }
        if (value.startsWith("ve/") || value.startsWith("vf/")
                || value.startsWith("vg/") || value.startsWith("v9/")
                || value.startsWith("va/") || value.startsWith("vb/")
                || value.startsWith("vc/")
                || value.startsWith("item")
                || value.startsWith("pallet/") || value.startsWith("oldpallet/")
                || value.startsWith("oldnopallet/")
                || value.startsWith("https://")
                || value.matches("v[a-z0-9]/.*")) {
            return "Item";
        }
        return "";
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null && result.getContents() != null) {
            clearScannerInput();
            requestScannerInputFocus();
            onScanText(result.getContents());
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    protected void onResume() {
        if (getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }
        super.onResume();
    }

    @Override
    protected void onPause() {
        clearScannerInput();
        super.onPause();
    }


    private void handleScopeScan(String barcode) {
        new ScopeScanAsyncTask().execute(barcode);
    }

    private void handleTaskScan(String barcode) {
        if (usesTaskFirstEntry() && ciId <= 0) {
            new FirstTaskScopeAsyncTask().execute(barcode);
            return;
        }
        if (ciId <= 0 || countCategory != 1) {
            isProcessingScan = false;
            ToastUtil.showFailureShort("请先选择使用任务码的盘点表");
            return;
        }
        inputEditText.setText("");
        new TaskLabelResolveAsyncTask().execute(barcode);
    }

    // 任务号是表内序号。5→8 提示跳过 6－7；回扫 4 或连续扫 6 不提示。
    private boolean showTaskGapIfNeeded(int nextTaskNo, Runnable onContinue) {
        if (lastCompletedTaskNo <= 0 || (long) nextTaskNo - lastCompletedTaskNo <= 1) {
            return false;
        }
        int firstSkipped = lastCompletedTaskNo + 1;
        int lastSkipped = nextTaskNo - 1;
        String skipped = firstSkipped == lastSkipped ? String.valueOf(firstSkipped)
                : firstSkipped + " 至 " + lastSkipped;
        new AlertDialog.Builder(this)
                .setTitle("任务号不连续")
                .setMessage("当前任务号：" + nextTaskNo + "\n上一完成任务号：" + lastCompletedTaskNo
                        + "\n本机跳过的任务号：" + skipped + "\n\n这些任务也可能已由同事完成。")
                .setPositiveButton("继续", (dialog, which) -> onContinue.run())
                .setNegativeButton("取消", (dialog, which) -> resumeFirstTaskScan())
                .setOnCancelListener(dialog -> resumeFirstTaskScan())
                .show();
        return true;
    }

    private void selectItem(JSONObject item, String scannedLabel) {
        financeUnmatchedLabel = false;
        financeLineId = financeStocktake ? item.optLong("CII_ID") : 0;
        itemScanX = scannedLabel == null ? "" : scannedLabel;
        itemId = item.optLong("Item_ID", 0);
        ivId = item.optLong("IV_ID", 0);
        psId = item.optLong("PS_ID", 0);
        productId = item.optLong("Product_ID", 0);
        lotId = item.optLong("LotID", 0);
        statusId = item.optLong("Status_ID", 0);
        tvItemCode.setText(item.optString("ItemCode", item.optString("Item_Code", item.optString("Item", ""))));
        String itemName = item.optString("ItemName", item.optString("Item_Name", ""));
        if ((acType == 14 || workshopBoardType == 14) && psId == 0 && productId == 0) {
            itemName += "（未关联账存）";
        }
        tvItemName.setText(itemName);
        String systemLot = item.optString("LotNo", "");
        tvManuLotno.setText(TextUtils.isEmpty(systemLot)
                ? "未指定系统批次" : systemLot + " / LotID " + item.optLong("LotID", 0));
        String inventory = candidateInventory(item);
        tvBookInventory.setText(inventory.isEmpty() ? "......" : inventory);
        etManualLotNo.setText("");
        // 扫码只预填可编辑的每件数量；完整件数、散件和实盘合计仍由现场人员确认。
        etN.setText("");
        suggestedPerPackage = scannedLabel == null ? "" : candidateQuantity(item, "SinglePackageQtySuggested");
        if ("0".equals(suggestedPerPackage) || suggestedPerPackage.startsWith("-")) {
            suggestedPerPackage = "";
        }
        etPN.setText(suggestedPerPackage);
        etDQ.setText("");
        realQtyTextView.setText("");
        etRemark.setText("");
    }

    private String candidateInventory(JSONObject item) {
        return candidateQuantity(item, "InventoryQty");
    }

    private String candidateQuantity(JSONObject item, String key) {
        if (item.isNull(key)) {
            return "";
        }
        try {
            return new BigDecimal(item.getString(key)).stripTrailingZeros().toPlainString();
        } catch (JSONException | NumberFormatException e) {
            return "";
        }
    }

    private void showItemCandidateDialog(List<JSONObject> items, String scannedLabel) {
        String[] names = new String[items.size()];
        for (int i = 0; i < items.size(); i++) {
            JSONObject item = items.get(i);
            long iv = item.optLong("IV_ID", 0);
            long status = item.optLong("Status_ID", 0);
            String statusName = item.optString("StatusName", "").trim();
            names[i] = item.optString("ItemCode", item.optString("Item", ""))
                    + "  " + item.optString("ItemName", "")
                    + "\n版本 " + item.optString("ItemVersion", "")
                    + " (IV " + iv + ")"
                    + "\n状态 " + (statusName.isEmpty() ? String.valueOf(status) : statusName + " (" + status + ")");
            String lot = item.optString("LotNo", "").trim();
            long lotId = item.optLong("LotID", 0);
            if (lotId > 0 || !lot.isEmpty()) {
                names[i] += "\n批次 " + lot + " (LotID " + lotId + ")";
            }
            long ps = item.optLong("PS_ID", 0);
            long product = item.optLong("Product_ID", 0);
            if (ps > 0 || product > 0) {
                names[i] += "\n产品 " + product + "  PS " + ps;
            }
            String inventory = candidateInventory(item);
            if (!inventory.isEmpty()) {
                names[i] += "\nERP库存 " + inventory;
            }
            if (financeStocktake) {
                names[i] += "\n初盘明细 " + item.optLong("CII_ID")
                        + "  标签 " + item.optString("AuditScanCode", "");
            }
        }
        new AlertDialog.Builder(this)
                .setTitle("请核对并选择物料")
                .setItems(names, (dialog, which) -> {
                    selectItem(items.get(which), scannedLabel);
                    requestScannerInputFocus();
                    if (countCategory == 1) {
                        scanFor = "";
                    }
                })
                .setNegativeButton("取消", (dialog, which) -> {
                    resetLocationItemState();
                    requestScannerInputFocus();
                })
                .show();
    }

    private boolean canStartItemEntry() {
        if (ciId <= 0) {
            ToastUtil.showToastShort(usesTaskFirstEntry()
                    ? "下一步：扫描任务码" : "下一步：选择盘点表");
            return false;
        }
        if (needsPrintedTask()) {
            ToastUtil.showToastShort("下一步：扫描任务码");
            return false;
        }
        if (istId <= 0) {
            ToastUtil.showToastShort("下一步：扫描库位");
            return false;
        }
        if (!canInput) {
            ToastUtil.showFailureShort("当前库位不可录入，请核对盘点任务状态");
            return false;
        }
        return true;
    }

    private void showItemSearchDialog() {
        if (workshopRecord != null) {
            ToastUtil.showToastShort("复查换标签请扫描实际物料标签");
            return;
        }
        if (isProcessingScan || isSaving || isCompleting) {
            return;
        }
        if (canReuseInjectionLocation()) {
            reuseInjectionLocation(() -> showItemSearchDialog());
            return;
        }
        if (!canStartItemEntry()) {
            return;
        }
        clearScannerInput();
        final EditText input = new EditText(this);
        input.setHint("输入数字 Item_ID");
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("无标签物料")
                .setView(input)
                .setPositiveButton("查询", null)
                .setNegativeButton("取消", null)
                .create();
        dialog.setOnShowListener(window -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            try {
                String value = input.getText().toString().trim();
                long requestedItemId = Long.parseLong(value);
                if (requestedItemId <= 0) {
                    input.setError("Item_ID 必须是正整数");
                    return;
                }
                // 无标签候选不能继承上一张标签；服务器仍按当前库位、版本和批次核对。
                resetLocationItemState();
                scanFor = "Item";
                new ItemSearchAsyncTask().execute("ID:" + requestedItemId, 0, requestedItemId);
                dialog.dismiss();
            } catch (NumberFormatException e) {
                input.setError("请输入有效的数字 Item_ID");
            }
        }));
        dialog.show();
    }

    private void showJobSearchDialog() {
        if (!ensureWarehouseReady()) {
            return;
        }
        final EditText input = new EditText(this);
        input.setHint("输入作业名称");
        new AlertDialog.Builder(this)
                .setTitle("搜索盘点作业")
                .setView(input)
                .setPositiveButton("查询", (dialog, which) ->
                        new JobQueryAsyncTask("Jobs", input.getText().toString().trim()).execute())
                .setNegativeButton("取消", null)
                .show();
    }

    private void showCreateJobDialog() {
        // codex by john 2026-11-25 - 新建作业改为 PC 端操作，手机端仅选择。
        ToastUtil.showFailureShort("手机端暂不支持新建盘点作业，请在PC端创建后选择");
        return;
        /*
        final EditText nameEdit = new EditText(this);
        nameEdit.setText("仓库盘点作业" + new SimpleDateFormat("yyyy.MM.dd", Locale.getDefault()).format(new Date()));
        final EditText dateEdit = new EditText(this);
        dateEdit.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
        final EditText remarkEdit = new EditText(this);
        remarkEdit.setHint("作业说明");
        final Spinner categorySpinner = new Spinner(this);
        categorySpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"大盘", "日常盘点"}));
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.addView(nameEdit);
        panel.addView(dateEdit);
        panel.addView(remarkEdit);
        panel.addView(categorySpinner);
        new AlertDialog.Builder(this)
                .setTitle("新建盘点作业")
                .setView(panel)
                .setPositiveButton("创建并启动", (dialog, which) ->
                        createJob(nameEdit.getText().toString(), dateEdit.getText().toString(),
                                categorySpinner.getSelectedItemPosition() + 1,
                                remarkEdit.getText().toString()))
                .setNegativeButton("取消", null)
                .show();
        */
    }

    private void showCreateSheetDialog() {
        // codex by john 2026-11-25 - 新建盘点表改为 PC 端操作，手机端仅选择。
        ToastUtil.showFailureShort("手机端暂不支持新建盘点表，请在PC端创建后选择");
        return;
        /*
        if (countSessionId <= 0) {
            ToastUtil.showFailureShort("请先选择盘点作业");
            return;
        }
        final EditText nameEdit = new EditText(this);
        nameEdit.setHint("表名，必填");
        final EditText areaEdit = new EditText(this);
        areaEdit.setHint("责任区域，1-500字");
        final Spinner purposeSpinner = new Spinner(this);
        purposeSpinner.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                new String[]{"正常盘点表", "复核表"}));
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.addView(nameEdit);
        panel.addView(areaEdit);
        panel.addView(purposeSpinner);
        new AlertDialog.Builder(this)
                .setTitle("新建盘点表")
                .setView(panel)
                .setPositiveButton("创建", (dialog, which) -> {
                    String name = nameEdit.getText().toString().trim();
                    String area = areaEdit.getText().toString().trim();
                    if (name.isEmpty()) {
                        ToastUtil.showFailureShort("表名不能为空");
                        return;
                    }
                    if (area.length() < 1 || area.length() > 500) {
                        ToastUtil.showFailureShort("责任区域长度必须为1-500");
                        return;
                    }
                    try {
                        JSONObject json = jobActionBase("CreateSheet", "");
                        json.put("Purpose", purposeSpinner.getSelectedItemPosition());
                        json.put("Name", name);
                        json.put("WorkAreaDescription", area);
                        new JobActionAsyncTask().execute(json.toString());
                    } catch (Exception e) {
                        ToastUtil.showFailureShort("新建盘点表参数错误");
                    }
                })
                .setNegativeButton("取消", null)
                .show();
        */
    }

    private void createJob(String name, String date, int category, String remark) {
        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(date)) {
            ToastUtil.showFailureShort("名称和日期不能为空");
            return;
        }
        try {
            JSONObject json = new JSONObject();
            json.put("Warehouse_ID", warehouseId);
            json.put("Bu_ID", buId);
            json.put("Ac_Type", acType);
            json.put("CountSession_ID", 0);
            json.put("Action", "Create");
            json.put("StateVersion", "");
            json.put("Name", name);
            json.put("Remark", remark);
            json.put("CheckDate", date);
            json.put("CountCategory", category);
            json.put("Reason", "");
            json.put("Request_ID", UUID.randomUUID().toString());
            new JobActionAsyncTask().execute(json.toString());
        } catch (Exception e) {
            ToastUtil.showFailureShort("新建作业参数错误");
        }
    }

    private void showFinalizeLabelsDialog() {
        if (countCategory != 1) {
            ToastUtil.showFailureShort("仅大盘盘点支持结束贴号");
            return;
        }
        if (countSessionId <= 0 || ciId <= 0 || purpose != 0) {
            ToastUtil.showFailureShort("请先选择本人正常盘点表");
            return;
        }
        final EditText input = new EditText(this);
        input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        input.setHint("本表最后贴号，允许0");
        new AlertDialog.Builder(this)
                .setTitle("确认结束贴号")
                .setView(input)
                .setPositiveButton("确认", (dialog, which) -> {
                    int no;
                    try {
                        no = Integer.parseInt(input.getText().toString());
                    } catch (Exception e) {
                        ToastUtil.showFailureShort("请输入非负整数");
                        return;
                    }
                    if (no < 0) {
                        ToastUtil.showFailureShort("结束贴号不能为负数");
                        return;
                    }
                    try {
                        JSONObject json = jobActionBase("FinalizeSheetLabels", "");
                        json.put("CI_ID", ciId);
                        json.put("No", no);
                        new JobActionAsyncTask().execute(json.toString());
                    } catch (Exception e) {
                        ToastUtil.showFailureShort("结束贴号参数错误");
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showCloseJobDialog() {
        if (countSessionId <= 0) {
            ToastUtil.showFailureShort("请先选择作业");
            return;
        }
        final EditText input = new EditText(this);
        input.setHint("结束原因");
        new AlertDialog.Builder(this)
                .setTitle("结束盘点作业")
                .setMessage("未盘点项目不会按零处理；结束前请先查看结果。")
                .setView(input)
                .setPositiveButton("确认结束", (dialog, which) -> {
                    if (TextUtils.isEmpty(input.getText().toString())) {
                        ToastUtil.showFailureShort("请填写结束原因");
                        return;
                    }
                    try {
                        JSONObject json = jobActionBase("Close", input.getText().toString());
                        json.put("ConfirmIncomplete", true);
                        new JobActionAsyncTask().execute(json.toString());
                    } catch (Exception e) {
                        ToastUtil.showFailureShort("结束作业参数错误");
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showReopenDialog() {
        if (countSessionId <= 0 || ciId <= 0) {
            ToastUtil.showFailureShort("请先选择作业和盘点表");
            return;
        }
        final EditText input = new EditText(this);
        input.setHint("重新盘点原因");
        new AlertDialog.Builder(this)
                .setTitle("重新盘点")
                .setMessage("新轮次将替代旧轮次；实盘重开后原复核失效。")
                .setView(input)
                .setPositiveButton("确认", (dialog, which) -> {
                    if (TextUtils.isEmpty(input.getText().toString())) {
                        ToastUtil.showFailureShort("请填写原因");
                        return;
                    }
                    try {
                        JSONObject json = jobActionBase(countCategory == 1 ? "ReopenTask" : "Reopen",
                                input.getText().toString());
                        json.put("CI_ID", ciId);
                        json.put("Purpose", purpose);
                        if (countCategory == 1) {
                            json.put("LabelCI_ID", labelCiId);
                            json.put("No", taskNo);
                        } else {
                            json.put("IST_ID", istId);
                            json.put("Sub_IST_ID", subIstId);
                        }
                        new JobActionAsyncTask().execute(json.toString());
                    } catch (Exception e) {
                        ToastUtil.showFailureShort("重新盘点参数错误");
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showResultsViewDialog() {
        if (countSessionId <= 0) {
            ToastUtil.showFailureShort("请先选择作业");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("结果查询")
                .setItems(new String[]{"进度", "差异结果", "操作记录"}, (dialog, which) -> {
                    String view = which == 0 ? "Progress" : which == 1 ? "Results" : "Operations";
                    new JobQueryAsyncTask(view).execute();
                })
                .show();
    }

    private void showResultInfoDialog(String view, String json) {
        try {
            JSONObject root = new JSONObject(json);
            StringBuilder text = new StringBuilder();
            if ("Progress".equals(view)) {
                appendArray(text, root, "Progress", "任务");
                appendArray(text, root, "Locations", "库位");
            } else if ("Results".equals(view)) {
                appendArray(text, root, "Differences", "差异");
                appendArray(text, root, "ReviewDifference", "复核差异");
                appendArray(text, root, "ReviewComparison", "复核比较");
                appendArray(text, root, "UnitReviewComparison", "轮次复核比较");
                appendArray(text, root, "InventoryComparison", "库存对照");
            } else {
                appendArray(text, root, "Operations", "操作记录");
            }
            new AlertDialog.Builder(this)
                    .setTitle("结果查询 - " + view)
                    .setMessage(text.length() == 0 ? "没有查询到数据" : text.toString())
                    .setPositiveButton("关闭", null)
                    .show();
        } catch (Exception e) {
            ToastUtil.showFailureShort("结果数据解析失败");
        }
    }

    private void appendArray(StringBuilder text, JSONObject root, String key, String title) {
        JSONArray array = root.optJSONArray(key);
        if (array == null) {
            return;
        }
        if (text.length() > 0) {
            text.append("\n");
        }
        text.append(title).append("：\n");
        for (int i = 0; i < array.length(); i++) {
            text.append(array.optJSONObject(i).toString()).append("\n");
        }
    }

    private void showCorrectDialog() {
        showRecordActionDialog(true);
    }

    private void showVoidDialog() {
        showRecordActionDialog(false);
    }

    private void showRecordActionDialog(final boolean correct) {
        if (currentRecords.isEmpty()) {
            ToastUtil.showFailureShort("当前库位没有可操作记录");
            return;
        }
        String[] items = new String[currentRecords.size()];
        for (int i = 0; i < currentRecords.size(); i++) {
            JSONObject record = currentRecords.get(i);
            items[i] = "记录 " + record.optLong("CII_ID", 0)
                    + "  " + record.optString("ItemCode", record.optString("Item", ""))
                    + "  数量 " + record.optString("Qty", "");
        }
        new AlertDialog.Builder(this)
                .setTitle(correct ? "选择要更正的记录" : "选择要作废的记录")
                .setItems(items, (dialog, which) -> {
                    JSONObject record = currentRecords.get(which);
                    showRecordReasonDialog(correct, record);
                })
                .show();
    }

    private void showRecordReasonDialog(final boolean correct, final JSONObject record) {
        final EditText reasonEdit = new EditText(this);
        reasonEdit.setHint("必须填写原因");
        final EditText qtyEdit = new EditText(this);
        qtyEdit.setText(record.optString("Qty", realQtyTextView.getText().toString()));
        final EditText packageEdit = new EditText(this);
        packageEdit.setText(record.optString("PackageN", etN.getText().toString()));
        final EditText singleEdit = new EditText(this);
        singleEdit.setText(record.optString("SinglePackageQty", etPN.getText().toString()));
        final EditText discreteEdit = new EditText(this);
        discreteEdit.setText(record.optString("DiscreteQty", etDQ.getText().toString()));
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.addView(reasonEdit);
        if (correct) {
            panel.addView(qtyEdit);
            panel.addView(packageEdit);
            panel.addView(singleEdit);
            panel.addView(discreteEdit);
        }
        new AlertDialog.Builder(this)
                .setTitle(correct ? "更正记录" : "作废记录")
                .setView(panel)
                .setPositiveButton("确认", (dialog, which) -> {
                    String reason = reasonEdit.getText().toString().trim();
                    if (reason.isEmpty()) {
                        ToastUtil.showFailureShort("原因不能为空");
                        return;
                    }
                    try {
                        JSONObject json = buildBaseInventoryJson();
                        json.put("CII_ID", record.optLong("CII_ID", 0));
                        json.put("Reason", reason);
                        json.put("Request_ID", UUID.randomUUID().toString());
                        if (correct) {
                            json.put("Qty", qtyEdit.getText().toString());
                            json.put("PackageN", packageEdit.getText().toString());
                            json.put("SinglePackageQty", singleEdit.getText().toString());
                            json.put("DiscreteQty", discreteEdit.getText().toString());
                            json.put("Remark", etRemark.getText().toString());
                            new RecordWriteAsyncTask("Correct").execute(json.toString());
                        } else {
                            new RecordWriteAsyncTask("Void").execute(json.toString());
                        }
                    } catch (Exception e) {
                        ToastUtil.showFailureShort("记录操作参数错误");
                    }
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private JSONObject jobActionBase(String action, String reason) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("Warehouse_ID", warehouseId);
        json.put("Bu_ID", buId);
        json.put("Ac_Type", acType);
        json.put("CountSession_ID", countSessionId);
        json.put("Action", action);
        json.put("StateVersion", sessionStateVersion);
        json.put("Name", countSessionName);
        json.put("Remark", "");
        json.put("CheckDate", new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date()));
        json.put("CountCategory", countCategory);
        json.put("Reason", reason == null ? "" : reason);
        json.put("Request_ID", UUID.randomUUID().toString());
        return json;
    }

    private void bindRecords(JSONArray records) {
        currentRecords.clear();
        if (records != null) {
            for (int i = 0; i < records.length(); i++) {
                currentRecords.add(records.optJSONObject(i));
            }
        }
        savedItemCountInLocation = currentRecords.size();
        if (tvRecords != null) {
            tvRecords.setText("本轮已保存：" + currentRecords.size() + "条");
        }
    }

    private void updateTaskInfo() {
        if (tvTaskInfo != null) {
            if (taskNo > 0) {
                String number = "第 " + taskNo + " 号";
                String prefix = "当前任务：";
                android.text.SpannableString display = new android.text.SpannableString(
                        prefix + number + "（原表 " + labelCiId + "）");
                display.setSpan(new android.text.style.ForegroundColorSpan(android.graphics.Color.rgb(170, 24, 24)),
                        prefix.length(), prefix.length() + number.length(), 0);
                display.setSpan(new android.text.style.StyleSpan(android.graphics.Typeface.BOLD),
                        prefix.length(), prefix.length() + number.length(), 0);
                tvTaskInfo.setText(display);
            } else if (shouldUseBindTaskFlow()) {
                tvTaskInfo.setText("任务号：扫描库位后自动分配");
            } else {
                tvTaskInfo.setText("任务码：未扫描");
            }
        }
    }

    private void updateInventorySessionText() {
        if (tvInventorySession == null) {
            return;
        }
        if (ciId > 0) {
            String modeSuffix = countCategory == 1
                    ? (shouldScanTaskCodeForCurrentMode() ? " 需扫任务码" : " 免扫任务码")
                    : "";
            String sheetDisplay = TextUtils.isEmpty(taskFirstSheetName)
                    ? String.valueOf(ciId) : taskFirstSheetName + "（" + ciId + "）";
            tvInventorySession.setText("作业：" + countSessionName + "\n作业号：" + countSessionId + " · 盘点表：" + sheetDisplay
                    + (purpose == 0 ? " 正常盘点" : " 复核")
                    + modeSuffix);
        } else if (countSessionId > 0) {
            tvInventorySession.setText("已选作业：" + countSessionName);
        } else {
            tvInventorySession.setText(usesTaskFirstEntry() ? "扫描任务码开始盘点" : "未选择盘点作业/表");
        }
    }

    private void allowCompleteJobName(TextView view) {
        view.setSingleLine(false);
        view.setMaxLines(Integer.MAX_VALUE);
        view.setEllipsize(null);
    }

    private boolean shouldUseBindTaskFlow() {
        return AUTO_TASK_ASSIGNMENT_ENABLED && countCategory == 1
                && (acType == 1 || acType == 2)
                && !legacyTaskScanRequired;
    }

    private boolean shouldAttemptAutoBind() {
        return TASK_CODE_MODE_AUTO.equalsIgnoreCase(taskCodeMode);
    }

    private String normalizeTaskCodeMode(String raw) {
        if (TextUtils.isEmpty(raw)
                || TASK_CODE_MODE_DEFAULT.equalsIgnoreCase(raw.trim())) {
            return TASK_CODE_MODE_DEFAULT;
        }
        if ("autobylocation".equalsIgnoreCase(raw.trim())) {
            return TASK_CODE_MODE_AUTO;
        }
        if ("required".equalsIgnoreCase(raw.trim())) {
            return TASK_CODE_MODE_REQUIRED;
        }
        return TASK_CODE_MODE_DEFAULT;
    }

    private String defaultTaskCodeModeForBu(int value) {
        return value == 149 ? TASK_CODE_MODE_REQUIRED : TASK_CODE_MODE_AUTO;
    }

    private void resetTaskCodeModeToLocalDefault() {
        taskCodeMode = defaultTaskCodeModeForBu(buId);
        serverTaskCodeModeExplicit = false;
        manualTaskModeOverride = false;
    }

    private void applyServerTaskCodeMode(String raw) {
        if (TextUtils.isEmpty(raw)) {
            return;
        }
        String mode = normalizeTaskCodeMode(raw);
        if (TASK_CODE_MODE_DEFAULT.equals(mode)) {
            resetTaskCodeModeToLocalDefault();
            return;
        }
        taskCodeMode = mode;
        serverTaskCodeModeExplicit = true;
        manualTaskModeOverride = false;
    }

    private boolean taskModeIsAuto() {
        return TASK_CODE_MODE_AUTO.equals(taskCodeMode);
    }

    private boolean shouldScanTaskCodeForCurrentMode() {
        if (countCategory != 1) {
            return false;
        }
        if (!AUTO_TASK_ASSIGNMENT_ENABLED) {
            return true;
        }
        if (acType != 1 && acType != 2) {
            return true;
        }
        return !shouldAttemptAutoBind();
    }

    private boolean needsPrintedTask() {
        return shouldScanTaskCodeForCurrentMode() && (labelCiId <= 0 || taskNo <= 0);
    }

    private void applyTaskModeState() {
        labelCiId = 0;
        taskNo = 0;
        pendingBindLocationBarcode = "";
        pendingBindRequestId = "";
        resetAllAfterComplete();
        legacyTaskScanRequired = shouldScanTaskCodeForCurrentMode();
        scanFor = countCategory == 1 && legacyTaskScanRequired ? "Task" : "Location";
        updateTaskInfo();
        updateInventorySessionText();
        updateTaskModeSwitchButton();
        requestScannerInputFocus();
    }

    private void applyManualTaskCodeMode(String mode) {
        if (serverTaskCodeModeExplicit) {
            ToastUtil.showFailureShort("当前任务码模式由服务端指定，不能手动切换");
            return;
        }
        if (!TASK_CODE_MODE_AUTO.equals(mode) && !TASK_CODE_MODE_REQUIRED.equals(mode)) {
            return;
        }
        taskCodeMode = mode;
        manualTaskModeOverride = true;
        applyTaskModeState();
    }

    private void restoreTaskCodeModeDefault() {
        if (serverTaskCodeModeExplicit) {
            ToastUtil.showFailureShort("当前任务码模式由服务端指定");
            return;
        }
        resetTaskCodeModeToLocalDefault();
        applyTaskModeState();
    }

    private void showTaskModeSwitchDialog() {
        if (countCategory != 1 || (acType != 1 && acType != 2)) {
            return;
        }
        if (serverTaskCodeModeExplicit) {
            ToastUtil.showFailureShort("当前任务码模式由服务端指定，不能手动切换");
            return;
        }
        if (istId > 0 || labelCiId > 0 || taskNo > 0) {
            ToastUtil.showFailureShort("当前盘点已开始，不能切换任务码模式");
            return;
        }
        String[] options = new String[]{
                "免扫任务码（自动分配）",
                "需扫任务码",
                "恢复默认"
        };
        new AlertDialog.Builder(this)
                .setTitle("切换任务码模式")
                .setItems(options, (dialog, which) -> {
                    if (which == 0) {
                        applyManualTaskCodeMode(TASK_CODE_MODE_AUTO);
                    } else if (which == 1) {
                        applyManualTaskCodeMode(TASK_CODE_MODE_REQUIRED);
                    } else {
                        restoreTaskCodeModeDefault();
                    }
                })
                .show();
    }

    private void updateTaskModeSwitchButton() {
        updateScanTaskButtonState();
        if (taskModeSwitchButton == null) {
            return;
        }
        boolean supported = !financeStocktake && AUTO_TASK_ASSIGNMENT_ENABLED
                && countCategory == 1 && (acType == 1 || acType == 2);
        taskModeSwitchButton.setVisibility(supported ? View.VISIBLE : View.GONE);
        if (!supported) {
            return;
        }

        if (serverTaskCodeModeExplicit) {
            taskModeSwitchButton.setEnabled(false);
            taskModeSwitchButton.setText(taskModeIsAuto()
                    ? "任务码模式：服务端指定免扫"
                    : "任务码模式：服务端指定需扫");
            return;
        }

        boolean locked = istId > 0 || labelCiId > 0 || taskNo > 0;
        taskModeSwitchButton.setEnabled(!locked);
        if (locked) {
            taskModeSwitchButton.setText(taskModeIsAuto()
                    ? "任务码模式：免扫任务码"
                    : "任务码模式：需扫任务码");
        } else {
            taskModeSwitchButton.setText(taskModeIsAuto()
                    ? "任务码模式：免扫（点击切换）"
                    : "任务码模式：需扫（点击切换）");
        }
    }

    private void updateScanTaskButtonState() {
        if (advancedScanTaskButton == null) {
            return;
        }
        boolean locked = istId > 0 || labelCiId > 0 || taskNo > 0;
        boolean ready = ciId > 0 ? shouldScanTaskCodeForCurrentMode() : usesTaskFirstEntry();
        advancedScanTaskButton.setEnabled(ready && !locked);
    }

    private void completeLargeCountTask() {
        new CompleteAsyncTask().execute(false);
    }

    private JSONObject buildBaseInventoryJson() throws JSONException {
        JSONObject json = new JSONObject();
        putTaskScopeVersion(json);
        json.put("Warehouse_ID", warehouseId);
        json.put("Bu_ID", buId);
        json.put("Ac_Type", acType);
        json.put("CountSession_ID", countSessionId);
        json.put("CI_ID", ciId);
        json.put("Purpose", purpose);
        json.put("IST_ID", istId);
        json.put("Sub_IST_ID", subIstId);
        json.put("CountUnit_ID", countUnitId);
        json.put("CompareMode", compareMode);
        json.put("StateVersion", locationStateVersion);
        if (labelCiId > 0 || taskNo > 0) {
            json.put("LabelCI_ID", labelCiId);
            json.put("No", taskNo);
        }
        return json;
    }

    private void scanLocation(String barcode) {
        scanLocation(barcode, null);
    }

    private boolean canReuseInjectionLocation() {
        return injectionStocktake && ciId > 0 && taskNo > 0 && istId <= 0
                && "Location".equals(scanFor) && !TextUtils.isEmpty(injectionLocationBarcode);
    }

    private void reuseInjectionLocation(Runnable onReady) {
        scanLocation(injectionLocationBarcode, onReady);
    }

    private void scanLocation(String barcode, Runnable onReady) {
        if (injectionStocktake) {
            // 例如从 A 区改扫 B 区：B 未校验通过就要求重扫，不能悄悄把物料记回 A 区。
            injectionLocationBarcode = "";
            injectionLocationName = "";
            scanFor = "Location";
            isProcessingScan = true;
        }
        resetAllAfterComplete();
        locationBarcode = barcode;
        if (shouldUseBindTaskFlow()) {
            new BindTaskV3AsyncTask(barcode, 0, 0, 0, null, false).execute();
        } else {
            new ScanLocationAsyncTask(onReady).execute(barcode);
        }
    }

    private void resolveItem(String barcode) {
        // codex by john 2026-11-17 - 同一库位同一标签只允许保存一次
        if (savedItemScanSet.contains(barcode)) {
            isProcessingScan = false;
            inputEditText.setText("");
            ToastUtil.showFailureShort("该标签已做过盘点录入，请勿重复");
            return;
        }
        new ResolveItemAsyncTask(barcode).execute();
    }

    private void saveCurrentItem() {
        if (isSaving || isProcessingScan || isCompleting) {
            return;
        }
        if (ciId <= 0 || istId <= 0) {
            ToastUtil.showFailureShort("请先选择作业并扫描库位");
            return;
        }
        if (needsPrintedTask() || (countCategory == 1 && (labelCiId <= 0 || taskNo <= 0))) {
            ToastUtil.showFailureShort("请先扫描并确认任务码");
            return;
        }
        if (!canInput) {
            ToastUtil.showFailureShort("当前库位不可继续录入");
            return;
        }
        boolean financeException = financeStocktake && (financeLocationMismatch || financeUnmatchedLabel);
        if (financeException && TextUtils.isEmpty(itemScanX)) {
            ToastUtil.showFailureShort("登记异常前请扫描实际物料标签");
            return;
        }
        if (itemId <= 0 && !financeException) {
            ToastUtil.showFailureShort("请先扫描物料");
            return;
        }
        if (!TextUtils.isEmpty(itemScanX) && savedItemScanSet.contains(itemScanX)) {
            ToastUtil.showFailureShort("该标签已保存，请勿重复保存");
            resetLocationItemState();
            return;
        }
        try {
            InventoryCountQuantity quantity = readCountQuantity();
            realQtyTextView.setText(quantity.total.toPlainString());
            if (financeException || (workshopRecord != null &&
                    (!workshopLocationBarcode.isEmpty() || !workshopNewLabel.isEmpty()))) {
                String message = financeException ? "本次库位或标签与初盘不一致，将登记异常，不改初盘。"
                        : "本次更换了库位或标签，将更正原初盘明细并保留修改前的记录，不做库存移库。";
                new AlertDialog.Builder(this).setTitle(financeException ? "登记抽盘异常" : "确认复查更正")
                        .setMessage(message).setPositiveButton("提交", (dialog, which) ->
                                new SaveAsyncTask(quantity).execute())
                        .setNegativeButton("取消", null).show();
            } else {
                new SaveAsyncTask(quantity).execute();
            }
        } catch (IllegalArgumentException e) {
            realQtyTextView.setText("");
            ToastUtil.showFailureShort(e.getMessage());
        }
    }

    private void refreshLocationResult() {
        if (financeStocktake) {
            return;
        }
        if (ciId <= 0 || istId <= 0) {
            ToastUtil.showFailureShort("请先扫描库位");
            return;
        }
        new LocationResultAsyncTask().execute();
    }

    private void completeLocation() {
        if (financeStocktake) {
            return;
        }
        if (isCompleting) {
            return;
        }
        if (countCategory == 1) {
            ToastUtil.showFailureShort("大盘盘点请在提交物料后自动完成");
            return;
        }
        if (ciId <= 0 || istId <= 0) {
            ToastUtil.showFailureShort("请先扫描库位");
            return;
        }
        boolean empty = savedItemCountInLocation <= 0;
        if (empty) {
            new AlertDialog.Builder(this)
                    .setTitle("确认空库位")
                    .setMessage("当前库位没有保存明细，确认按空库位完成吗？")
                    .setPositiveButton("确认", (dialog, which) -> new CompleteAsyncTask().execute(true))
                    .setNegativeButton("取消", null)
                    .show();
        } else {
            new CompleteAsyncTask().execute(false);
        }
    }

    private void updateRealQty() {
        try {
            realQtyTextView.setText(readCountQuantity().total.toPlainString());
        } catch (IllegalArgumentException e) {
            realQtyTextView.setText("");
            ToastUtil.showFailureShort(e.getMessage());
        }
    }

    private InventoryCountQuantity readCountQuantity() {
        return InventoryCountQuantity.fromInput(etN.getText().toString(),
                etPN.getText().toString(), etDQ.getText().toString(), suggestedPerPackage);
    }

    private long optLong(JSONObject json, String key) {
        return json == null ? 0L : json.optLong(key, 0L);
    }

    private int optInt(JSONObject json, String key) {
        return json == null ? 0 : json.optInt(key, 0);
    }

    private JSONObject firstObject(JSONObject root, String key) {
        if (root == null) {
            return null;
        }
        JSONObject obj = root.optJSONObject(key);
        if (obj != null) {
            return obj;
        }
        JSONArray arr = root.optJSONArray(key);
        if (arr != null && arr.length() > 0) {
            return arr.optJSONObject(0);
        }
        return null;
    }

    private void showError(WsResult result, String fallback) {
        String msg = result != null && !TextUtils.isEmpty(result.getErrorInfo()) ? result.getErrorInfo() : fallback;
        ToastUtil.showFailureShort(msg);
    }

    private void resetLocationItemState() {
        financeUnmatchedLabel = false;
        financeLineId = 0;
        itemId = 0;
        ivId = 0;
        psId = 0;
        productId = 0;
        lotId = 0;
        statusId = 0;
        itemScanX = "";
        suggestedPerPackage = "";
        tvItemCode.setText("......");
        tvItemName.setText("......");
        tvManuLotno.setText("......");
        tvBookInventory.setText("......");
        etManualLotNo.setText("");
        etN.setText("");
        etPN.setText("");
        etDQ.setText("");
        etRemark.setText("");
        realQtyTextView.setText("");
    }

    private void clearTaskCodeState() {
        labelCiId = 0;
        taskNo = 0;
        updateTaskInfo();
        updateTaskModeSwitchButton();
    }

    private void resetAllAfterComplete() {
        financeLocationMismatch = false;
        financeUnmatchedLabel = false;
        workshopRecord = null;
        workshopLocationBarcode = "";
        workshopNewLabel = "";
        reviewPayload = "";
        reviewRequestId = "";
        if (btnCommit != null) {
            btnCommit.setText(countCategory == 1 ? "提交当前物料" : "保存本条");
        }
        istId = 0;
        subIstId = 0;
        countUnitId = 0;
        compareMode = 0;
        canInput = false;
        locationBarcode = "";
        locationStateVersion = "";
        savedItemCountInLocation = 0;
        currentRecords.clear();
        currentItems.clear();
        savedItemScanSet.clear();
        tvIst.setText("......");
        tvERPIst.setText("......");
        if (tvRecords != null) {
            tvRecords.setText("本轮已保存：0条");
        }
        resetLocationItemState();
        updateTaskModeSwitchButton();
    }

    private void showTaskScopeMismatch() {
        ToastUtil.showFailureLong("任务码不属于当前盘点表「" + taskFirstSheetName
                + "」（表号 " + ciId + "），本次扫码未接受。换表请退出页面后重新进入。");
    }

    // 首扫只读标签和作业详情；按确定前不改变当前仓库、作业、表或任务。
    private class FirstTaskScopeAsyncTask extends AsyncTask<String, Void, String> {
        private JSONObject label;
        private JSONObject session;
        private JSONObject sheet;
        private JSONObject currentUnit;
        private boolean reviewAvailable;

        @Override
        protected String doInBackground(String... params) {
            try {
                JSONObject request = parseTaskCode(params[0]);
                if (request == null || request.optLong("LabelCI_ID") <= 0 || request.optInt("No") <= 0) {
                    return "请扫描带盘点表号和任务序号的任务码";
                }
                if ((!financeStocktake && buId <= 0) || acType <= 0) {
                    return "未取得当前车间或盘点账类，请返回盘点入口重试";
                }
                if (injectionStocktake) {
                    // 首扫由服务端按标签所属表查真实账类；仍传登录 BU，不能跨车间。
                    request.put("Ac_Type", 0);
                }
                WsResult resolved = financeStocktake ? callFinanceV3("V3Task", request)
                        : WebServiceUtil.op_CheckInventory_TaskLabelResolveV3_New(request.toString());
                if (resolved == null || !resolved.getResult()) {
                    return resolved == null ? "未取得任务码信息，请重试" : resolved.getErrorInfo();
                }
                JSONObject resolvedTask = new JSONObject(resolved.getInfo());
                label = firstObject(resolvedTask, "Label");
                int resolvedAccount = label == null ? 0 : label.optInt("Ac_Type");
                if (label == null || label.optLong("LabelCI_ID") != request.optLong("LabelCI_ID")
                        || label.optInt("No") != request.optInt("No")
                        || (!financeStocktake && label.optInt("Bu_ID") != buId)
                        || label.optInt("Warehouse_ID") <= 0
                        || label.optLong("CountSession_ID") <= 0) {
                    return "任务码未能匹配当前车间及盘点账类";
                }
                // 服务端按真实表确认16/13后，零件或线边入口可接组件任务，不改成其他账类。
                boolean componentLineSide = resolvedAccount == 16 && label.optInt("WorkshopBoardType") == 13
                        && (acType == 1 || acType == 13 || acType == 16);
                if (injectionStocktake && !componentLineSide) {
                    if (resolvedAccount != 1 && resolvedAccount != 2 && resolvedAccount != 13 && resolvedAccount != 14) {
                        return "注塑盘点只接受零件、成品、线边仓和在制品盘点表";
                    }
                } else if (!componentLineSide && resolvedAccount != acType) {
                    return "任务码与当前盘点账类不一致";
                }
                if (financeStocktake) {
                    session = label;
                    sheet = label;
                    return null;
                }
                currentUnit = normalTaskUnit(resolvedTask);
                reviewAvailable = hasWorkshopRecords(resolvedTask);
                String blocked = taskScanBlockedReason(resolvedTask, label, currentUnit);
                if (blocked != null) {
                    return blocked;
                }
                JSONObject query = new JSONObject();
                putTaskScopeVersion(query);
                query.put("Warehouse_ID", label.optInt("Warehouse_ID"));
                query.put("Bu_ID", buId);
                query.put("Ac_Type", resolvedAccount);
                query.put("View", "Dashboard");
                query.put("CountSession_ID", label.optLong("CountSession_ID"));
                if (componentLineSide) {
                    query.put("CI_ID", label.optLong("LabelCI_ID"));
                }
                WsResult dashboard = WebServiceUtil.op_CheckInventory_JobQueryV3_New(query.toString());
                if (dashboard == null || !dashboard.getResult()) {
                    return dashboard == null ? "未取得盘点作业信息，请重试" : dashboard.getErrorInfo();
                }
                JSONObject details = new JSONObject(dashboard.getInfo());
                session = firstObject(details, "Session");
                if (session == null || session.optLong("CountSession_ID") != label.optLong("CountSession_ID")
                        || session.optInt("CountCategory") != 1 || session.optInt("SessionStatus") != 1) {
                    return "该任务码对应的盘点作业未启用、已结束或不支持任务码盘点";
                }
                JSONArray sheets = details.optJSONArray("Sheets");
                if (sheets != null) {
                    for (int i = 0; i < sheets.length(); i++) {
                        JSONObject candidate = sheets.optJSONObject(i);
                        if (candidate != null && candidate.optLong("CI_ID") == label.optLong("LabelCI_ID")
                                && candidate.optInt("Purpose", -1) == 0) {
                            if (candidate.optBoolean("Frozen")) {
                                return "任务码对应的盘点表已冻结，不能录入";
                            }
                            sheet = candidate;
                            return null;
                        }
                    }
                }
                return "未找到任务码对应的正常盘点表";
            } catch (Exception e) {
                return "读取任务码对应的作业和盘点表失败，请重试";
            }
        }

        @Override
        protected void onPostExecute(String error) {
            if (isFinishing() || isDestroyed()) {
                return;
            }
            if (error != null || sheet == null) {
                resumeFirstTaskScan();
                ToastUtil.showFailureShort(TextUtils.isEmpty(error) ? "任务码查询失败，请重试" : error);
                return;
            }
            String jobName = session.optString("CountSession_Name", "").trim();
            if (TextUtils.isEmpty(jobName)) {
                jobName = "作业 #" + session.optLong("CountSession_ID");
            }
            String sheetName = sheet.optString("CI_Name", "").trim();
            if (TextUtils.isEmpty(sheetName)) {
                sheetName = "盘点表 #" + sheet.optLong("CI_ID", label.optLong("LabelCI_ID"));
            }
            final String confirmedJobName = jobName;
            final String confirmedSheetName = sheetName;
            final int confirmedBoardType = label.optInt("WorkshopBoardType", 0);
            String boardLabel = workshopBoardLabel(confirmedBoardType);
            String scopeLine = boardLabel.isEmpty()
                    ? (injectionStocktake ? "\n账类：" + acTypeName(label.optInt("Ac_Type")) : "")
                    : "\n" + boardLabel;
            AlertDialog dialog = new AlertDialog.Builder(StockCheckPartInvCommonNewActivity.this)
                    .setTitle(reviewAvailable ? "任务已盘过" : "确认盘点范围")
                    .setMessage("作业：" + jobName + "\n盘点表：" + sheetName
                            + scopeLine
                            + "\n任务号：" + label.optInt("No")
                            + (reviewAvailable ? "\n\n是否打开原盘点明细进行复查修改？"
                            : financeStocktake ? "\n\n确定后开始财务抽盘，本次进入只接受这张表的任务码。"
                            : "\n\n确定后开始正常盘点，本次进入只接受这张表的任务码。"))
                    .setPositiveButton(reviewAvailable ? "复查修改" : "确定", (d, which) -> {
                        // 例如先确认表101的1号，之后表101的2号可扫，表102的1号必须拒绝。
                        warehouseId = label.optInt("Warehouse_ID");
                        if (financeStocktake) {
                            buId = label.optInt("Bu_ID");
                        }
                        if (injectionStocktake || (label.optInt("Ac_Type") == 16 && confirmedBoardType == 13)) {
                            acType = label.optInt("Ac_Type");
                        }
                        countSessionId = session.optLong("CountSession_ID");
                        ciId = sheet.optLong("CI_ID", label.optLong("LabelCI_ID"));
                        workshopBoardType = confirmedBoardType;
                        countSessionName = confirmedJobName;
                        taskFirstSheetName = confirmedSheetName;
                        sessionStateVersion = session.optString("StateVersion", "");
                        countCategory = 1;
                        sessionStatus = 1;
                        purpose = 0;
                        legacyTaskScanRequired = true;
                        labelCiId = ciId;
                        taskNo = label.optInt("No");
                        resetAllAfterComplete();
                        scanFor = "Location";
                        updateWarehouseContext();
                        applyCountCategoryUi();
                        updateInventorySessionText();
                        updateTaskInfo();
                        firstReviewAccepted = reviewAvailable;
                        confirmTaskCode();
                    })
                    .setNegativeButton("取消", (d, which) -> resumeFirstTaskScan())
                    .setOnCancelListener(d -> resumeFirstTaskScan())
                    .create();
            dialog.show();
        }
    }

    private void resumeFirstTaskScan() {
        firstReviewAccepted = false;
        isProcessingScan = false;
        scanFor = "Task";
        lastProcessedBarcode = "";
        lastProcessedBarcodeTime = 0;
        clearScannerInput();
        requestScannerInputFocus();
    }

    private JSONObject normalTaskUnit(JSONObject root) {
        JSONArray units = root.optJSONArray("Units");
        if (units != null) {
            for (int i = 0; i < units.length(); i++) {
                JSONObject unit = units.optJSONObject(i);
                if (unit != null && unit.optInt("Purpose", -1) == 0) {
                    return unit;
                }
            }
        }
        return null;
    }

    private String taskScanBlockedReason(JSONObject root, JSONObject label, JSONObject unit) {
        if (label != null && label.optInt("LabelStatus", -1) == 2) {
            return "当前任务码已作废，请扫描其他任务码";
        }
        if (financeStocktake || unit == null || hasWorkshopRecords(root)) {
            return null;
        }
        String location = unit.optString("LocationName", "").trim();
        String detail = location.isEmpty() ? "" : "（原库位：" + location + "）";
        String number = label == null ? "当前任务" : "任务 " + label.optInt("No");
        if (unit.optInt("UnitStatus", -1) == 1) {
            return number + "已提交完成" + detail + "，不能再次初盘";
        }
        if (unit.optInt("UnitStatus", -1) == 0 && unit.has("IsOwnTask") && !unit.optBoolean("IsOwnTask")) {
            return number + "已由其他人员登记或不属于当前盘点表" + detail + "，请核对任务码";
        }
        // 保存成功但完成回执失败时，数据库可能仍有实盘明细，不能再次录入。
        JSONArray counts = root.optJSONArray("Counts");
        if (unit.optInt("UnitStatus", -1) == 0 && counts != null) {
            for (int i = 0; i < counts.length(); i++) {
                JSONObject count = counts.optJSONObject(i);
                if (count != null && count.optInt("Purpose", -1) == 0 && count.optLong("RecordCount") > 0) {
                    return number + "已有实盘明细，但任务尚未完成" + detail + "，请勿重复提交";
                }
            }
        }
        return null;
    }

    private boolean hasWorkshopRecords(JSONObject root) {
        JSONArray rows = root.optJSONArray("WorkshopRecords");
        return !financeStocktake && rows != null && rows.length() > 0;
    }

    private void finishWorkshopReviewScan() {
        isProcessingScan = false;
        scanFor = "";
        clearScannerInput();
    }

    private void openWorkshopRecords(JSONArray rows) {
        if (rows.length() == 1) {
            editWorkshopRecord(rows.optJSONObject(0));
            return;
        }
        String[] labels = new String[rows.length()];
        for (int i = 0; i < labels.length; i++) {
            JSONObject row = rows.optJSONObject(i);
            labels[i] = row.optString("ItemCode") + " " + row.optString("ItemName")
                    + " · 数量 " + row.optString("Qty") + "\n标签 " + row.optString("ScanX");
        }
        new AlertDialog.Builder(this).setTitle("选择复查明细").setItems(labels, (d, which) ->
                editWorkshopRecord(rows.optJSONObject(which)))
                .setNegativeButton("取消", (d, which) -> cancelWorkshopReview())
                .setOnCancelListener(d -> cancelWorkshopReview()).show();
    }

    private void cancelWorkshopReview() {
        resetAllAfterComplete();
        clearTaskCodeState();
        resumeFirstTaskScan();
    }

    private void editWorkshopRecord(JSONObject row) {
        resetAllAfterComplete();
        workshopRecord = row;
        istId = row.optLong("IST_ID");
        subIstId = row.optLong("Sub_IST_ID");
        countUnitId = row.optLong("CountUnit_ID");
        compareMode = row.optInt("CompareMode");
        canInput = true;
        tvIst.setText(row.optString("AreaName"));
        tvERPIst.setText(row.optString("LocationName"));
        selectItem(row, row.optString("ScanX", ""));
        etN.setText(row.optString("PackageN", ""));
        etPN.setText(row.optString("SinglePackageQty", ""));
        etDQ.setText(row.optString("DiscreteQty", ""));
        // 旧记录缺少包装拆分时，以原实盘量回填散件，不能因空包装字段把数量改成0。
        try {
            java.math.BigDecimal original = new java.math.BigDecimal(row.optString("Qty", "0"));
            if (readCountQuantity().total.compareTo(original) != 0) {
                etN.setText("0");
                etPN.setText("0");
                etDQ.setText(original.stripTrailingZeros().toPlainString());
            }
        } catch (IllegalArgumentException invalidPackage) {
            etN.setText("0");
            etPN.setText("0");
            etDQ.setText(row.optString("Qty", ""));
        }
        etManualLotNo.setText(row.optString("ManuLotNo", ""));
        etRemark.setText(row.optString("Remark", ""));
        realQtyTextView.setText(row.optString("Qty", ""));
        btnCommit.setText("提交复查修改");
        finishWorkshopReviewScan();
    }

    private void guideAfterTaskScan(JSONObject unit) {
        if (unit != null && unit.optInt("UnitStatus", -1) == 0) {
            // 有登记的任务要验证原地址，不用上一任务的地址直接续盘。
            injectionLocationBarcode = "";
            injectionLocationName = "";
            String location = unit.optString("LocationName", "").trim();
            String hint = location.isEmpty() ? "请扫描原登记库位继续" : "请扫描原库位 " + location + " 继续";
            tvIst.setText(hint);
            ToastUtil.showToastLong("当前任务已有登记。" + hint);
            return;
        }
        if (canReuseInjectionLocation()) {
            tvIst.setText("可沿用：" + injectionLocationName);
            ToastUtil.showToastShort("可直接扫物料或输入 Item_ID，换库位请扫新地址码");
        } else {
            ToastUtil.showToastShort("下一步：扫描库位");
        }
    }

    private class TaskLabelResolveAsyncTask extends AsyncTask<String, Void, WsResult> {
        @Override
        protected WsResult doInBackground(String... params) {
            try {
                JSONObject json = parseTaskCode(params[0]);
                if (financeStocktake && json != null) {
                    return callFinanceV3("V3Task", json);
                }
                return json == null ? null
                        : WebServiceUtil.op_CheckInventory_TaskLabelResolveV3_New(json.toString());
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(WsResult result) {
            isProcessingScan = false;
            if (result == null || !result.getResult()) {
                inputEditText.setText("");
                clearTaskCodeState();
                showError(result, "解析任务码失败");
                return;
            }
            try {
                JSONObject root = new JSONObject(result.getInfo());
                if (usesTaskFirstEntry() && purpose == 0) {
                    JSONObject label = firstObject(root, "Label");
                    JSONObject unit = normalTaskUnit(root);
                    String blocked = taskScanBlockedReason(root, label, unit);
                    if (blocked != null) {
                        clearTaskCodeState();
                        resumeFirstTaskScan();
                        ToastUtil.showFailureLong(blocked);
                        return;
                    }
                    // 先核任务是否已登记，再对未盘任务提示跳号。
                    if (label != null && (unit == null || unit.optInt("UnitStatus", -1) == 2)
                            && showTaskGapIfNeeded(label.optInt("No"), () -> acceptResolvedTask(root))) {
                        isProcessingScan = true;
                        return;
                    }
                }
                acceptResolvedTask(root);
            } catch (Exception e) {
                inputEditText.setText("");
                clearTaskCodeState();
                ToastUtil.showFailureShort("任务码解析结果失败");
            }
        }

        private void acceptResolvedTask(JSONObject root) {
            JSONObject label = firstObject(root, "Label");
            if (label != null) {
                labelCiId = label.optLong("LabelCI_ID", label.optLong("CI_ID", labelCiId));
                taskNo = label.optInt("No", taskNo);
            }
            JSONObject status = firstObject(root, "Result");
            if (status != null) {
                labelCiId = status.optLong("LabelCI_ID", labelCiId);
                taskNo = status.optInt("No", taskNo);
                countSessionId = status.optLong("CountSession_ID", countSessionId);
                if (!status.optBoolean("Accepted", true)) {
                    clearTaskCodeState();
                    resumeFirstTaskScan();
                    ToastUtil.showFailureShort(status.optString("Message", "任务码未被接受"));
                    return;
                }
            }
            updateTaskInfo();
            updateTaskModeSwitchButton();
            inputEditText.setText("");
            confirmTaskCode();
        }
    }

    private void confirmTaskCode() {
        if (countSessionId <= 0 || ciId <= 0 || labelCiId <= 0 || taskNo <= 0) {
            clearTaskCodeState();
            resumeFirstTaskScan();
            ToastUtil.showFailureShort("任务码缺少作业、表或序号");
            return;
        }
        try {
            JSONObject json = new JSONObject();
            putTaskScopeVersion(json);
            json.put("CountSession_ID", countSessionId);
            json.put("Warehouse_ID", warehouseId);
            json.put("Bu_ID", buId);
            json.put("Ac_Type", acType);
            json.put("LabelCI_ID", labelCiId);
            json.put("No", taskNo);
            json.put("CI_ID", ciId);
            json.put("Purpose", purpose);
            if (!financeStocktake) {
                json.put("WorkshopReviewOffer", 1);
            }
            isProcessingScan = true;
            new ConfirmTaskAsyncTask().execute(json.toString());
        } catch (Exception e) {
            isProcessingScan = false;
            clearTaskCodeState();
            resumeFirstTaskScan();
            ToastUtil.showFailureShort("任务确认参数错误");
        }
    }

    private class ConfirmTaskAsyncTask extends AsyncTask<String, Void, WsResult> {
        @Override
        protected WsResult doInBackground(String... params) {
            if (financeStocktake) {
                try {
                    return callFinanceV3("V3Task", new JSONObject(params[0]));
                } catch (JSONException invalid) {
                    return null;
                }
            }
            return WebServiceUtil.op_CheckInventory_TaskLabelResolveV3_New(params[0]);
        }

        @Override
        protected void onPostExecute(WsResult result) {
            isProcessingScan = false;
            if (result == null || !result.getResult()) {
                clearTaskCodeState();
                if (usesTaskFirstEntry()) {
                    resumeFirstTaskScan();
                }
                showError(result, "任务确认失败");
                return;
            }
            try {
                JSONObject root = new JSONObject(result.getInfo());
                JSONObject status = firstObject(root, "Result");
                JSONObject unit = null;
                if (usesTaskFirstEntry() && purpose == 0) {
                    unit = normalTaskUnit(root);
                    String blocked = taskScanBlockedReason(root, firstObject(root, "Label"), unit);
                    if (blocked != null) {
                        clearTaskCodeState();
                        resumeFirstTaskScan();
                        ToastUtil.showFailureLong(blocked);
                        return;
                    }
                }
                if (status == null || status.optBoolean("Accepted", true)) {
                    if (hasWorkshopRecords(root)) {
                        final JSONArray rows = root.getJSONArray("WorkshopRecords");
                        if (firstReviewAccepted) {
                            firstReviewAccepted = false;
                            openWorkshopRecords(rows);
                        } else {
                            new AlertDialog.Builder(StockCheckPartInvCommonNewActivity.this)
                                    .setTitle("任务已盘过")
                                    .setMessage("是否带出原盘点明细进行复查修改？")
                                    .setPositiveButton("复查修改", (d, which) -> openWorkshopRecords(rows))
                                    .setNegativeButton("取消", (d, which) -> cancelWorkshopReview())
                                    .setOnCancelListener(d -> cancelWorkshopReview()).show();
                        }
                        return;
                    }
                    resetAllAfterComplete();
                    scanFor = "Location";
                    clearScannerInput();
                    requestScannerInputFocus();
                    guideAfterTaskScan(unit);
                } else {
                    inputEditText.setText("");
                    clearTaskCodeState();
                    resumeFirstTaskScan();
                    ToastUtil.showFailureShort(status.optString("Message", "任务确认未被接受"));
                }
            } catch (Exception e) {
                clearTaskCodeState();
                resumeFirstTaskScan();
                ToastUtil.showFailureShort("无法确认任务状态，请重新扫描任务码");
            }
        }
    }

    private JSONObject buildBindTaskJson(String barcode, long bindLabelCiId, int bindNo,
                                         int bindCompareMode,
                                         String requestId) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("CountSession_ID", countSessionId);
        json.put("CI_ID", ciId);
        json.put("Bu_ID", buId);
        json.put("Warehouse_ID", warehouseId);
        json.put("Ac_Type", acType);
        json.put("Purpose", purpose);
        json.put("LocationBarcode", barcode);
        json.put("No", bindNo);
        json.put("LabelCI_ID", bindLabelCiId);
        json.put("CountUnit_ID", 0);
        json.put("CompareMode", bindCompareMode);
        json.put("Request_ID", requestId);
        return json;
    }

    private boolean shouldFallbackToTaskScan(WsResult result) {
        if (result == null) {
            return false;
        }
        String info = result.getInfo();
        if (!TextUtils.isEmpty(info)) {
            try {
                JSONObject root = new JSONObject(info);
                if ("TASK_BIND_DISABLED".equalsIgnoreCase(root.optString("Code", ""))) {
                    return true;
                }
            } catch (Exception ignored) {
            }
        }
        String errorInfo = result.getErrorInfo();
        if (TextUtils.isEmpty(errorInfo)) {
            return false;
        }
        String lowerError = errorInfo.toLowerCase();
        return lowerError.contains("task_bind_disabled")
                || lowerError.contains("actionnotsupported")
                || lowerError.contains("did not recognize")
                || lowerError.contains("方法不存在");
    }

    private void showBindTaskCandidatesDialog(JSONArray candidates, final String barcode) {
        final List<JSONObject> candidateList = new ArrayList<>();
        String[] names = new String[candidates.length()];
        for (int i = 0; i < candidates.length(); i++) {
            JSONObject candidate = candidates.optJSONObject(i);
            if (candidate == null) {
                candidate = new JSONObject();
            }
            candidateList.add(candidate);
            long labelId = candidate.optLong("LabelCI_ID", candidate.optLong("CI_ID", 0));
            int no = candidate.optInt("No", 0);
            int mode = candidate.optInt("CompareMode", 0);
            String locationName = candidate.isNull("LocationName")
                    ? "" : candidate.optString("LocationName", "").trim();
            String workArea = candidate.isNull("WorkAreaDescription")
                    ? "" : candidate.optString("WorkAreaDescription", "").trim();
            names[i] = (TextUtils.isEmpty(locationName) ? "库位：本次扫描库位" : "库位：" + locationName)
                    + "\n原表 " + labelId + "  第 " + no + " 号"
                    + (TextUtils.isEmpty(workArea) || workArea.equals(locationName) ? "" : "\n负责区域：" + workArea)
                    + "\n比较模式：" + (mode == 1 ? "按真实批次" : "按物料");
        }

        new AlertDialog.Builder(this)
                .setTitle("选择复核任务")
                .setItems(names, (dialog, which) -> {
                    JSONObject candidate = candidateList.get(which);
                    long labelId = candidate.optLong("LabelCI_ID", candidate.optLong("CI_ID", 0));
                    int no = candidate.optInt("No", 0);
                    int compareMode = candidate.optInt("CompareMode", 0);
                    isProcessingScan = true;
                    new BindTaskV3AsyncTask(barcode, labelId, no, compareMode,
                            UUID.randomUUID().toString(), true).execute();
                })
                .setNegativeButton("取消", (dialog, which) -> {
                    pendingBindLocationBarcode = "";
                    pendingBindRequestId = "";
                    lastProcessedBarcode = "";
                    lastProcessedBarcodeTime = 0;
                })
                .setCancelable(false)
                .show();
    }

    private boolean applyBoundLocationResult(JSONObject root) {
        JSONObject status = firstObject(root, "Result");
        if (status == null) {
            status = new JSONObject();
        }
        if (!status.optBoolean("Accepted", true)) {
            ToastUtil.showFailureShort(status.optString("Message", "任务绑定未被接受"));
            return false;
        }

        JSONObject location = firstObject(root, "Location");
        if (location != null) {
            istId = location.optLong("IST_ID", 0);
            subIstId = location.optLong("Sub_IST_ID", 0);
            locationStateVersion = location.optString("StateVersion", "");
            String areaName = location.optString("AreaName", location.optString("IST_Name", ""));
            String locationName = location.optString("LocationName", location.optString("Sub_Ist_Name", ""));
            tvIst.setText(areaName);
            tvERPIst.setText(locationName);
        }

        JSONObject scannedLocation = firstObject(root, "ScannedLocation");
        if (scannedLocation != null) {
            String areaName = scannedLocation.optString("AreaName", "");
            String locationName = scannedLocation.optString("LocationName", "");
            if (!TextUtils.isEmpty(areaName)) {
                tvIst.setText(areaName);
            }
            if (!TextUtils.isEmpty(locationName)) {
                tvERPIst.setText(locationName);
            }
        }

        countUnitId = status.optLong("CountUnit_ID", 0);
        compareMode = status.optInt("CompareMode", 0);
        canInput = status.optBoolean("CanInput", false);
        labelCiId = status.optLong("LabelCI_ID", 0);
        taskNo = status.optInt("No", 0);
        savedItemCountInLocation = 0;
        bindRecords(root.optJSONArray("Records"));
        resetLocationItemState();
        updateTaskInfo();
        updateTaskModeSwitchButton();
        pendingBindLocationBarcode = "";
        pendingBindRequestId = "";
        scanFor = "Item";
        ToastUtil.showSuccessShort(status.optString("Message", "任务绑定成功，请扫描物料"));
        requestScannerInputFocus();
        return true;
    }

    private class BindTaskV3AsyncTask extends AsyncTask<Void, Void, WsResult> {
        private final String barcode;
        private final long bindLabelCiId;
        private final int bindNo;
        private final int bindCompareMode;
        private final boolean candidateCall;
        private String requestId;

        BindTaskV3AsyncTask(String barcode, long bindLabelCiId, int bindNo, int bindCompareMode,
                            String requestId, boolean candidateCall) {
            this.barcode = barcode;
            this.bindLabelCiId = bindLabelCiId;
            this.bindNo = bindNo;
            this.bindCompareMode = bindCompareMode;
            this.requestId = requestId;
            this.candidateCall = candidateCall;
        }

        @Override
        protected void onPreExecute() {
            isProcessingScan = true;
            if (TextUtils.isEmpty(requestId)) {
                if (barcode.equals(pendingBindLocationBarcode)
                        && !TextUtils.isEmpty(pendingBindRequestId)) {
                    requestId = pendingBindRequestId;
                } else {
                    requestId = UUID.randomUUID().toString();
                    pendingBindLocationBarcode = barcode;
                    pendingBindRequestId = requestId;
                }
            }
        }

        @Override
        protected WsResult doInBackground(Void... params) {
            try {
                JSONObject json = buildBindTaskJson(barcode, bindLabelCiId, bindNo,
                        bindCompareMode, requestId);
                return WebServiceUtil.op_CheckInventory_BindTaskV3_New(json.toString());
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(WsResult result) {
            isProcessingScan = false;
            if (result == null || !result.getResult()) {
                if (shouldFallbackToTaskScan(result)) {
                    legacyTaskScanRequired = true;
                    taskCodeMode = TASK_CODE_MODE_REQUIRED;
                    serverTaskCodeModeExplicit = true;
                    manualTaskModeOverride = false;
                    pendingBindLocationBarcode = "";
                    pendingBindRequestId = "";
                    scanFor = "Task";
                    lastProcessedBarcode = "";
                    lastProcessedBarcodeTime = 0;
                    inputEditText.setText("");
                    updateTaskInfo();
                    updateInventorySessionText();
                    updateTaskModeSwitchButton();
                    requestScannerInputFocus();
                    ToastUtil.showFailureLong("当前大盘配置要求扫描任务码，请扫描任务码");
                } else {
                    showError(result, "任务绑定失败");
                }
                return;
            }

            try {
                JSONObject root = new JSONObject(result.getInfo());
                JSONArray candidates = root.optJSONArray("Candidates");
                if (!candidateCall && candidates != null && candidates.length() > 0) {
                    pendingBindLocationBarcode = barcode;
                    pendingBindRequestId = requestId;
                    showBindTaskCandidatesDialog(candidates, barcode);
                    return;
                }
                applyBoundLocationResult(root);
            } catch (Exception e) {
                ToastUtil.showFailureShort("任务绑定结果解析失败");
            }
        }
    }

    private class ItemSearchAsyncTask extends AsyncTask<Object, Void, WsResult> {
        private long requestedItemId;
        private String queryScope;

        @Override
        protected void onPreExecute() {
            try {
                queryScope = buildBaseInventoryJson().toString();
            } catch (JSONException e) {
                queryScope = null;
            }
            isProcessingScan = true;
        }

        @Override
        protected WsResult doInBackground(Object... params) {
            try {
                if (queryScope == null) {
                    return null;
                }
                requestedItemId = (Long) params[2];
                JSONObject json = new JSONObject(queryScope);
                json.put("SearchText", params[0]);
                json.put("SearchPage", params[1]);
                return financeStocktake ? callFinanceV3("V3ItemSearch", json)
                        : WebServiceUtil.op_CheckInventory_ItemSearchV3_New(json.toString());
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(WsResult result) {
            isProcessingScan = false;
            if (result == null || !result.getResult()) {
                showError(result, "查询物料失败");
                return;
            }
            try {
                if (!buildBaseInventoryJson().toString().equals(queryScope) || !canInput) {
                    return;
                }
                JSONObject root = new JSONObject(result.getInfo());
                JSONArray items = root.optJSONArray("Items");
                currentItems.clear();
                if (items != null) {
                    // 保存按这些编号区分候选；同名不同LotID或IV_ID不能合并。
                    Set<String> seen = new HashSet<>();
                    for (int i = 0; i < items.length(); i++) {
                        JSONObject item = items.getJSONObject(i);
                        long returnedItemId = item.optLong("Item_ID", 0);
                        if (returnedItemId != requestedItemId) {
                            continue;
                        }
                        String identity = returnedItemId + ":" + item.optLong("IV_ID") + ":" + item.optLong("PS_ID")
                                + ":" + item.optLong("Product_ID") + ":" + item.optLong("LotID")
                                + ":" + item.optLong("Status_ID");
                        if (financeStocktake || seen.add(identity)) {
                            currentItems.add(item);
                        }
                    }
                }
                if (currentItems.isEmpty()) {
                    ToastUtil.showFailureShort("没有查询到物料");
                } else if (currentItems.size() == 1) {
                    selectItem(currentItems.get(0), null);
                    if (countCategory == 1) {
                        scanFor = "";
                    }
                    requestScannerInputFocus();
                } else {
                    showItemCandidateDialog(currentItems, null);
                }
            } catch (Exception e) {
                ToastUtil.showFailureShort("查询物料结果解析失败");
            }
        }
    }

    private class JobActionAsyncTask extends AsyncTask<String, Void, WsResult> {
        @Override
        protected WsResult doInBackground(String... params) {
            return WebServiceUtil.op_CheckInventory_JobActionV3_New(params[0]);
        }

        @Override
        protected void onPostExecute(WsResult result) {
            if (result == null || !result.getResult()) {
                showError(result, "作业操作失败");
                return;
            }
            try {
                JSONObject root = new JSONObject(result.getInfo());
                JSONObject status = firstObject(root, "Result");
                if (status != null && !status.optBoolean("Accepted", true)) {
                    ToastUtil.showFailureShort(status.optString("Message", "作业操作未被接受"));
                    return;
                }
                long newSessionId = status == null ? 0 : status.optLong("CountSession_ID", 0);
                if (newSessionId > 0) {
                    countSessionId = newSessionId;
                }
                ToastUtil.showSuccessShort(status == null ? "作业操作成功" : status.optString("Message", "作业操作成功"));
                if (countSessionId > 0) {
                    new JobQueryAsyncTask("Dashboard").execute();
                } else {
                    new JobQueryAsyncTask("Jobs").execute();
                }
            } catch (Exception e) {
                ToastUtil.showFailureShort("作业操作成功，但解析失败");
            }
        }
    }

    private class RecordWriteAsyncTask extends AsyncTask<String, Void, WsResult> {
        private final String operation;

        RecordWriteAsyncTask(String operation) {
            this.operation = operation;
        }

        @Override
        protected WsResult doInBackground(String... params) {
            if ("Correct".equals(operation)) {
                return WebServiceUtil.op_CheckInventory_CorrectV3_New(params[0]);
            }
            return WebServiceUtil.op_CheckInventory_VoidV3_New(params[0]);
        }

        @Override
        protected void onPostExecute(WsResult result) {
            if (result == null || !result.getResult()) {
                showError(result, operation + "操作失败");
                return;
            }
            ToastUtil.showSuccessShort(operation + "操作成功");
            refreshLocationResult();
        }
    }

    private JSONObject parseTaskCode(String value) throws JSONException {
        String text = value == null ? "" : value.trim();
        java.util.regex.Matcher path = java.util.regex.Pattern.compile("/ic/(\\d+)/(\\d+)").matcher(text);
        if (path.find()) {
            JSONObject json = new JSONObject();
            json.put("LabelCI_ID", Long.parseLong(path.group(1)));
            json.put("No", Integer.parseInt(path.group(2)));
            putTaskContext(json);
            return json;
        }
        java.util.regex.Matcher ci = java.util.regex.Pattern.compile("CI_ID=(\\d+)").matcher(text);
        java.util.regex.Matcher no = java.util.regex.Pattern.compile("No=(\\d+)").matcher(text);
        if (ci.find() && no.find()) {
            JSONObject json = new JSONObject();
            json.put("LabelCI_ID", Long.parseLong(ci.group(1)));
            json.put("No", Integer.parseInt(no.group(1)));
            putTaskContext(json);
            return json;
        }
        return null;
    }

    private void putTaskContext(JSONObject json) throws JSONException {
        putTaskScopeVersion(json);
        json.put("Warehouse_ID", warehouseId);
        json.put("Bu_ID", buId);
        json.put("Ac_Type", acType);
        json.put("CountSession_ID", countSessionId);
        json.put("CI_ID", ciId);
        json.put("Purpose", purpose);
        if (!financeStocktake) {
            json.put("WorkshopReviewOffer", 1);
        }
    }

    private void putTaskScopeVersion(JSONObject json) throws JSONException {
        if (!financeStocktake) {
            json.put("TaskScopeVersion", REAL_TASK_SCOPE_VERSION);
        }
    }

    private class ScopeListAsyncTask extends AsyncTask<Void, Void, WsResult> {
        @Override
        protected WsResult doInBackground(Void... params) {
            return WebServiceUtil.op_CheckInventory_ScopeListV2(buId, warehouseId, acType,
                    UserSingleton.get().getHRName(), "");
        }

        @Override
        protected void onPostExecute(WsResult result) {
            if (result == null || !result.getResult()) {
                showError(result, "获取草稿作业失败");
                return;
            }
            showScopeSessionDialog(result.getInfo());
        }
    }

    private void showScopeSessionDialog(String json) {
        try {
            JSONObject root = new JSONObject(json);
            JSONArray sessions = root.optJSONArray("Sessions");
            if (sessions == null || sessions.length() == 0) {
                ToastUtil.showFailureShort("没有可用的草稿作业");
                return;
            }
            String[] items = new String[sessions.length()];
            for (int i = 0; i < sessions.length(); i++) {
                JSONObject bean = sessions.getJSONObject(i);
                items[i] = bean.optString("CountSession_Name", "")
                        + "\n作业ID：" + bean.optLong("CountSession_ID", 0)
                        + " " + bean.optString("ScopeStatusName", "");
            }
            new AlertDialog.Builder(StockCheckPartInvCommonNewActivity.this)
                    .setTitle("选择草稿作业")
                    .setItems(items, (dialog, which) -> {
                        JSONObject bean = sessions.optJSONObject(which);
                        if (bean != null) {
                            scopeSessionId = bean.optLong("CountSession_ID", 0);
                            scopeSessionName = bean.optString("CountSession_Name", "");
                            scopeEditable = bean.optBoolean("ScopeEditable", false);
                            tvScopeSession.setText("已选择：" + scopeSessionName
                                    + (scopeEditable ? "（可扫范围）" : "（已启用/结束，仅可查看）"));
                        }
                    })
                    .show();
        } catch (Exception e) {
            tvScopeSession.setText("解析草稿作业失败");
        }
    }

    private class ScopeLocationsAsyncTask extends AsyncTask<Void, Void, WsResult> {
        @Override
        protected WsResult doInBackground(Void... params) {
            return WebServiceUtil.op_CheckInventory_ScopeLocationsV2((int) scopeSessionId, buId, warehouseId, acType,
                    UserSingleton.get().getHRName(), "");
        }

        @Override
        protected void onPostExecute(WsResult result) {
            if (result == null || !result.getResult()) {
                showError(result, "查看范围失败");
                return;
            }
            try {
                JSONObject root = new JSONObject(result.getInfo());
                JSONArray locations = root.optJSONArray("Locations");
                int count = locations == null ? 0 : locations.length();
                tvScopeSession.setText("当前范围：" + count + " 个库位");
            } catch (Exception e) {
                tvScopeSession.setText("范围信息：" + result.getInfo());
            }
        }
    }

    private class ScopeScanAsyncTask extends AsyncTask<String, Void, WsResult> {
        @Override
        protected WsResult doInBackground(String... params) {
            return WebServiceUtil.op_CheckInventory_ScopeScanV2(params[0], (int) scopeSessionId, buId, warehouseId, acType,
                    UserSingleton.get().getHRName(), "");
        }

        @Override
        protected void onPostExecute(WsResult result) {
            isProcessingScan = false;
            if (result == null || !result.getResult()) {
                showError(result, "扫描范围失败");
                return;
            }
            try {
                JSONObject root = new JSONObject(result.getInfo());
                JSONObject status = firstObject(root, "Result");
                if (status != null) {
                    tvScopeSession.setText(status.optString("Message", "扫描范围成功"));
                    if (!status.optBoolean("Accepted", true)) {
                        ToastUtil.showFailureShort(status.optString("Message", "扫描范围未被接受"));
                    } else {
                        ToastUtil.showSuccessShort(status.optString("Message", "扫描范围成功"));
                    }
                }
            } catch (Exception e) {
                tvScopeSession.setText("扫描范围成功：" + result.getInfo());
            }
        }
    }

    private class JobQueryAsyncTask extends AsyncTask<Void, Void, WsResult> {
        private final String view;
        private final String searchText;
        private final int requestWarehouseId;
        private final long requestSessionId;
        private final int requestVersion;

        JobQueryAsyncTask(String view) {
            this(view, "");
        }

        JobQueryAsyncTask(String view, String searchText) {
            this.view = view;
            this.searchText = searchText;
            requestWarehouseId = warehouseId;
            requestSessionId = "Jobs".equals(view) ? 0 : countSessionId;
            requestVersion = ++jobQueryVersion;
        }

        @Override
        protected WsResult doInBackground(Void... params) {
            try {
                JSONObject json = new JSONObject();
                json.put("Warehouse_ID", requestWarehouseId);
                json.put("Bu_ID", buId);
                json.put("Ac_Type", acType);
                json.put("View", view);
                json.put("CountSession_ID", requestSessionId);
                json.put("SearchText", searchText);
                return WebServiceUtil.op_CheckInventory_JobQueryV3_New(json.toString());
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(WsResult result) {
            // 切仓或重选作业后，旧工作台的回包不能覆盖新作业的盘点表。
            if (isFinishing() || isDestroyed() || requestVersion != jobQueryVersion
                    || requestWarehouseId != warehouseId
                    || (!"Jobs".equals(view) && requestSessionId != countSessionId)) {
                return;
            }
            if (result == null || !result.getResult()) {
                showError(result, "查询盘点作业失败");
                return;
            }
            if ("Jobs".equals(view)) {
                showJobSelectDialog(result.getInfo());
            } else if ("Dashboard".equals(view)) {
                showSheetSelectDialog(result.getInfo());
            } else {
                showResultInfoDialog(view, result.getInfo());
            }
        }
    }

    private String countSessionStatusName(int status) {
        switch (status) {
            case 0:
                return "未启用";
            case 1:
                return "已启用";
            case 2:
                return "已结束";
            default:
                return "状态未知";
        }
    }

    private static class CountPickerRow {
        final String title, detail;
        final boolean selected, enabled;

        CountPickerRow(String title, String detail, boolean selected, boolean enabled) {
            this.title = title;
            this.detail = detail;
            this.selected = selected;
            this.enabled = enabled;
        }
    }

    private AlertDialog.Builder countPicker(String title, CountPickerRow[] rows,
                                            DialogInterface.OnClickListener listener) {
        return new AlertDialog.Builder(this)
                .setTitle(title)
                .setNegativeButton("取消", null)
                .setAdapter(new ArrayAdapter<CountPickerRow>(this, android.R.layout.simple_list_item_1, rows) {
                    @Override
                    public boolean areAllItemsEnabled() {
                        return false;
                    }

                    @Override
                    public boolean isEnabled(int position) {
                        return rows[position].enabled;
                    }

                    @Override
                    public View getView(int position, View convertView, ViewGroup parent) {
                        CountPickerRow row = rows[position];
                        CountPickerRowView view = convertView instanceof CountPickerRowView
                                ? (CountPickerRowView) convertView : new CountPickerRowView();
                        view.bind(row);
                        return view;
                    }
                }, listener);
    }

    private class CountPickerRowView extends LinearLayout {
        private final TextView name;
        private final TextView detail;
        private final ImageView arrow;

        CountPickerRowView() {
            super(StockCheckPartInvCommonNewActivity.this);
            setGravity(Gravity.CENTER_VERTICAL);
            setMinimumHeight(pickerDp(72));
            LinearLayout labels = new LinearLayout(getContext());
            labels.setOrientation(VERTICAL);
            name = new TextView(getContext());
            name.setTextSize(16);
            name.setTypeface(null, Typeface.BOLD);
            allowCompleteJobName(name);
            labels.addView(name, new LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT));
            detail = new TextView(getContext());
            detail.setTextSize(13);
            detail.setPadding(0, pickerDp(3), 0, 0);
            labels.addView(detail);
            addView(labels, new LayoutParams(0, LayoutParams.WRAP_CONTENT, 1));
            arrow = new ImageView(getContext());
            arrow.setImageResource(R.mipmap.ic_arrow_right_dark_gray);
            LayoutParams arrowParams = new LayoutParams(pickerDp(16), pickerDp(16));
            arrowParams.leftMargin = pickerDp(12);
            addView(arrow, arrowParams);
        }

        void bind(CountPickerRow row) {
            name.setText(row.title);
            detail.setText(row.selected ? row.detail + " · 当前已选" : row.detail);
            name.setTextColor(row.enabled ? 0xFF172A35 : 0xFF56636C);
            detail.setTextColor(row.selected ? 0xFF126263 : 0xFF455A66);
            arrow.setVisibility(row.enabled ? VISIBLE : INVISIBLE);

            StateListDrawable states = new StateListDrawable();
            states.addState(new int[]{android.R.attr.state_pressed}, pickerShape(0xFFD2E9E8, 0xFF488985));
            states.addState(new int[]{android.R.attr.state_focused}, pickerShape(0xFFD2E9E8, 0xFF488985));
            int fill = row.selected ? 0xFFE5F4F2 : (row.enabled ? 0xFFF3F7F8 : 0xFFF2F3F4);
            int border = row.selected ? 0xFF488985 : 0xFFCCD8DD;
            states.addState(new int[0], pickerShape(fill, border));
            setBackground(states);
            setPadding(pickerDp(26), pickerDp(14), pickerDp(24), pickerDp(14));
        }
    }

    private InsetDrawable pickerShape(int fill, int border) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(fill);
        background.setStroke(pickerDp(1), border);
        background.setCornerRadius(pickerDp(6));
        return new InsetDrawable(background, pickerDp(12), pickerDp(3), pickerDp(12), pickerDp(3));
    }

    private int pickerDp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private void showJobSelectDialog(String json) {
        try {
            JSONObject root = new JSONObject(json);
            JSONArray sessions = root.optJSONArray("Sessions");
            if (sessions == null || sessions.length() == 0) {
                ToastUtil.showFailureShort("没有可用的盘点作业，请在PC端创建后选择");
                return;
            }
            CountPickerRow[] items = new CountPickerRow[sessions.length()];
            for (int i = 0; i < sessions.length(); i++) {
                JSONObject bean = sessions.getJSONObject(i);
                long id = bean.optLong("CountSession_ID", 0);
                String name = bean.optString("CountSession_Name", "").trim();
                items[i] = new CountPickerRow(TextUtils.isEmpty(name) ? "盘点作业 #" + id : name,
                        "作业 #" + id + " · " + countSessionStatusName(bean.optInt("SessionStatus", -1)),
                        id == countSessionId, true);
            }
            countPicker("选择盘点作业", items, (dialog, which) -> {
                        JSONObject bean = sessions.optJSONObject(which);
                        if (bean != null) {
                            long selectedSessionId = bean.optLong("CountSession_ID", 0);
                            if (selectedSessionId <= 0) {
                                ToastUtil.showFailureShort("未取得有效的盘点作业号");
                                return;
                            }
                            if (selectedSessionId == countSessionId) {
                                // 重开同一作业的选表列表时保留当前盘点现场。
                                new JobQueryAsyncTask("Dashboard").execute();
                                return;
                            }
                            countSessionId = selectedSessionId;
                            countSessionName = bean.optString("CountSession_Name", "");
                            sessionStateVersion = bean.optString("StateVersion", "");
                            countCategory = bean.optInt("CountCategory", 0);
                            sessionStatus = bean.optInt("SessionStatus", 0);
                            applyCountCategoryUi();
                            legacyTaskScanRequired = false;
                            resetTaskCodeModeToLocalDefault();
                            needsLocationForPolicy = false;
                            pendingBindLocationBarcode = "";
                            pendingBindRequestId = "";
                            ciId = 0;
                            purpose = 0;
                            labelCiId = 0;
                            taskNo = 0;
                            resetAllAfterComplete();
                            updateTaskInfo();
                            updateInventorySessionText();
                            updateTaskModeSwitchButton();
                            new JobQueryAsyncTask("Dashboard").execute();
                        }
                    })
                    .show();
        } catch (Exception e) {
            ToastUtil.showFailureShort("解析盘点作业失败");
        }
    }

    private void showSheetSelectDialog(String json) {
        try {
            JSONObject root = new JSONObject(json);
            JSONObject session = firstObject(root, "Session");
            if (session == null || session.optLong("CountSession_ID", 0) != countSessionId) {
                ToastUtil.showFailureLong("未取得当前作业的信息，请从作业列表重新选择");
                return;
            }
            int currentStatus = session.optInt("SessionStatus", -1);
            if (currentStatus != 1) {
                if (currentStatus == 0) {
                    ToastUtil.showFailureLong("当前盘点作业尚未启用，请在PC端启用后再选择盘点表");
                } else if (currentStatus == 2) {
                    ToastUtil.showFailureLong("当前盘点作业已结束，不能继续盘点或复核，可查看结果");
                } else {
                    ToastUtil.showFailureLong("未取得当前作业的有效状态，请重新选择作业");
                }
                return;
            }
            sessionStateVersion = session.optString("StateVersion", sessionStateVersion);
            JSONArray sheets = root.optJSONArray("Sheets");
            if (sheets == null) {
                ToastUtil.showFailureLong("服务未返回盘点表列表，请重试或核对服务版本");
                return;
            }
            if (sheets.length() == 0) {
                ToastUtil.showFailureLong("作业已启用，但该作业下尚无盘点表。请在PC端核对作业号及表归属");
                return;
            }
            CountPickerRow[] items = new CountPickerRow[sheets.length()];
            boolean hasReviewSheet = false;
            for (int i = 0; i < sheets.length(); i++) {
                JSONObject bean = sheets.getJSONObject(i);
                int p = bean.optInt("Purpose", 0);
                if (p == 1) {
                    hasReviewSheet = true;
                }
                long id = bean.optLong("CI_ID", 0);
                String name = bean.optString("CI_Name", "").trim();
                boolean frozen = bean.optBoolean("Frozen", false);
                items[i] = new CountPickerRow(TextUtils.isEmpty(name) ? "盘点表 #" + id : name,
                        "表 #" + id + " · " + (p == 0 ? "正常盘点" : "复核")
                                + (frozen ? " · 已冻结" : ""), id == ciId, !frozen);
            }
            countPicker(hasReviewSheet ? "选择盘点表" : "选择盘点表（本作业未建复核表）",
                    items, (dialog, which) -> {
                        JSONObject bean = sheets.optJSONObject(which);
                        if (bean != null) {
                            if (bean.optBoolean("Frozen", false)) {
                                ToastUtil.showFailureLong("所选盘点表已冻结，不能录入。请选择其他表或联系管理员");
                                return;
                            }
                            // 先确定表和用途，再重置上一张表的任务、库位及扫码去重记录。
                            countSessionName = session.optString("CountSession_Name", countSessionName);
                            sessionStatus = currentStatus;
                            countCategory = session.optInt("CountCategory", countCategory);
                            ciId = bean.optLong("CI_ID", 0);
                            workshopBoardType = bean.optInt("WorkshopBoardType", 0);
                            updateWarehouseContext();
                            purpose = bean.optInt("Purpose", 0);
                            applyServerTaskCodeMode(session.optString("TaskCodeMode", ""));
                            needsLocationForPolicy = session.optBoolean("NeedsLocationForPolicy", false);
                            applyServerTaskCodeMode(bean.optString("TaskCodeMode", ""));
                            needsLocationForPolicy = bean.optBoolean("NeedsLocationForPolicy", needsLocationForPolicy);
                            applyCountCategoryUi();
                            labelCiId = 0;
                            taskNo = 0;
                            resetAllAfterComplete();
                            lastProcessedBarcode = "";
                            lastProcessedBarcodeTime = 0;
                            inputEditText.setText("");
                            legacyTaskScanRequired = shouldScanTaskCodeForCurrentMode();
                            pendingBindLocationBarcode = "";
                            pendingBindRequestId = "";
                            updateTaskInfo();
                            updateInventorySessionText();
                            updateTaskModeSwitchButton();
                            // codex by john 2026-12-06 - 大盘默认扫库位自动绑号；后台关闭时回退到原任务码流程。
                            if (countCategory == 1) {
                                if (shouldUseBindTaskFlow()) {
                                    scanFor = "Location";
                                    ToastUtil.showSuccessShort(needsLocationForPolicy
                                            ? "大盘盘点：请先扫描库位，系统将确定任务码模式"
                                            : "大盘盘点：请扫描库位，将自动分配任务号");
                                } else {
                                    scanFor = "Task";
                                    ToastUtil.showToastShort("下一步：扫描任务码");
                                }
                            } else {
                                scanFor = "Location";
                            }
                            inputEditText.requestFocus();
                        }
                    })
                    .show();
        } catch (Exception e) {
            ToastUtil.showFailureShort("解析盘点表失败");
        }
    }

    private class ScanLocationAsyncTask extends AsyncTask<String, Void, WsResult> {
        // 沿用库位时，校验通过后才接着查已经扫到的物料或打开输入框。
        private final Runnable onReady;

        ScanLocationAsyncTask(Runnable onReady) {
            this.onReady = onReady;
        }

        @Override
        protected WsResult doInBackground(String... params) {
            try {
                JSONObject json = buildBaseInventoryJson();
                json.put("LocationBarcode", params[0]);
                return financeStocktake ? callFinanceV3("V3Location", json)
                        : WebServiceUtil.op_CheckInventory_ScanLocationV3_New(json.toString());
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(WsResult result) {
            isProcessingScan = false;
            if (result == null || !result.getResult()) {
                resetTaskAfterLocationFailure();
                showError(result, "扫描库位失败");
                return;
            }
            try {
                JSONObject root = new JSONObject(result.getInfo());
                JSONObject status = firstObject(root, "Result");
                if (status == null) {
                    status = new JSONObject();
                }
                if (!status.optBoolean("Accepted", true)) {
                    resetTaskAfterLocationFailure();
                    ToastUtil.showFailureShort(status.optString("Message", "库位未被接受"));
                    return;
                }
                JSONObject location = firstObject(root, "Location");
                if (location != null) {
                    istId = location.optLong("IST_ID", 0);
                    subIstId = location.optLong("Sub_IST_ID", 0);
                    locationStateVersion = location.optString("StateVersion", "");
                    String areaName = location.optString("AreaName", location.optString("IST_Name", ""));
                    String locationName = location.optString("LocationName", location.optString("Sub_Ist_Name", ""));
                    tvIst.setText(areaName);
                    tvERPIst.setText(locationName);
                }
                JSONObject scannedLocation = firstObject(root, "ScannedLocation");
                if (scannedLocation != null) {
                    String areaName = scannedLocation.optString("AreaName", "");
                    String locationName = scannedLocation.optString("LocationName", "");
                    if (!TextUtils.isEmpty(areaName)) {
                        tvIst.setText(areaName);
                    }
                    if (!TextUtils.isEmpty(locationName)) {
                        tvERPIst.setText(locationName);
                    }
                }
                countUnitId = status.optLong("CountUnit_ID", 0);
                compareMode = status.optInt("CompareMode", 0);
                canInput = status.optBoolean("CanInput", false);
                financeLocationMismatch = financeStocktake && status.optBoolean("FinanceLocationMismatch");
                if (usesTaskFirstEntry() && countCategory == 1 && (!canInput || istId <= 0)) {
                    resetTaskAfterLocationFailure();
                    ToastUtil.showFailureShort("当前任务无法在此库位录入，请重新扫描任务码");
                    return;
                }
                if (injectionStocktake) {
                    injectionLocationBarcode = locationBarcode;
                    String displayedLocation = tvERPIst.getText().toString();
                    injectionLocationName = TextUtils.isEmpty(displayedLocation) || "......".equals(displayedLocation)
                            ? tvIst.getText().toString() : displayedLocation;
                }
                savedItemCountInLocation = 0;
                labelCiId = status.optLong("LabelCI_ID", labelCiId);
                taskNo = status.optInt("No", taskNo);
                bindRecords(root.optJSONArray("Records"));
                resetLocationItemState();
                updateTaskInfo();
                scanFor = "Item";
                clearScannerInput();
                requestScannerInputFocus();
                if (onReady != null) {
                    onReady.run();
                } else {
                    if (financeLocationMismatch) {
                        ToastUtil.showToastLong("库位与初盘不符，请继续扫实际标签，可登记异常");
                    } else {
                        ToastUtil.showSuccessShort(status.optString("Message", "库位扫描成功"));
                    }
                }
            } catch (Exception e) {
                resetTaskAfterLocationFailure();
                ToastUtil.showFailureShort("解析库位结果失败");
            }
        }
    }

    private void resetTaskAfterLocationFailure() {
        if (usesTaskFirstEntry() && countCategory == 1 && taskNo > 0) {
            resetAllAfterComplete();
            clearTaskCodeState();
            resumeFirstTaskScan();
        }
    }

    private class ResolveItemAsyncTask extends AsyncTask<String, Void, WsResult> {
        private final String barcode;

        ResolveItemAsyncTask(String barcode) {
            this.barcode = barcode;
        }

        @Override
        protected WsResult doInBackground(String... params) {
            try {
                JSONObject json = buildBaseInventoryJson();
                json.put("ScanX", barcode);
                return financeStocktake ? callFinanceV3("V3Item", json)
                        : WebServiceUtil.op_CheckInventory_ResolveItemV3_New(json.toString());
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(WsResult result) {
            isProcessingScan = false;
            if (result == null || !result.getResult()) {
                showError(result, "解析物料失败");
                return;
            }
            try {
                JSONObject root = new JSONObject(result.getInfo());
                JSONArray items = root.optJSONArray("Items");
                if (items == null || items.length() == 0) {
                    if (financeStocktake && items != null) {
                        resetLocationItemState();
                        financeUnmatchedLabel = true;
                        itemScanX = barcode;
                        tvItemCode.setText(barcode);
                        tvItemName.setText("标签与初盘不符");
                        scanFor = "";
                        ToastUtil.showToastLong("标签与初盘不符，填写实盘数量后可登记异常");
                        return;
                    }
                    ToastUtil.showFailureShort("没有解析到物料");
                    return;
                }
                currentItems.clear();
                for (int i = 0; i < items.length(); i++) {
                    currentItems.add(items.getJSONObject(i));
                }
                if (currentItems.size() == 1) {
                    selectItem(currentItems.get(0), barcode);
                    if (countCategory == 1) {
                        scanFor = "";
                    }
                } else {
                    showItemCandidateDialog(currentItems, barcode);
                }
            } catch (Exception e) {
                ToastUtil.showFailureShort("解析物料结果失败");
            }
        }
    }

    private class SaveAsyncTask extends AsyncTask<String, Void, WsResult> {
        private final InventoryCountQuantity quantity;

        SaveAsyncTask(InventoryCountQuantity quantity) {
            this.quantity = quantity;
        }
        private String manuLotNo;
        private String remark;

        @Override
        protected void onPreExecute() {
            isSaving = true;
            manuLotNo = etManualLotNo.getText().toString();
            remark = etRemark.getText().toString();
        }

        @Override
        protected WsResult doInBackground(String... params) {
            try {
                JSONObject json = buildBaseInventoryJson();
                json.put("Item_ID", itemId);
                json.put("IV_ID", ivId);
                json.put("PS_ID", psId);
                json.put("Product_ID", productId);
                json.put("LotID", lotId);
                json.put("Status_ID", statusId);
                json.put("Qty", quantity.total);
                json.put("PackageN", quantity.packageCount);
                json.put("SinglePackageQty", quantity.perPackage);
                json.put("DiscreteQty", quantity.loose);
                json.put("ScanX", itemScanX);
                json.put("ManuLotNo", manuLotNo);
                json.put("Remark", remark);
                if (workshopRecord != null) {
                    json.put("CII_ID", workshopRecord.getLong("CII_ID"));
                    json.put("WorkshopRevision", true);
                    json.put("Reason", "车间复查修改");
                    json.put("WorkshopNewLabel", workshopNewLabel);
                    if (!workshopLocationBarcode.isEmpty()) {
                        json.put("LocationBarcode", workshopLocationBarcode);
                        json.put("IST_ID", 0);
                        json.put("Sub_IST_ID", 0);
                    }
                    addReviewRequestId(json);
                    return WebServiceUtil.op_CheckInventory_CorrectV3_New(json.toString());
                }
                if (financeStocktake) {
                    json.put("FinanceLine_ID", financeLineId);
                    json.put("Qty", quantity.total.toPlainString());
                    if (financeLocationMismatch || financeUnmatchedLabel) {
                        addReviewRequestId(json);
                        return callFinanceV3("V3Exception", json);
                    }
                    json.put("Request_ID", UUID.randomUUID().toString());
                    return callFinanceV3("V3Save", json);
                }
                json.put("Request_ID", UUID.randomUUID().toString());
                return WebServiceUtil.op_CheckInventory_SaveV3_New(json.toString());
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(WsResult result) {
            isSaving = false;
            if (result == null || !result.getResult()) {
                showError(result, "保存失败");
                return;
            }
            try {
                JSONObject root = new JSONObject(result.getInfo());
                JSONObject status = firstObject(root, "Result");
                if (status == null) {
                    status = new JSONObject();
                }
                if (!status.optBoolean("Accepted", true)) {
                    ToastUtil.showFailureShort(status.optString("Message", "保存未被接受"));
                    return;
                }
                if (financeStocktake) {
                    if (!status.has("FinanceHasDifference")) {
                        ToastUtil.showFailureShort("抽盘未返回保存结果，请重试");
                        return;
                    }
                    boolean difference = status.optBoolean("FinanceHasDifference");
                    boolean exception = status.optBoolean("FinanceException");
                    resetAllAfterComplete();
                    clearTaskCodeState();
                    resumeFirstTaskScan();
                    if (exception) {
                        ToastUtil.showToastLong("库位或标签不符，异常已登记，初盘未修改");
                    } else if (difference) {
                        ToastUtil.showToastLong("与初盘不一致，已记录差异");
                    } else {
                        ToastUtil.showSuccessShort("抽盘一致，已保存");
                    }
                    return;
                }
                if (workshopRecord != null) {
                    cancelWorkshopReview();
                    ToastUtil.showSuccessShort("复查修改已保存，原记录已留痕");
                    return;
                }
                countUnitId = status.optLong("CountUnit_ID", countUnitId);
                compareMode = status.optInt("CompareMode", compareMode);
                canInput = status.optBoolean("CanInput", canInput);
                locationStateVersion = status.optString("StateVersion", locationStateVersion);
                savedItemCountInLocation++;
                if (!TextUtils.isEmpty(itemScanX)) {
                    savedItemScanSet.add(itemScanX);
                }
                bindRecords(root.optJSONArray("Records"));
                ToastUtil.showSuccessShort("保存成功");
                if (countCategory == 1) {
                    completeLargeCountTask();
                } else {
                    resetLocationItemState();
                    requestScannerInputFocus();
                    if (!canInput) {
                        ToastUtil.showToastShort("当前库位不可继续录入");
                    }
                }
            } catch (Exception e) {
                ToastUtil.showFailureShort("保存成功，但解析返回结果失败");
            }
        }
    }

    private void addReviewRequestId(JSONObject request) throws JSONException {
        String payload = request.toString();
        if (!reviewPayload.equals(payload)) {
            reviewPayload = payload;
            reviewRequestId = UUID.randomUUID().toString();
        }
        request.put("Request_ID", reviewRequestId);
    }

    private class LocationResultAsyncTask extends AsyncTask<Void, Void, WsResult> {
        @Override
        protected WsResult doInBackground(Void... params) {
            try {
                return WebServiceUtil.op_CheckInventory_LocationResultV3_New(buildBaseInventoryJson().toString());
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(WsResult result) {
            if (result == null || !result.getResult()) {
                showError(result, "刷新库位失败");
                return;
            }
            try {
                JSONObject root = new JSONObject(result.getInfo());
                JSONObject status = firstObject(root, "Result");
                if (status == null) {
                    status = new JSONObject();
                }
                countUnitId = status.optLong("CountUnit_ID", countUnitId);
                compareMode = status.optInt("CompareMode", compareMode);
                canInput = status.optBoolean("CanInput", canInput);
                locationStateVersion = status.optString("StateVersion", locationStateVersion);
                bindRecords(root.optJSONArray("Records"));
                ToastUtil.showSuccessShort(status.optString("Message", "库位结果已刷新"));
            } catch (Exception e) {
                ToastUtil.showFailureShort("刷新库位失败");
            }
        }
    }

    private class CompleteAsyncTask extends AsyncTask<Boolean, Void, WsResult> {
        @Override
        protected void onPreExecute() {
            isCompleting = true;
        }

        @Override
        protected WsResult doInBackground(Boolean... params) {
            try {
                JSONObject json = buildBaseInventoryJson();
                json.put("EmptyConfirmed", params[0]);
                json.put("Request_ID", UUID.randomUUID().toString());
                return WebServiceUtil.op_CheckInventory_CompleteV3_New(json.toString());
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(WsResult result) {
            isCompleting = false;
            if (result == null || !result.getResult()) {
                showError(result, "完成库位失败");
                return;
            }
            try {
                JSONObject root = new JSONObject(result.getInfo());
                JSONObject status = firstObject(root, "Result");
                if (status == null) {
                    status = new JSONObject();
                }
                if (!status.optBoolean("Accepted", true)) {
                    ToastUtil.showFailureShort(status.optString("Message", "完成库位未被接受"));
                    return;
                }
                locationStateVersion = status.optString("StateVersion", locationStateVersion);
                ToastUtil.showSuccessShort(countCategory == 1 ? "本任务已完成" : "完成库位成功");
                if (usesTaskFirstEntry() && countCategory == 1 && purpose == 0 && taskNo > 0) {
                    lastCompletedTaskNo = taskNo;
                }
                resetAllAfterComplete();
                if (countCategory == 1) {
                    labelCiId = 0;
                    taskNo = 0;
                    updateTaskInfo();
                    updateTaskModeSwitchButton();
                }
                if (countCategory == 1) {
                    scanFor = legacyTaskScanRequired ? "Task" : "Location";
                } else {
                    scanFor = "Location";
                }
                updateTaskInfo();
                inputEditText.requestFocus();
            } catch (Exception e) {
                ToastUtil.showFailureShort("完成库位成功，但解析返回结果失败");
            }
        }
    }

    private class QueryProductStockAsyncTask extends AsyncTask<String, Void, List<ProductsEntity>> {
        @Override
        protected List<ProductsEntity> doInBackground(String... params) {
            String keyword = params != null && params.length > 0 ? params[0] : "";
            String json = WebServiceUtil.getQueryInv(buId, 2, keyword, 1, 20);
            if (TextUtils.isEmpty(json)) {
                return null;
            }
            try {
                return new Gson().fromJson(json,
                        new TypeToken<List<ProductsEntity>>() {
                        }.getType());
            } catch (Exception e) {
                return null;
            }
        }

        @Override
        protected void onPostExecute(List<ProductsEntity> result) {
            if (result == null || result.isEmpty()) {
                productsEntityList = null;
                productSearchRecyclerView.setAdapter(null);
                productSearchLayout.setVisibility(View.GONE);
                originalDataLayout.setVisibility(View.VISIBLE);
                ToastUtil.showFailureShort("没有查询到物料");
                return;
            }

            productsEntityList = result;
            AdapterProInv adapter = new AdapterProInv(
                    StockCheckPartInvCommonNewActivity.this, productsEntityList);
            productSearchRecyclerView.setAdapter(adapter);
            productSearchLayout.setVisibility(View.VISIBLE);
            originalDataLayout.setVisibility(View.GONE);
        }
    }
}
