package com.chinashb.www.mobileerp.warehouse;

import android.app.Dialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.AsyncTask;
import android.os.Bundle;
import android.support.v7.widget.LinearLayoutManager;
import android.support.v7.widget.RecyclerView;
import android.text.TextUtils;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.chinashb.www.mobileerp.BaseActivity;
import com.chinashb.www.mobileerp.MWBackUpListActivity;
import com.chinashb.www.mobileerp.R;
import com.chinashb.www.mobileerp.StockIssueBomContainsBackupListActivity;
import com.chinashb.www.mobileerp.adapter.IssueMoreItemAdapter;
import com.chinashb.www.mobileerp.basicobject.BoxItemEntity;
import com.chinashb.www.mobileerp.basicobject.IstPlaceEntity;
import com.chinashb.www.mobileerp.basicobject.MpiWcBean;
import com.chinashb.www.mobileerp.basicobject.PartsEntity;
import com.chinashb.www.mobileerp.basicobject.PlanInnerDetailEntity;
import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.commonactivity.CustomScannerActivity;
import com.chinashb.www.mobileerp.funs.CommonUtil;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.utils.AppUtil;
import com.chinashb.www.mobileerp.utils.IntentConstant;
import com.chinashb.www.mobileerp.utils.OnViewClickListener;
import com.chinashb.www.mobileerp.utils.TextWatcherImpl;
import com.chinashb.www.mobileerp.utils.ToastUtil;
import com.chinashb.www.mobileerp.utils.UnitFormatUtil;
import com.chinashb.www.mobileerp.widget.CommAlertDialog;
import com.chinashb.www.mobileerp.widget.OnDialogViewClickListener;
import com.chinashb.www.mobileerp.widget.TimePickerManager;
import com.chinashb.www.mobileerp.widget.TitleLayoutManagerView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

/**
 * 继续投料页面
 */

public class StockOutMoreActivity extends BaseActivity implements OnViewClickListener {

