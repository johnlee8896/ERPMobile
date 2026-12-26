package com.chinashb.www.mobileerp;

import android.annotation.TargetApi;
import android.app.AlertDialog;
import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.os.AsyncTask;
import android.os.Build;
import android.os.Bundle;
import android.support.annotation.RequiresApi;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import com.chinashb.www.mobileerp.basicobject.UserInfoEntity;
import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.bean.BUItemBean;
import com.chinashb.www.mobileerp.bean.MobileFeatureItemBean;
import com.chinashb.www.mobileerp.bean.MobileFeatureMenuBean;
import com.chinashb.www.mobileerp.bean.StockPermittedBean;
import com.chinashb.www.mobileerp.bucompanydelivery.NewPartBuCompanyDeliverySystemActivity;
import com.chinashb.www.mobileerp.commonactivity.CommonSelectItemActivity;
import com.chinashb.www.mobileerp.commonactivity.NetWorkReceiver;
import com.chinashb.www.mobileerp.funs.CommonUtil;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.printer.MobilePrinterActivity;
import com.chinashb.www.mobileerp.shipment.NewAllShipmentAccountDeliveryManagement;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.talk.MessageManageActivity;
import com.chinashb.www.mobileerp.task.TaskCreateSimpleActivity;
import com.chinashb.www.mobileerp.task.TasksActivity;
import com.chinashb.www.mobileerp.utils.IntentConstant;
import com.chinashb.www.mobileerp.utils.JsonUtil;
import com.chinashb.www.mobileerp.utils.MWPrefKeys;
import com.chinashb.www.mobileerp.utils.MobileFeaturePermissionStore;
import com.chinashb.www.mobileerp.utils.LanguageHelper;
import com.chinashb.www.mobileerp.utils.StringConstantUtil;
import com.chinashb.www.mobileerp.utils.ToastUtil;
import com.chinashb.www.mobileerp.warehouse.StockCheckPartInvCommonNewActivity;
import com.chinashb.www.mobileerp.warehouse.StockPartMainActivity;
import com.chinashb.www.mobileerp.warehouse.StocktakeFinanceActivity;
import com.chinashb.www.mobileerp.widget.CommAlertDialog;
import com.chinashb.www.mobileerp.widget.OnDialogViewClickListener;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.umeng.analytics.MobclickAgent;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.Serializable;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;


public class MobileMainActivity extends BaseActivity implements View.OnClickListener {

    private TextView warehousePartTextView;
    private TextView warehouseProductTextView;
    private TextView conversationTextView;
    private TextView foodOrderTextView;
    private TextView wageQueryTextView;
    private TextView sendGoodsTextView;
    private TextView tradeDeliveryManagementTextView;
    private TextView attendanceTextView;
    private TextView taskTextView;
    private TextView planTextView;
    private TextView planNewTextView;
    private TextView switchBUTextView;
    private TextView userNameTextView;
    private TextView nucleinTextView;
    private TextView versionTextView;
    private ImageView avatarImageView;
    private TextView testEnvironmentTextView;
    private TextView printTextView;
    private TextView zebra328PlusDebugTextView;
    private TextView getImageTextView;
    private TextView workReportingTextView;
    private TextView languageSwitchTextView;

    private NetWorkReceiver netWorkReceiver;
    private boolean isFromNamePwdCheck = false;
    private boolean mobileFeatureMenuLoadStarted;
    private boolean partStocktakeGrantLoading;
    private static final String PART_STOCKTAKE_DIRECT = "PART_STOCKTAKE_DIRECT";

    /**
     * 获取当前app version code
     */
    public static long getAppVersionCode(Context context) {
        long appVersionCode = 0;
        try {
            PackageInfo packageInfo = context.getApplicationContext()
                    .getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
//                appVersionCode = packageInfo.versionCode;
//            } else {
//                appVersionCode = packageInfo.versionCode;
//            }
            appVersionCode = packageInfo.versionCode;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("", e.getMessage());
        }
        return appVersionCode;
    }

    /**
     * 获取当前app version name
     */
    public static String getAppVersionName(Context context) {
        String appVersionName = "";
        try {
            PackageInfo packageInfo = context.getApplicationContext()
                    .getPackageManager()
                    .getPackageInfo(context.getPackageName(), 0);
            appVersionName = packageInfo.versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e("", e.getMessage());
        }
        return appVersionName;
    }

    @TargetApi(Build.VERSION_CODES.CUPCAKE)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        registerNetReceiver();
        setContentView(R.layout.activity_mobile_main);
        getViewFromXML();

        setViewListeners();
        if (UserSingleton.get().isTestEnvironment()){
            testEnvironmentTextView.setVisibility(View.VISIBLE);
        }else{
            testEnvironmentTextView.setVisibility(View.GONE);

        }
        int HRID = getIntent().getIntExtra(IntentConstant.Intent_Extra_hr_id, -1);
        isFromNamePwdCheck = getIntent().getBooleanExtra(IntentConstant.Intent_Extra_from_name_pwd, false);
        if (isFromNamePwdCheck) {
            if (HRID > 0) {
                GetHrNameAsyncTask task = new GetHrNameAsyncTask();
                task.execute(String.valueOf(HRID));
            }
        } else {
            userNameTextView.setText((UserSingleton.get().getUserInfo() != null ? UserSingleton.get().getUserInfo().getBu_Name() : ""
            ) + ":" + UserSingleton.get().getHRName());
            loadMobileFeatureMenuIfLoggedIn();
        }

        GetStockPermittedListAsyncTask permittedListAsyncTask = new GetStockPermittedListAsyncTask();
        permittedListAsyncTask.execute();
        // 2026-07-10 静默拉取备料一键出库 Batch 方法名，失败不提示
        new GetMWBatchMethodAsyncTask().execute();