    private MpiWcBean mpiWcBean;
    private List<PlanInnerDetailEntity> planInnerDetailEntityList;
    private TextView txtMwTitleTextView;
    private Button addTrayButton;
    private Button selectDateButton;
    private Button btnScanWC;
    private Button btnWarehouseOut;
    private Button btnExecuteBackUp;
    private Button btnQueryBackUp;
    private Button btnQueryBomBackUp;
    private Button btnExtraBackup;
    private RecyclerView recyclerView;
    private IssueMoreItemAdapter issueMoreItemAdapter;
    private List<BoxItemEntity> boxItemEntityList;
    private ArrayList<String> scanCodeList = new ArrayList<>();
    private IstPlaceEntity thePlace;
    private String scanedString;
    private ProgressBar pbScan;
    private EditText inputEditText;
    private boolean isDirect;
    private TitleLayoutManagerView titleLayoutManagerView;
    private long currentItemId = 0;
    private TimePickerManager timePickerManager;
    private Date outDate;
    private boolean isBackUP;
    private boolean isProcessingScan;
    private boolean isExecutingOut;
    // 2026-10-29 john 最近已处理条码去重，防止输入框和摄像头回调先后触发同一提交
    private String lastProcessedBarcode;
    private long lastProcessedBarcodeTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stock_out_more_layout);

        recyclerView = (RecyclerView) findViewById(R.id.rv_issue_more);
        txtMwTitleTextView = (TextView) findViewById(R.id.tv_issue_more_mw_title);
        addTrayButton = (Button) findViewById(R.id.btn_issue_more_add);
        //btnScanWC = (Button) findViewById(R.id.btn_issue_more_wc);
        btnWarehouseOut = (Button) findViewById(R.id.btn_exe_warehouse_out);
        selectDateButton = findViewById(R.id.btn_issue_more_add_date);
        btnExecuteBackUp = findViewById(R.id.btn_exe_backup);
        btnQueryBackUp = findViewById(R.id.btn_query_backup);
        btnQueryBomBackUp = findViewById(R.id.btn_query_backup_bom);
        btnExtraBackup = findViewById(R.id.btn_issue_more_add_backup_extra);
        titleLayoutManagerView = findViewById(R.id.supply_product_put_titleLayout);

        pbScan = (ProgressBar) findViewById(R.id.pb_scan_progressbar);
        inputEditText = findViewById(R.id.stock_out_more_input_EditeText);

        boxItemEntityList = new ArrayList<>();

        if (savedInstanceState != null) {
            boxItemEntityList = (List<BoxItemEntity>) savedInstanceState.getSerializable("BoxItemList");
        }

        issueMoreItemAdapter = new IssueMoreItemAdapter(StockOutMoreActivity.this, boxItemEntityList);
        issueMoreItemAdapter.setCanEdit(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));//这里用线性显示 类似于listview
        recyclerView.setItemAnimator(null);
        recyclerView.setAdapter(issueMoreItemAdapter);

        Intent intent = getIntent();
        mpiWcBean = (MpiWcBean) intent.getSerializableExtra("mw");
        String title = intent.getStringExtra(IntentConstant.Intent_supplier_input_title);
        titleLayoutManagerView.setTitle(title);
        if (mpiWcBean != null) {
            mpiWcBean.setMwNameTextView(txtMwTitleTextView);
        }
        planInnerDetailEntityList = (List<PlanInnerDetailEntity>) intent.getSerializableExtra("IssuedItemList");
        isDirect = intent.getBooleanExtra(IntentConstant.Intent_continue_put_directly, false);
        isBackUP = intent.getBooleanExtra(IntentConstant.Intent_continue_put_from_backup,false);
        setHomeButton();

        if (isBackUP){
            btnExtraBackup.setVisibility(View.VISIBLE);
            btnWarehouseOut.setVisibility(View.GONE);
            selectDateButton.setVisibility(View.GONE);
        }else{
            btnExtraBackup.setVisibility(View.GONE);
            btnExecuteBackUp.setVisibility(View.GONE);
            btnQueryBackUp.setVisibility(View.GONE);
            btnQueryBomBackUp.setVisibility(View.GONE);
        }

        addTrayButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new IntentIntegrator(StockOutMoreActivity.this).setCaptureActivity(CustomScannerActivity.class).initiateScan();
            }
        });

        btnWarehouseOut.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                handleStockOut();
            }

        });

        selectDateButton.setOnClickListener(v -> {
            selectDate();
        });

        inputEditText.addTextChangedListener(new TextWatcherImpl() {
            @Override
                protected void onTextChangedSafe(CharSequence text) {
                //                if (text.toString().endsWith("\n")) {
                if (text.toString().length() > 0) {
//                    ToastUtil.showToastLong("扫描结果:" + text.toString());

//                    parseScanResult(text.toString());
                    AfterGetItemBarcode(text.toString());
                }
            }
        });

        selectDateButton.setText(UnitFormatUtil.formatTimeToDayChinese(System.currentTimeMillis()));

        btnExecuteBackUp.setOnClickListener(v -> {
            HandleWarehouseBackupAsyncTask task = new HandleWarehouseBackupAsyncTask() ;
            task.execute();
        });

        btnQueryBackUp.setOnClickListener(v -> {
//            GetMWBackUpDataAsyncTask task = new GetMWBackUpDataAsyncTask();
//            task.execute();
            Intent intent1 = new Intent(StockOutMoreActivity.this, MWBackUpListActivity.class);
            intent1.putExtra(IntentConstant.Intent_Extra_backup_mpiwc_id,mpiWcBean.getMPIWC_ID());
            intent1.putExtra("mw", mpiWcBean);
            startActivity(intent1);
        });

        btnQueryBomBackUp .setOnClickListener(v -> {
            Intent intent2 = new Intent(StockOutMoreActivity.this, StockIssueBomContainsBackupListActivity.class);
            intent2.putExtra(IntentConstant.Intent_Extra_backup_mpiwc_id_for_check_list,mpiWcBean.getMPIWC_ID());
            startActivity(intent2);

        });

        btnExtraBackup.setOnClickListener(v -> {
            Intent intent3 = new Intent(StockOutMoreActivity.this, StockOutMoreExtraActivity.class);
            intent3.putExtra(IntentConstant.Intent_continue_put_extra_from_backup, isBackUP);
            // codex by john 2026-08-28 22:45 - 额外领料备料需要把工单计划 mw 一起传过去，供页面显示标题和后续提交
            intent3.putExtra("mw", mpiWcBean);
            startActivity(intent3);
        });

    }

    private void selectDate() {
        showTimePickerDialog(TimePickerManager.PICK_TYPE_OUT_DATE);
    }

    private void showTimePickerDialog(String pickType) {
        if (timePickerManager == null) {
            timePickerManager = new TimePickerManager(StockOutMoreActivity.this);
            //john 2022-02-28
            Calendar todayDate = Calendar.getInstance();
//            calendar.get(Calendar.DATE) == calendar
//                    .getActualMaximum(Calendar.DAY_OF_MONTH)
            if (todayDate.get(Calendar .DATE) == todayDate.getActualMaximum(Calendar.DAY_OF_MONTH)){
                Calendar endDate = Calendar.getInstance();
                endDate.add(Calendar .DAY_OF_YEAR ,1);
                timePickerManager.setDateRange(todayDate,endDate);
            }


        }
        if (pickType == TimePickerManager.PICK_TYPE_ARRIVE_DATE || pickType == TimePickerManager.PICK_TYPE_OUT_DATE) {
            timePickerManager.setShowType(TimePickerManager.PICK_TYPE_YEAR, 3);
        } else {
            timePickerManager.setShowType(TimePickerManager.PICK_TYPE_YEAR, 5);
        }
        timePickerManager
                .setOnViewClickListener(StockOutMoreActivity.this)
                .showDialog(pickType);
        AppUtil.forceHideInputMethod(StockOutMoreActivity.this);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);

        outState.putSerializable("BoxItemList", (Serializable) boxItemEntityList);

    }

    private void handleStockOut() {
        if (isExecutingOut) {
            return;
        }
        if (boxItemEntityList.size() > 0) {
            if (UserSingleton.get().getHRID() > 0 && !TextUtils.isEmpty(UserSingleton.get().getHRName())){

                AsyncExeWarehouseOut task = new AsyncExeWarehouseOut();
                task.execute();
            }else{
                CommAlertDialog.DialogBuilder builder = new CommAlertDialog.DialogBuilder(StockOutMoreActivity.this)
                        .setTitle("").setMessage("您当前程序账号有误，需重新登录！")
                        .setLeftText("确定");


                builder.setOnViewClickListener(new OnDialogViewClickListener() {
                    @Override
                    public void onViewClick(Dialog dialog, View v, int tag) {
                        switch (tag) {
                            case CommAlertDialog.TAG_CLICK_LEFT:
                                CommonUtil.doLogout(StockOutMoreActivity.this);
                                dialog.dismiss();
                                break;
                        }
                    }
                });
                builder.create().show();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                this.finish(); // back button
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    protected void setHomeButton() {
        android.support.v7.app.ActionBar actionBar = getSupportActionBar();
        if (actionBar != null) {
            actionBar.setHomeButtonEnabled(true);
            actionBar.setDisplayHomeAsUpEnabled(true);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        if (result != null) {
            if (result.getContents() == null) {
                //new IntentIntegrator(StockOutMoreActivity.this).initiateScan();
            } else {
                String contents = result.getContents();
//                Toast.makeText(this, "Scanned: " + contents, Toast.LENGTH_LONG).show();
                AfterGetItemBarcode(contents);

            }
        } else {
            // This is important, otherwise the result will not be passed to the fragment
            super.onActivityResult(requestCode, resultCode, data);
        }
    }

    @Override
    protected void onResume() {
        //设置为横屏幕
        if (getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }

        super.onResume();
    }

    private void refreshIssueMoreList() {
        if (recyclerView == null || issueMoreItemAdapter == null) {
            return;
        }
        recyclerView.post(new Runnable() {
            @Override
            public void run() {
                if (isFinishing()) {
                    return;
                }
                issueMoreItemAdapter.notifyDataSetChanged();
            }
        });
    }

    void AfterGetItemBarcode(String content) {
        if (isProcessingScan) {
            return;
        }
        long now = System.currentTimeMillis();
        if (!TextUtils.isEmpty(content) && content.equals(lastProcessedBarcode)
                && now - lastProcessedBarcodeTime < 1500L) {
            return;
        }
        System.out.println("========================扫描结果:" + content);
        //简单分析判别错误条码
        if (content.contains("/")) {
            String[] qrContent;
            qrContent = content.split("/");
            if (qrContent.length >= 2) {
                String qrTitle = qrContent[0];
                if (!qrTitle.equals("")) {
                    if (qrTitle.equals("VE") || qrTitle.equals("VF") || qrTitle.equals("VG") || qrTitle.equals("V9") || qrTitle.equals("VA") || qrTitle.equals("VB") || qrTitle.equals("VC")) {
                        //物品条码
                        lastProcessedBarcode = content;
                        lastProcessedBarcodeTime = System.currentTimeMillis();
                        inputEditText.setText("");
                        PlanDateReminderHelper.confirmIfNeeded(
                                StockOutMoreActivity.this,
                                mpiWcBean,
                                () -> {
                                    scanedString = content;
                                    isProcessingScan = true;
                                    new GetIssueMoreBoxAsyncTask().execute();
                                },
                                () -> inputEditText.setText(""));
                    }
                }
            }
        }
    }

    @Override
    public <T> void onClickAction(View v, String tag, T date) {
        if (tag.equals(TimePickerManager.PICK_TYPE_OUT_DATE)) {
            selectDateButton.setText(UnitFormatUtil.sdf_YMD_Chinese.format(date));
            outDate = (Date) date;
        }
    }

    private class GetIssueMoreBoxAsyncTask extends AsyncTask<String, Void, Void> {
        BoxItemEntity boxItemEntity;
        boolean scanNormal = true;
        boolean shouldTrackScanCode;

        @Override
        protected Void doInBackground(String... params) {
            // codex by john 2026-09-16 11:12 - 扫码解析加 try-catch 兜底，避免后端字段异常导致闪退
            try {
                Long MW_ID = mpiWcBean.getMPIWC_ID();
                BoxItemEntity boxItemEntity = WebServiceUtil.op_Check_Commit_MW_Issue_Item_Barcode(MW_ID, scanedString);
                this.boxItemEntity = boxItemEntity;
                if (boxItemEntity.getResult()) {
                    if (!isBoxExist(boxItemEntity)) {
                        boxItemEntity.setSelect(true);
                        setNeedQty(boxItemEntity);

                        currentItemId = boxItemEntity.getItem_ID();
                        if (boxItemEntity.getQty() < 0){
                            scanNormal = false;

                        }
                        shouldTrackScanCode = true;
                    } else {
                        boxItemEntity.setResult(false);
                        boxItemEntity.setErrorInfo("该包装已经在列表中");
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
                BoxItemEntity failed = new BoxItemEntity();
                failed.setResult(false);
                failed.setErrorInfo("扫码解析失败：" + e.getMessage());
                this.boxItemEntity = failed;
            }
            return null;
        }

        private boolean isBoxExist(BoxItemEntity boxItemEntity) {
            if (boxItemEntityList != null) {
                for (int i = 0; i < boxItemEntityList.size(); i++) {
                    if (boxItemEntity.getSMT_ID() > 0) {
                        return boxItemEntityList.get(i).getSMT_ID() == boxItemEntity.getSMT_ID();
                    }
                    if (boxItemEntity.getSMM_ID() > 0) {
                        return boxItemEntityList.get(i).getSMM_ID() == boxItemEntity.getSMM_ID();
                    }
                    if (boxItemEntity.getSMLI_ID() > 0) {
                        return boxItemEntityList.get(i).getSMLI_ID() == boxItemEntity.getSMLI_ID();
                    }

                }
            }
            return false;
        }

        //获取还需求数
        protected void setNeedQty(BoxItemEntity box_item) {
            if (box_item != null && planInnerDetailEntityList != null) {
                for (int i = 0; i < planInnerDetailEntityList.size(); i++) {
                    PlanInnerDetailEntity issued_item = planInnerDetailEntityList.get(i);
                    if (issued_item.getItem_ID() == box_item.getItem_ID()) {
                        box_item.setNeedMoreQty(issued_item.getMoreQty());
                    }
                }
            }
        }

        @Override
        protected void onPostExecute(Void result) {
            if (scanNormal){
                if (boxItemEntity != null) {
                    if (!boxItemEntity.getResult()) {
                        CommonUtil.ShowToast(StockOutMoreActivity.this, boxItemEntity.getErrorInfo(), R.mipmap.warning, Toast.LENGTH_LONG);
                    } else if (shouldTrackScanCode) {
                        boxItemEntityList.add(boxItemEntity);
                        scanCodeList.add(scanedString);
                    }
                }
                refreshIssueMoreList();
                pbScan.setVisibility(View.INVISIBLE);
                if (isDirect) {
                    handleStockOut();
                }

            }else{
                ToastUtil.showToastLong("数量为负数，物料码有误，请重新扫描！");
            }
            inputEditText.setText("");
            inputEditText.setHint("请继续扫描");
            isProcessingScan = false;
        }

        @Override
        protected void onPreExecute() {
            pbScan.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

    }

    private class AsyncExeWarehouseOut extends AsyncTask<String, Void, Void> {
        WsResult ws_result;
        private final List<BoxItemEntity> successList = new ArrayList<>();

        protected void updateNeedQty(BoxItemEntity boxItemEntity) {
            if (boxItemEntity != null && planInnerDetailEntityList != null) {
                for (int i = 0; i < planInnerDetailEntityList.size(); i++) {
                    PlanInnerDetailEntity issued_item = planInnerDetailEntityList.get(i);
                    if (issued_item.getItem_ID() == boxItemEntity.getItem_ID()) {
                        float oldmoreqty = issued_item.getMoreQty();
                        float newmoreqty = oldmoreqty - boxItemEntity.getQty();
                        issued_item.setMoreQty(newmoreqty);

                    }
                }
            }
        }

        @Override
        protected Void doInBackground(String... params) {

            List<BoxItemEntity> selectedList = new ArrayList<>(boxItemEntityList);
            int count = 0;
            int size = selectedList.size();
            while (count < size) {
                BoxItemEntity bi = selectedList.get(count);
                if (outDate == null){
                    outDate = new Date() ;
                }
//                ws_result = WebServiceUtil.op_Commit_MW_Issue_Item(mpiWcBean.getMPIWC_ID(), bi,outDate,scanCodeList.size() == size ? scanCodeList.get(0) :"");
                //// TODO: 6/22/26
                ws_result = WebServiceUtil.op_Commit_MW_Issue_Item(mpiWcBean.getMPIWC_ID(), bi,outDate,scanCodeList.size() == size ? scanCodeList.get(count) :"");
                if (ws_result.getResult() ) {
                    successList.add(bi);
                } else {
                    //遇到错误，停止
                    return null;
                }
                count++;
            }

            return null;
        }


        @Override
        protected void onPostExecute(Void result) {

            if (!successList.isEmpty()) {
                for (int i = 0; i < successList.size(); i++) {
                    BoxItemEntity boxItemEntity = successList.get(i);
                    boxItemEntityList.remove(boxItemEntity);
                    updateNeedQty(boxItemEntity);
                }
            }
            refreshIssueMoreList();
            scanCodeList.clear();
            pbScan.setVisibility(View.INVISIBLE);
            isExecutingOut = false;

            if (ws_result != null) {
                if (!ws_result.getResult() ) {
//                    CommonUtil.ShowToast(StockOutMoreActivity.this, ws_result.getErrorInfo(), R.mipmap.warning, Toast.LENGTH_LONG);
                    //// TODO: 12/27/24 john 通通改为把错误提示显示出来
//                    ToastUtil.showToastShort(ws_result.getErrorInfo());
                    ToastUtil.showWrongToastShort(ws_result.getErrorInfo());
                } else {
//                    CommonUtil.ShowToast(StockOutMoreActivity.this, "成功出库", R.mipmap.smiley, Toast.LENGTH_SHORT);
                    ItemInvQueryAsyncTask task = new ItemInvQueryAsyncTask();
                    task.execute(currentItemId + "");




                }
            }
        }

        @Override
        protected void onPreExecute() {
            pbScan.setVisibility(View.VISIBLE);
            isExecutingOut = true;
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

    }

    private class HandleWarehouseBackupAsyncTask extends AsyncTask<String, Void, Void> {
        WsResult ws_result;
        private final List<BoxItemEntity> successList = new ArrayList<>();

        protected void updateNeedQty(BoxItemEntity boxItemEntity) {
            if (boxItemEntity != null && planInnerDetailEntityList != null) {
                for (int i = 0; i < planInnerDetailEntityList.size(); i++) {
                    PlanInnerDetailEntity issued_item = planInnerDetailEntityList.get(i);
                    if (issued_item.getItem_ID() == boxItemEntity.getItem_ID()) {
                        float oldmoreqty = issued_item.getMoreQty();
                        float newmoreqty = oldmoreqty - boxItemEntity.getQty();
                        issued_item.setMoreQty(newmoreqty);

                    }
                }
            }
        }

        @Override
        protected Void doInBackground(String... params) {

            List<BoxItemEntity> selectedList = new ArrayList<>(boxItemEntityList);
            int count = 0;
            int size = selectedList.size();
            while (count < size) {
                BoxItemEntity bi = selectedList.get(count);
                if (outDate == null){
                    outDate = new Date() ;
                }
//                ws_result = WebServiceUtil.op_Commit_MW_Issue_Item(mpiWcBean.getMPIWC_ID(), bi,outDate,scanCodeList.size() == size ? scanCodeList.get(0) :"");
//                ws_result = WebServiceUtil.op_Commit_MW_Issue_Item_To_Backup(mpiWcBean.getMPIWC_ID(), bi,outDate,scanCodeList.size() == size ? scanCodeList.get(0) :"");
                //// TODO: 6/22/26 这里修改，为解决有时小标签 ，smli_id，传值正确，但scancode还是传上一个的问题
                ws_result = WebServiceUtil.op_Commit_MW_Issue_Item_To_Backup(mpiWcBean.getMPIWC_ID(), bi,outDate,scanCodeList.size() == size ? scanCodeList.get(count) :"");
                if (ws_result.getResult() ) {
                    successList.add(bi);
                } else {
                    //遇到错误，停止
                    return null;
                }

                count++;
            }

            return null;
        }


        @Override
        protected void onPostExecute(Void result) {

            if (!successList.isEmpty()) {
                for (int i = 0; i < successList.size(); i++) {
                    BoxItemEntity boxItemEntity = successList.get(i);
                    boxItemEntityList.remove(boxItemEntity);
                    updateNeedQty(boxItemEntity);
                }
            }
            refreshIssueMoreList();
            scanCodeList.clear();
            pbScan.setVisibility(View.INVISIBLE);

            if (ws_result != null) {
                if (!ws_result.getResult() ) {
//                    CommonUtil.ShowToast(StockOutMoreActivity.this, ws_result.getErrorInfo(), R.mipmap.warning, Toast.LENGTH_LONG);
                    //// TODO: 12/27/24 john 通通改为把错误提示显示出来
                    ToastUtil.showToastShort(ws_result.getErrorInfo());
                } else {
//                    CommonUtil.ShowToast(StockOutMoreActivity.this, "成功出库", R.mipmap.smiley, Toast.LENGTH_SHORT);
//                    ItemInvQueryAsyncTask task = new ItemInvQueryAsyncTask();
//                    task.execute(currentItemId + "");

//                    投料备料的不需要再报库存，以及提示出库成功
                    ToastUtil.showToastShort("备料成功");



                }
            }
        }

        @Override
        protected void onPreExecute() {
            pbScan.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

    }


private List<PartsEntity> partsEntityList;
    private class ItemInvQueryAsyncTask extends AsyncTask<String, Void, Void> {
        //ArrayList<PartsEntity> us = new ArrayList<PartsEntity>();
        @Override
        protected Void doInBackground(String... params) {
//            String keyWord = filterEditText.getText().toString();
            if (params != null && params.length > 0){
                String itemId = params[0];
                String js = WebServiceUtil.getQueryInv(UserSingleton.get().getUserInfo().getBu_ID(), 1, itemId, 1, 20);
                Gson gson = new Gson();
                partsEntityList = gson.fromJson(js, new TypeToken<List<PartsEntity>>() {
                }.getType());
            }
            return null;
        }

        @Override
        protected void onPostExecute(Void result) {
            //tv.setText(fahren + "∞ F");b
            if (partsEntityList == null || partsEntityList.size() == 0) {
//                dataLayout.setVisibility(View.GONE);
                ToastUtil.showToastShort("未找到当前物料的库存!");
            }else{
                double totalInv = 0;
               for (PartsEntity entity : partsEntityList){
                   totalInv += entity.getInv();
               }
                CommAlertDialog.DialogBuilder builder = new CommAlertDialog.DialogBuilder(StockOutMoreActivity.this)
                        .setTitle("提示").setMessage(String.format("出库成功，该物料当前库存为%s！",totalInv + ""))
                        .setLeftText("确定");


                builder.setOnViewClickListener(new OnDialogViewClickListener() {
                    @Override
                    public void onViewClick(Dialog dialog, View v, int tag) {
                        switch (tag) {
                            case CommAlertDialog.TAG_CLICK_LEFT:
                                currentItemId = 0;
                                dialog.dismiss();
                                break;
                        }
                    }
                });
                builder.create().show();
            }

            //pbScan.setVisibility(View.INVISIBLE);
        }

        @Override
        protected void onPreExecute() {
            //pbScan.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

    }

}