        if (UserSingleton.get().getHRID() == 26009 || UserSingleton.get().getHRID() == 21618) {
            nucleinTextView.setVisibility(View.VISIBLE);
        } else {
            nucleinTextView.setVisibility(View.GONE);
        }
//        Date date = new Date() ;
//
//        date.setTime(System.currentTimeMillis());
        initVersion();
        if (getAppVersionCode(MobileMainActivity.this) < 59 ){

            CommAlertDialog.DialogBuilder builder = new CommAlertDialog.DialogBuilder(MobileMainActivity.this)
                    .setTitle("").setMessage(getString(R.string.main_version_outdated_message))
                    .setLeftText(getString(R.string.ok));


            builder.setOnViewClickListener(new OnDialogViewClickListener() {
                @Override
                public void onViewClick(Dialog dialog, View v, int tag) {
                    switch (tag) {
                        case CommAlertDialog.TAG_CLICK_LEFT:
                            CommonUtil.doLogout(MobileMainActivity.this);
                            dialog.dismiss();
                            break;
                    }
                }
            });
            builder.create().show();
        }

    }

    @Override
    protected void onResume() {
        //设置为竖屏幕
        if (getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }
        super.onResume();
    }


    /**
     * 静默从服务器拉取备料一键出库方法名并缓存到 SharedPreferences，
     * 失败不做任何提示，由消费方 fallback 到默认值 Batch4。
     */
    private class GetMWBatchMethodAsyncTask extends AsyncTask<Void, Void, String> {
        @Override
        protected String doInBackground(Void... voids) {
            return WebServiceUtil.getCommitMWNewIssueItemImproveBatchMethod();
        }

        @Override
        protected void onPostExecute(String method) {
            if (method != null && !method.isEmpty()) {
                getSharedPreferences(MWPrefKeys.KEY_MW_BATCH_METHOD, MODE_PRIVATE)
                        .edit()
                        .putString(MWPrefKeys.KEY_MW_BATCH_METHOD, method)
                        .apply();
            }
        }
    }

    /**
     * codex by john 2026-11-21 - 登录后静默拉取人员功能按钮名单。
     * 失败时不清除缓存，页面会继续使用上一次成功结果或默认菜单。
     */
    private void loadMobileFeatureMenuIfLoggedIn() {
        if (mobileFeatureMenuLoadStarted || !UserSingleton.get().hasLogin()) {
            return;
        }
        mobileFeatureMenuLoadStarted = true;
        new MobileFeatureMenuAsyncTask().execute();
    }

    private MobileFeatureMenuBean fetchMobileFeatureMenu(int hrId) {
        WsResult result = WebServiceUtil.op_Get_Mobile_Feature_Menu(hrId);
        if (result == null || !result.getResult() || TextUtils.isEmpty(result.getInfo())) {
            return null;
        }
        try {
            return JsonUtil.parseJsonToObject(result.getInfo(), MobileFeatureMenuBean.class);
        } catch (Exception e) {
            Log.e("MobileFeatureMenu", "解析人员功能按钮失败", e);
            return null;
        }
    }

    private class MobileFeatureMenuAsyncTask extends AsyncTask<Void, Void, MobileFeatureMenuBean> {
        @Override
        protected MobileFeatureMenuBean doInBackground(Void... voids) {
            return fetchMobileFeatureMenu(UserSingleton.get().getHRID());
        }

        @Override
        protected void onPostExecute(MobileFeatureMenuBean menu) {
            if (menu == null || menu.getHrId() != UserSingleton.get().getHRID()) {
                return;
            }
            MobileFeaturePermissionStore.save(menu.getHrId(), menu);
            if (!TextUtils.isEmpty(menu.getSyncMessage())) {
                Log.i("MobileFeatureMenu", menu.getSyncMessage());
            }
        }
    }

    private void checkPartStocktakeGrant(int hrId, int buId) {
        if (partStocktakeGrantLoading) {
            return;
        }
        partStocktakeGrantLoading = true;
        new AsyncTask<Void, Void, MobileFeatureMenuBean>() {
            @Override
            protected MobileFeatureMenuBean doInBackground(Void... params) {
                // 每次查实时人工授权，不用旧菜单的缓存或默认放行逻辑。
                return fetchMobileFeatureMenu(hrId);
            }

            @Override
            protected void onPostExecute(MobileFeatureMenuBean menu) {
                partStocktakeGrantLoading = false;
                UserSingleton user = UserSingleton.get();
                UserInfoEntity current = user.getUserInfo();
                if (isFinishing() || isDestroyed() || !user.hasLogin() || user.getHRID() != hrId
                        || current == null || current.getBu_ID() != buId || user.isStockPermit()) {
                    return;
                }
                if (menu == null || menu.getHrId() != hrId) {
                    ToastUtil.showToastShort("暂时无法核对新版盘点授权，请重试");
                    return;
                }
                // 独立入口不依赖旧菜单总开关，也不因历史使用记录自动授权。
                if (menu.getFeatures() != null) {
                    for (MobileFeatureItemBean feature : menu.getFeatures()) {
                        if (feature != null && "PART".equals(feature.getGroupCode())
                                && PART_STOCKTAKE_DIRECT.equals(feature.getFeatureCode())
                                && "MANUAL_ALLOW".equals(feature.getSourceType())) {
                            Intent intent = new Intent(MobileMainActivity.this, StockCheckPartInvCommonNewActivity.class);
                            intent.putExtra("Ac_Type", 1);
                            intent.putExtra(IntentConstant.Intent_Extra_check_part, true);
                            startActivity(intent);
                            return;
                        }
                    }
                }
                ToastUtil.showToastShort("当前账号未开通新版盘点入口，请联系管理员");
            }
        }.execute();
    }

    private void initVersion() {
        versionTextView.setText(getString(R.string.system_version_format, getAppVersionName(MobileMainActivity.this)));
    }

    protected void getViewFromXML() {
        avatarImageView = (ImageView) findViewById(R.id.main_avatar_imageView);
        switchBUTextView = (TextView) findViewById(R.id.main_select_bu_button);
        userNameTextView = (TextView) findViewById(R.id.tv_current_user_name);

        warehousePartTextView = (TextView) findViewById(R.id.main_warehouse_manage_part_button);
        warehouseProductTextView = findViewById(R.id.main_warehouse_manage__product_button);
        conversationTextView = (TextView) findViewById(R.id.main_message_button);
        taskTextView = (TextView) findViewById(R.id.main_task_manage_button);
        planTextView = findViewById(R.id.main_plan_button);
        planNewTextView = findViewById(R.id.main_plan_new_button);
        foodOrderTextView = findViewById(R.id.main_food_order_button);
        wageQueryTextView = findViewById(R.id.main_wage_query_button);
        sendGoodsTextView = findViewById(R.id.main_partcompany_send_goods_button);
        tradeDeliveryManagementTextView = findViewById(R.id.main_trade_delivery_management_button);
        attendanceTextView = findViewById(R.id.main_attendance_button);
        nucleinTextView = findViewById(R.id.main_nuclein_button);
        versionTextView = findViewById(R.id.main_version_button);
        testEnvironmentTextView = findViewById(R.id.tv_current_test_environment);
        printTextView = findViewById(R.id.main_print_button);
        zebra328PlusDebugTextView = findViewById(R.id.main_zebra_328plus_debug_button);
        getImageTextView = findViewById(R.id.main_get_image_button);
        workReportingTextView = findViewById(R.id.main_work_reporting_button);
        languageSwitchTextView = findViewById(R.id.main_select_switch_language_button);
    }

    protected void setViewListeners() {
        switchBUTextView.setOnClickListener(this);
        planTextView.setOnClickListener(this);
        planNewTextView.setOnClickListener(this);

        warehousePartTextView.setOnClickListener(this);
        warehouseProductTextView.setOnClickListener(this);
        conversationTextView.setOnClickListener(this);
        taskTextView.setOnClickListener(this);
        foodOrderTextView.setOnClickListener(this);
        wageQueryTextView.setOnClickListener(this);
        sendGoodsTextView.setOnClickListener(this);
        tradeDeliveryManagementTextView.setOnClickListener(this);
        attendanceTextView.setOnClickListener(this);
        nucleinTextView.setOnClickListener(this);
        versionTextView.setOnClickListener(this);
        printTextView.setOnClickListener(this);
        zebra328PlusDebugTextView.setOnClickListener(this);
        getImageTextView.setOnClickListener(this);
        workReportingTextView.setOnClickListener(this);
        languageSwitchTextView.setOnClickListener(this);
    }

    private String getSqlBu() {
        String sql = "select distinct company.Company_ID, company.Company_Chinese_Name,Company.Brief,bu.bu_id,bu.bu_name " +
                "from hr_adm " +
                "inner join bu_dep on hr_adm.Department_ID = bu_dep.Dep_ID " +
                "inner join bu on bu.bu_id=bu_dep.Bu_ID " +
                "inner join company on company.company_id=bu.Company_ID " +
                " where hr_adm.HR_ID=" + UserSingleton.get().getHRID() + " and hr_adm.deleted=0 " +
                " and bu.enabled=1 and bu.is_obsolete=0 and bu.is_virtual = 0 " +
                " Union " +
                "select distinct company.Company_ID, company.Company_Chinese_Name,Company.Brief,bu.bu_id,bu.bu_name " +
                "from hr_adm " +
                "inner join Dep_Service_Company on hr_adm.Department_ID = Dep_Service_Company.Dep_ID " +
                "inner join bu on bu.company_id=Dep_Service_Company.company_id " +
                "inner join company on company.company_id=Dep_Service_Company.Company_ID " +
                " where hr_adm.HR_ID=" + UserSingleton.get().getHRID() + " and hr_adm.deleted=0 " +
                " and bu.enabled=1 and isnull(bu.is_obsolete,0)=0 ";
        sql = "Select * From (" + sql + ") As U " +
                "Order by Company_ID, BU_ID ";
        return sql;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        //切换车间
        if (requestCode == 200 && resultCode == 1) {
            ActivityResultSelectBu(data);
            return;
        }
        if (result != null) {
            if (result.getContents() == null) {
                //new IntentIntegrator(StockPartMainActivity.this).initiateScan();
                //st/////////////art_scan_HR();
            } else {
                Toast.makeText(this, " scanned: " + result.getContents(), Toast.LENGTH_LONG).show();
                String[] qrContent;
                UserInfoEntity userInfo = new UserInfoEntity();
                if (result.getContents().contains("/")) {
                    qrContent = result.getContents().split("/");
                    if (qrContent.length >= 4) {
                        int hrId = Integer.parseInt(qrContent[2]);
                        userInfo.setHR_ID(hrId);
                        userInfo.setHrNum(qrContent[4]);
                        UserSingleton.get().setHRNO(userInfo.getHrNum());
                        GetHrNameAsyncTask task = new GetHrNameAsyncTask();
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CUPCAKE) {
                            task.execute(String.valueOf(hrId));
                        }
                    }
                }
            }
        } else {
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    public void onBackPressed() {
        CommAlertDialog.DialogBuilder builder = new CommAlertDialog.DialogBuilder(MobileMainActivity.this)
                .setTitle("").setMessage("确定要退出吗？")
                .setLeftText("确定").setRightText("取消");


        builder.setOnViewClickListener(new OnDialogViewClickListener() {
            @Override
            public void onViewClick(Dialog dialog, View v, int tag) {
                switch (tag) {
                    case CommAlertDialog.TAG_CLICK_LEFT:
//                        MobileMainActivity.this.onBackPressed();
                        dialog.dismiss();
                        finish();
                        break;
                    case CommAlertDialog.TAG_CLICK_RIGHT:
                        dialog.dismiss();
                        break;
                }
            }
        });
        builder.create().show();

    }

    @RequiresApi(api = Build.VERSION_CODES.JELLY_BEAN)
    @Override
    protected void onDestroy() {
        super.onDestroy();
//        if (netWorkReceiver == null) {
        unregisterReceiver(netWorkReceiver);
        System.out.println("注销");
//        }
    }

    protected void ActivityResultSelectBu(Intent data) {
        if (data != null) {
            BUItemBean buItemBean = data.getParcelableExtra("SelectItem");
            if (buItemBean != null) {
                UserInfoEntity userInfoEntity = new UserInfoEntity();
                userInfoEntity.setBu_ID(buItemBean.getBUId());
                userInfoEntity.setBu_Name(buItemBean.getBUName());
                userInfoEntity.setCompany_ID(buItemBean.getCompanyID());
                userInfoEntity.setCompany_Name(buItemBean.getCompanyChineseName());
                //todo 此处应用update
                userInfoEntity.setHR_ID(UserSingleton.get().getHRID());
                UserSingleton.get().setUserInfo(userInfoEntity);
                userNameTextView.setText(userInfoEntity.getBu_Name() + ":" + UserSingleton.get().getHRName());

                UserSingleton.get().setHasSwitchedBu(true);
            }
        }
    }

    private void registerNetReceiver() {
        if (netWorkReceiver == null) {
            netWorkReceiver = new NetWorkReceiver();
        }
        IntentFilter filter = new IntentFilter();
        filter.addAction(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(netWorkReceiver, filter);
    }

//    private boolean judgeStockPermit() {
////        if (UserSingleton.get().getUserInfo()  != null  ){
////            if ( UserSingleton.get().getUserInfo().getBu_Name() == null ||  UserSingleton.get().getUserInfo().getBu_Name().length() == 0){
//////                ToastUtil.showToastShort("您暂无权限进此页面!");
////                return true;
////            }
////        }
//        return UserSingleton.get().isStockPermit();
//    }

    @Override
    public void onClick(View view) {
        if (view == conversationTextView) {
            if (!UserSingleton.get().hasLogin()) {
                ToastUtil.showToastLong("请先登录");
                return;
            }
            Intent intent = new Intent(MobileMainActivity.this, MessageManageActivity.class);
            startActivity(intent);
            MobclickAgent.onEvent(this, StringConstantUtil.Umeng_event_activity_message);
        } else if (view == taskTextView) {
            if (!UserSingleton.get().hasLogin()) {
                ToastUtil.showToastLong("请先登录");
                return;
            }
            Intent intent = new Intent(MobileMainActivity.this, TasksActivity.class);
            MobclickAgent.onEvent(this, StringConstantUtil.Umeng_event_activity_task);
            startActivity(intent);
        } else if (view == warehousePartTextView) {
            if (!UserSingleton.get().hasLogin()) {
                ToastUtil.showToastLong("请先登录");
                return;
            }

            if (StocktakeFinanceActivity.openForFinance(this, 1)) {
                return;
            }
            if (!UserSingleton.get().isStockPermit()) {
                // 旧仓库权限优先沿用旧菜单；仅无旧权限的注塑、冲制人员查独立授权。
                UserInfoEntity currentUser = UserSingleton.get().getUserInfo();
                String currentBuName = currentUser == null ? null : currentUser.getBu_Name();
                if (currentBuName != null && (currentBuName.contains("注塑") || currentBuName.contains("冲制"))) {
                    checkPartStocktakeGrant(UserSingleton.get().getHRID(), currentUser.getBu_ID());
                } else {
                    ToastUtil.showToastShort("您暂无权限进此页面!");
                }
                return;
            }

            //判断是否切换过车间，如果没有，给个提示，以免弄错
            if (!UserSingleton.get().hasSwitchedBu) {
                CommAlertDialog.DialogBuilder builder = new CommAlertDialog.DialogBuilder(MobileMainActivity.this)
                        .setTitle("提示").setMessage("进入仓库操作需要相对应的车间，您是否需要切换车间？")
                        .setLeftText("确定").setRightText("取消");


                builder.setOnViewClickListener(new OnDialogViewClickListener() {
                    @Override
                    public void onViewClick(Dialog dialog, View v, int tag) {
                        switch (tag) {
                            case CommAlertDialog.TAG_CLICK_LEFT:
                                jumpToSwitchBuActivity();
                                dialog.dismiss();
                                break;
                            case CommAlertDialog.TAG_CLICK_RIGHT:
                                jumpToStockPartActivity();
                                dialog.dismiss();
                                break;
                        }
                    }
                });
                builder.create().show();
            } else {
                jumpToStockPartActivity();
            }

        } else if (view == warehouseProductTextView) {
            if (!UserSingleton.get().hasLogin()) {
                ToastUtil.showToastLong("请先登录");
                return;
            }

            if (StocktakeFinanceActivity.openForFinance(this, 2)) {
                return;
            }
            if (!UserSingleton.get().isStockPermit()) {
                ToastUtil.showToastShort("您暂无权限进此页面!");
                return;
            }
//            Intent intent = new Intent(MobileMainActivity.this, NewStockProductMainActivity.class);
            Intent intent = new Intent(MobileMainActivity.this, StockProductMainActivity.class);
            startActivity(intent);
            MobclickAgent.onEvent(this, StringConstantUtil.Umeng_event_activity_product_management);
        } else if (view == switchBUTextView) {

//            testWebApi();
//            fetchDataFromWebApi("");


            if (!UserSingleton.get().hasLogin()) {
                ToastUtil.showToastLong("请先登录");
                return;
            }
            jumpToSwitchBuActivity();

        } else if (view == planTextView) {
            if (!UserSingleton.get().hasLogin()) {
                ToastUtil.showToastLong("请先登录");
                return;
            }

            if (!UserSingleton.get().isStockPermit()) {
                ToastUtil.showToastShort("您暂无权限进此页面!");
                return;
            }

            Intent intent = new Intent(this, PlanManagerActivity.class);
            startActivity(intent);
            MobclickAgent.onEvent(this, StringConstantUtil.Umeng_event_activity_plan);
        } else if (view == planNewTextView) {
            if (!UserSingleton.get().hasLogin()) {
                ToastUtil.showToastLong("请先登录");
                return;
            }
            Intent intent = new Intent(this, PlanManagerNewActivity.class);
            startActivity(intent);
            MobclickAgent.onEvent(this, StringConstantUtil.Umeng_event_activity_plan);
        } else if (view == foodOrderTextView) {
//            Intent intent = new Intent(this,FoodOrderActivity.class);
//            startActivity(intent);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.CUPCAKE) {
                new GetTestService2AsyncTask().execute();
            }
        } else if (view == attendanceTextView) {
//            Intent intent = new Intent(this,AttendanceActivity.class);
//            Intent intent = new Intent(this,LogisticsTrackingActivity.class);
            Intent intent = new Intent(this, LocationGPSActivity.class);
            startActivity(intent);
        } else if (view == wageQueryTextView) {
            Intent intent = new Intent(this, WageQueryActivity.class);
            startActivity(intent);
        } else if (view == sendGoodsTextView) {
            Intent intent = new Intent(this, NewPartBuCompanyDeliverySystemActivity.class);
            startActivity(intent);
        } else if (view == tradeDeliveryManagementTextView) {
            Intent intent = new Intent(this, NewAllShipmentAccountDeliveryManagement.class);
            startActivity(intent);
        } else if (view == nucleinTextView) {
            Intent intent = new Intent(this, NucleinCheckActivity.class);
            startActivity(intent);
        }else if (view == printTextView) {
            Intent intent = new Intent(this, MobilePrinterActivity.class);
            startActivity(intent);
        }else if (view == zebra328PlusDebugTextView) {
            Intent intent = new Intent(this, Zebra328PlusDebugActivity.class);
            startActivity(intent);
        }else if (view == getImageTextView) {
            Intent intent = new Intent(this, NewGetPrintImageActivity.class);
            startActivity(intent);
        }else if (view == workReportingTextView) {
//            Intent intent = new Intent(this, PlanManageForWorkReportingActivity.class);
            Intent intent = new Intent(this, TaskCreateSimpleActivity.class);
            startActivity(intent);
        }else if (view == languageSwitchTextView){
//            changeLanguageNoDialog();
            showLanguageSelectorDialog();
        }
    }

    private void showLanguageSelectorDialog() {
        final String[] languageCodes = {
                LanguageHelper.LANG_ZH,
                LanguageHelper.LANG_ZH_TW,
                LanguageHelper.LANG_EN,
                LanguageHelper.LANG_MS
        };

        final String[] languageLabels = {
                getString(R.string.language_label_simplified_chinese),
                getString(R.string.language_label_traditional_chinese),
                getString(R.string.language_label_english),
                getString(R.string.language_label_malay)
        };

        String currentLangCode = LanguageHelper.getFinalLanguageCode(this);

        int checkedItem = 0;
        for (int i = 0; i < languageCodes.length; i++) {
            if (languageCodes[i].equals(currentLangCode)) {
                checkedItem = i;
                break;
            }
        }

        new AlertDialog.Builder(this)
                .setTitle(getString(R.string.language_selector_title))
                .setSingleChoiceItems(
                        languageLabels,
                        checkedItem,
                        (dialog, which) -> {
                            String selectedLangCode = languageCodes[which];
                            changeLanguage(selectedLangCode);
                            dialog.dismiss();
                        }
                )
                .setNegativeButton(getString(R.string.cancel), null)
                .show();
    }


    private void changeLanguageNoDialog() {
        String currentLang = LanguageHelper.getUserSelectedLanguage(this);

        String nextLang;

        if (currentLang == null) {
            // 用户从未选过，系统语言可能是繁体、英文等，这里我们默认先切到英文
            nextLang = LanguageHelper.LANG_EN;
        } else if (currentLang.equals(LanguageHelper.LANG_ZH)) {
            nextLang = LanguageHelper.LANG_EN;
        } else if (currentLang.equals(LanguageHelper.LANG_EN)) {
            nextLang = LanguageHelper.LANG_MS;
        } else if (currentLang.equals(LanguageHelper.LANG_MS)) {
            nextLang = LanguageHelper.LANG_ZH_TW;
        } else {
            // 比如当前是繁体，再循环回简体
            nextLang = LanguageHelper.LANG_ZH;
        }

        changeLanguage(nextLang); // 切换并重启
    }

    public String fetchDataFromWebApi(String urlString) {
        HttpURLConnection urlConnection = null;
        BufferedReader reader = null;

        try {
            URL url = new URL(urlString);
            urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("GET");
            urlConnection.connect();

            InputStreamReader streamReader = new InputStreamReader(urlConnection.getInputStream());
            reader = new BufferedReader(streamReader);

            StringBuilder stringBuilder = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                stringBuilder.append(line).append("\n");
            }

            return stringBuilder.toString();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
            if (reader != null) {
                try {
                    reader.close();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private void jumpToStockPartActivity() {
//        Intent intent = new Intent(MobileMainActivity.this, NewStockPartMainActivity.class);
        Intent intent = new Intent(MobileMainActivity.this, StockPartMainActivity.class);
        startActivity(intent);
        MobclickAgent.onEvent(this, StringConstantUtil.Umeng_event_activity_part_management);
    }

    private void jumpToSwitchBuActivity() {
        Intent intent = new Intent(MobileMainActivity.this, CommonSelectItemActivity.class);
        String sql = getSqlBu();

        List<Integer> ColWidth = new ArrayList<Integer>(Arrays.asList(50, 200, 100, 50, 180));
        List<String> ColCaption = new ArrayList<String>(Arrays.asList("Company_ID", "公司", "Brief", "Bu_ID", "车间"));
        List<String> HiddenCol = new ArrayList<String>(Arrays.asList("Company_ID", "Brief", "Bu_ID"));

        String Title = "选择车间";
        intent.putExtra("Title", Title);
        intent.putExtra("SQL", sql);
        intent.putExtra("ColWidthList", (Serializable) ColWidth);
        intent.putExtra("ColCaptionList", (Serializable) ColCaption);
        intent.putExtra("hiddenColList", (Serializable) HiddenCol);

        intent.putExtra(IntentConstant.Intent_Extra_to_select_search_from_postition, IntentConstant.Select_Search_From_Select_BU);
        startActivityForResult(intent, 200);
        MobclickAgent.onEvent(this, StringConstantUtil.Umeng_event_activity_switch_bu);
    }

    @TargetApi(Build.VERSION_CODES.CUPCAKE)
    private class GetHrNameAsyncTask extends AsyncTask<String, Void, Void> {
        @Override
        protected Void doInBackground(String... params) {
            int hrId = Integer.parseInt(params[0]);
            UserInfoEntity userInfoEntity = WebServiceUtil.getHRName_Bu(hrId);
            UserSingleton.get().setUserInfo(userInfoEntity);
            if (userInfoEntity != null) {
                CommonUtil.pictureBitmap = CommonUtil.getUserPic(MobileMainActivity.this, CommonUtil.userPictureMap, userInfoEntity.getHR_ID());
            }
            return null;
        }

        @Override
        protected void onPreExecute() {
//            scanProgressBar.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(Void result) {
            if (UserSingleton.get().getUserInfo() != null) {
                userNameTextView.setText(UserSingleton.get().getUserInfo().getBu_Name() + ":" + UserSingleton.get().getHRName());
                if (CommonUtil.pictureBitmap != null) {
                    avatarImageView.setImageBitmap(CommonUtil.pictureBitmap);
                }
                loadMobileFeatureMenuIfLoggedIn();
            } else {
                Toast.makeText(MobileMainActivity.this, "无法访问服务器，请检查网络连接是否正常", Toast.LENGTH_LONG).show();
            }
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

    }

    private class GetStockPermittedListAsyncTask extends AsyncTask<String, Void, List<StockPermittedBean>> {
        @Override
        protected List<StockPermittedBean> doInBackground(String... params) {
            String sql = "   Select FP.FA_ID, FP.HR_ID, HR.HR_Name ,HR.Leave As Leave,  FM_Scope.Scope_Name , " +
                    "  Case When FA_Scope_ID=1 Then '胜华波' When FA_Scope_ID=2 Then Company.Company_Chinese_Name When FA_Scope_ID=3 Then CC_Name When FA_Scope_ID=4 Then Bu_Name When FA_Scope_ID=5 Then FP.XIDName Else '未知错误' End As RangeName,  FP.Permit As Permit, FP.Enabled As StartUse  " +
                    "   From  FM_Permit As FP  Inner Join HR on FP.HR_ID=HR.HR_ID  " +
                    " Inner Join FM_Scope On FP.FA_Scope_ID = FM_Scope.FS_ID  Left Join Company On XID=Company.Company_ID  " +
                    " Left Join CC On XID = CC.CC_ID  Left Join Bu On XID=Bu.Bu_ID  Left Join FM_xScope On XScope_ID=FMx_ID  Where FP.Fun_ID=84";
//                    " Left Join CC On XID = CC.CC_ID  Left Join Bu On XID=Bu.Bu_ID  Left Join FM_xScope On XScope_ID=FMx_ID  Where FP.Fun_ID=84 and hr_name = '" + UserSingleton.get().getHRName() + "'";
            List<StockPermittedBean> permittedBeanList = WebServiceUtil.getStockInPermittedHRIDList(sql);
            return permittedBeanList;
        }

        @Override
        protected void onPostExecute(List<StockPermittedBean> beanList) {
            UserSingleton.get().setStockPermit(false);
            if (beanList != null) {
                for (StockPermittedBean bean : beanList) {
//                    if (bean != null && bean.getHR_ID() == UserSingleton.get().getHRID() && bean.getHR_Name().trim().equals(UserSingleton.get().getHRName().trim())) {
//                    解决马来一些人名如 ZWE Aung Aung HLaing无权限，原因是两个名字不完全一致的问题
                    if (bean != null && bean.getHR_ID() == UserSingleton.get().getHRID()) {
                        UserSingleton.get().setStockPermit(true);
                        break;
                    }
                }
            }
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

    }

    private class GetTestService2AsyncTask extends AsyncTask<String, Void, Void> {
        private WsResult wsResult;

        @Override
        protected Void doInBackground(String... params) {
            wsResult = WebServiceUtil.getAnotherTest("hello");
//            wsResult = WebServiceUtil.getTryLogin("杨梅", "881102");
            return null;
        }

        @Override
        protected void onPreExecute() {
//            scanProgressBar.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(Void result) {
            if (wsResult != null && wsResult.getResult()) {
                ToastUtil.showToastShort(wsResult.getErrorInfo());
            } else {
                ToastUtil.showToastShort("err ");
            }
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

    }


}
