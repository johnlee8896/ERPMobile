package com.chinashb.www.mobileerp.commonactivity;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.chinashb.www.mobileerp.BaseActivity;
import com.chinashb.www.mobileerp.MobileMainActivity;
import com.chinashb.www.mobileerp.OnQRScanListenerImpl;
import com.chinashb.www.mobileerp.QRCodeScanActivity;
import com.chinashb.www.mobileerp.R;
import com.chinashb.www.mobileerp.basicobject.UserInfoEntity;
import com.chinashb.www.mobileerp.basicobject.WsResult;
import com.chinashb.www.mobileerp.bean.entity.MESInnerDataEntity;
import com.chinashb.www.mobileerp.funs.CommonUtil;
import com.chinashb.www.mobileerp.funs.WebServiceUtil;
import com.chinashb.www.mobileerp.singleton.SPSingleton;
import com.chinashb.www.mobileerp.singleton.UserSingleton;
import com.chinashb.www.mobileerp.upgrade.APPUpgradeManager;
import com.chinashb.www.mobileerp.upgrade.AppUpgradeCheckManager;
import com.chinashb.www.mobileerp.utils.FileUtil;
import com.chinashb.www.mobileerp.utils.IntentConstant;
import com.chinashb.www.mobileerp.utils.SPDefine;
import com.chinashb.www.mobileerp.utils.StringConstantUtil;
import com.chinashb.www.mobileerp.utils.TextWatcherImpl;
import com.chinashb.www.mobileerp.utils.ToastUtil;
import com.chinashb.www.mobileerp.widget.CommProgressDialog;
import com.google.zxing.integration.android.IntentIntegrator;
import com.google.zxing.integration.android.IntentResult;
import com.umeng.analytics.MobclickAgent;

public class LoginActivity extends BaseActivity {

    public static final Class<MESInnerDataEntity> CLASS_OF_T = MESInnerDataEntity.class;
    private EditText nameEditText;
    private EditText passwordEditText;
    private Button loginButton;
    private Button testLoginButton;
    private Button scanHRButton;
//    private ProgressBar progressBar;


    private RadioGroup netRadioGroup;
    private RadioButton intranetRadioButton;
    private RadioButton internetRadioButton;
    private String[] testNameList;
    private Handler handler = new Handler() {
        @Override
        public void handleMessage(Message msg) {
            super.handleMessage(msg);
            ToastUtil.showToastShort(msg.getData().getString("message"));
        }
    };

//    @Override
//    protected void attachBaseContext(Context base) {
//        String langCode = LanguageHelper.getFinalLanguageCode(base); // 可能是系统语言 or 用户选择
//        super.attachBaseContext(LanguageHelper.setLocale(base, langCode));
//    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_layout);

        nameEditText = (EditText) findViewById(R.id.et_login_name);
        passwordEditText = (EditText) findViewById(R.id.et_login_password);
        loginButton = (Button) findViewById(R.id.name_sign_in_button);
        testLoginButton = (Button) findViewById(R.id.name_sign_in_test_button);
        scanHRButton = (Button) findViewById(R.id.main_scan_hr_card_button);

        netRadioGroup = (RadioGroup) findViewById(R.id.rg_net_link);
        intranetRadioButton = (RadioButton) findViewById(R.id.main_intranet_radioButton);
        internetRadioButton = (RadioButton) findViewById(R.id.main_internet_radioButton);

        CommonUtil.initNetWorkLink(this);
        if (WebServiceUtil.Current_Net_Link.equals("Internet")) {
            internetRadioButton.setChecked(true);
        }


        testNameList = getResources().getStringArray(R.array.test_name_array);

//        progressBar = (ProgressBar) findViewById(R.id.login_progress);
        //最新版本检测
        checkErpVersionOk();
        CommonUtil.initNetWorkLink(this);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                checkNamePwd();
//                if (!UserSingleton.get().isTestEnvironment()) {
//                    checkNamePwd();
//                }
//                new Thread() {
//                    @Override
//                    public void run() {
//                        super.run();
//                        WsResult result = MESWebServiceUtil.GetSaveFinishedProductCodeDataByMes("XH1910130001");
////                        ToastUtil.showToastShort(result.getErrorInfo());
//                        Bundle bundle = new Bundle();
//                        bundle.putString("message",result.getErrorInfo());
//                        Message message = new Message();
//                        message.setData(bundle);
//                        handler.sendMessageAtTime(message,0);
//                    }
//                }.start();

            }
        });

        testLoginButton.setOnClickListener(v -> {
            UserSingleton.get().setTestEnvironment(true);
            testCheckNamePwd();
        });

        nameEditText.addTextChangedListener(new TextWatcherImpl() {
            @Override
protected void onTextChangedSafe(CharSequence text) {
                                for (String name : testNameList) {
                    if (name.equals(text.toString())) {
                        testLoginButton.setVisibility(View.VISIBLE);
//                        UserSingleton.get().setTestEnvironment(true);
                        break;
                    } else {
                        testLoginButton.setVisibility(View.GONE);
//                        UserSingleton.get().setTestEnvironment(false);
                    }

                }

            }
        });


        netRadioGroup.setOnCheckedChangeListener(new NetOnCheckedChangeListener());

        scanHRButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                if (versionOk) {
//                    startScanHR();
//                } else {
//                    if (!isNetReady) {
//                        CommonUtil.ShowToast(LoginActivity.this, "无法连接服务器", R.mipmap.warning, Toast.LENGTH_SHORT);
//                    } else {
//                        CommonUtil.ShowToast(LoginActivity.this, "请升级App", R.mipmap.warning, Toast.LENGTH_SHORT);
//                    }
//
//                }


                // Codex by - John - 2026-12-15 16:43 +08:00 - 升级检查失败不等于不能扫码登录，仍由原业务接口验证。
                startScanHR();


//                ToastUtil.showToastLong(" " + GetApkInfo(LoginActivity.this,"http://www.chinashb.com/Download/ShbERP.apk"));
//                new Thread(){
//                    @Override public void run() {
//                        super.run();
//                        String versionCode = WebServiceUtil.getVersionCode();
////                        String versionCode = WebServiceUtil.getMobileVersion();
//                        System.out.println("versionCoce = " + versionCode);
//                    }
//                }.start();
            }
        });

        initView();

    }

    @Override
    protected void onResume() {
        //设置为竖屏幕
        if (getRequestedOrientation() != ActivityInfo.SCREEN_ORIENTATION_PORTRAIT) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
        }
        super.onResume();
    }

    //    测试环境登录
    private void testCheckNamePwd() {
        String userName = nameEditText.getText().toString();
        String password = passwordEditText.getText().toString();
        if (userName.isEmpty() || password.isEmpty()) {
            ToastUtil.showToastLong("请输入名字/密码");
        } else if (password.length() < 8) {
            ToastUtil.showToastLong("您的密码不符合至少8位长度的要求，请重置后再试");
        } else {
//            String Name = nameEditText.getText().toString();
//            String password = passwordEditText.getText().toString();
            CheckNameAndPasswordAsyncTask task = new CheckNameAndPasswordAsyncTask();
            task.execute(nameEditText.getText().toString(), passwordEditText.getText().toString());
        }
    }

//    private int GetApkInfo(Context context, String apkPath) {
//        PackageManager pm = context.getPackageManager();
//        PackageInfo info = pm.getPackageArchiveInfo(apkPath, PackageManager.GET_ACTIVITIES);
//        pm.getPackageInfo()
//        if (info != null) {
//            ApplicationInfo appInfo = info.applicationInfo;
//            String packageName = appInfo.packageName;  //得到安装包名称
//            String version = info.versionName;//获取安装包的版本号
//            return info.versionCode;
//        }
//        return -1;
//    }

    private int getVersionCode(Context context) {
        try {
            PackageManager packageManager = context.getPackageManager();
            PackageInfo packageInfo = packageManager.getPackageInfo(
                    context.getPackageName(), 0);
            return packageInfo.versionCode;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return 0;
    }


    private void initView() {
        String userName = SPSingleton.get().getString(SPDefine.SP_login_user_name);
        if (!TextUtils.isEmpty(userName)) {
            nameEditText.setText(userName);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        IntentResult result = IntentIntegrator.parseActivityResult(requestCode, resultCode, data);
        Toast.makeText(this, " scanned: " + result.getContents(), Toast.LENGTH_LONG).show();
//        String[] qrContent;
//        UserInfoEntity userInfo = new UserInfoEntity();
//        if (result.getContents().contains("/")) {
//            qrContent = result.getContents().split("/");
//            if (qrContent.length >= 4) {
//                userInfo.setHR_ID(Integer.parseInt(qrContent[2]));
//                userInfo.setHrNum(qrContent[4]);
//
//                GetHrNameAsyncTask task = new GetHrNameAsyncTask();
//                task.execute();
//
////                SPSingleton.get().putString(SPDefine.SP_login_user_name, nameEditText.getText().toString());
//                Intent intent = new Intent(LoginActivity.this, MobileMainActivity.class);
//                intent.putExtra(IntentConstant.Intent_Extra_hr_id, Integer.parseInt(qrContent[2]));
//                startActivity(intent);
//                finish();
//            }
//
//        }
    }

    private void startScanHR() {

//        IntentIntegrator scan = new IntentIntegrator(LoginActivity.this);
//        //scan.setOrientationLocked(false);
//        scan.setBeepEnabled(true);
//        scan.setCaptureActivity(CustomScannerActivity.class);
//
//        scan.setPrompt("扫描员工二维码");
//        startActivityForResult(scan.createScanIntent(), 0x0000c0de);
//
//        //new IntentIntegrator( MobileMainActivity.this).initiateScan();

        QRCodeScanActivity.startQRCodeScanner(this, new OnQRScanListenerImpl() {
            @Override
            public void onScanQRCodeSuccess(String result) {
//                if (result.startsWith("http")) {
////                    WebViewActivity.gotoWebViewActivity(LoginActivity.this, result);
//                } else {
//                    CommAlertDialog.with(LoginActivity.this).setTitle("扫描结果展示")
//                            .setMessage(result)
//                            .setMiddleText("确定")
//                            .setCancelAble(false).setTouchOutsideCancel(false)
//                            .setClickButtonDismiss(true)
//                            .create().show();

                String[] qrContent;
                UserInfoEntity userInfo = new UserInfoEntity();
                if (result.contains("/")) {
                    qrContent = result.split("/");
                    if (qrContent.length >= 4) {
                        userInfo.setHR_ID(Integer.parseInt(qrContent[2]));
                        userInfo.setHrNum(qrContent[4]);
                        UserSingleton.get().setHRNO(userInfo.getHrNum());
                        GetHrNameAsyncTask task = new GetHrNameAsyncTask();
                        task.execute(qrContent[2]);
//                SPSingleton.get().putString(SPDefine.SP_login_user_name, nameEditText.getText().toString());
//                            Intent intent = new Intent(LoginActivity.this, MobileMainActivity.class);
//                            intent.putExtra(IntentConstant.Intent_Extra_hr_id, Integer.parseInt(qrContent[2]));
//                            startActivity(intent);
//                            finish();
                    }

                }
            }
//            }
        });
    }

    //http://www.chinashb.com/Download/ShbERP.apk
    private void checkErpVersionOk() {
        AppUpgradeCheckManager.get().forceCheck(this, null);
    }

//    protected void debugLogin() {
//
//        if (BuildConfig.DEBUG) {
//            userInfo = new UserInfoEntity();
//            userInfo.setHR_ID(249);
//            userInfo.setBu_ID(1);
//            userInfo.setBu_Name("座椅电机");
//            userInfo.setCompany_ID(1);
//            userInfo.setCompany_Name("上海胜华波汽车电器有限公司");
//
//            MobileMainActivity.AsyncGetHrName task = new MobileMainActivity.AsyncGetHrName();
//            task.execute();
//        }
//    }


    protected void checkNamePwd() {
        String userName = nameEditText.getText().toString();
        String password = passwordEditText.getText().toString();
        if (userName.isEmpty() || password.isEmpty()) {
            ToastUtil.showToastLong(R.string.input_name_password);
        } else if (password.length() < 8) {
            ToastUtil.showToastLong(R.string.password_not_long_enough);
        } else {
//            String Name = nameEditText.getText().toString();
//            String password = passwordEditText.getText().toString();
            CheckNameAndPasswordAsyncTask task = new CheckNameAndPasswordAsyncTask();
            task.execute(nameEditText.getText().toString(), passwordEditText.getText().toString());
        }
    }

    private void swtichService() {
//        WebServiceUtil.serverPort = 8189;
        nameEditText.setText("");
        passwordEditText.setText("");
//        ToastUtil.showToastShort("请重新登录");
        nameEditText.setHint(R.string.login_again);
//        UserSingleton.get().setServerPort(8189);
//        UserSingleton.get().setServerBack(true);
        //对于static变量，如果仅是上面的，则不行
//        CommonUtil.doLogout(LoginActivity.this);
    }

    private class NetOnCheckedChangeListener implements RadioGroup.OnCheckedChangeListener {
        @Override
        public void onCheckedChanged(RadioGroup group, int checkedID) {
            if (intranetRadioButton.getId() == checkedID) {
                UserSingleton.get().setCurrentInnerNetLink(true);
                WebServiceUtil.set_net_link_to_intranet();
            }
            if (internetRadioButton.getId() == checkedID) {
                UserSingleton.get().setCurrentInnerNetLink(false);
                WebServiceUtil.set_net_link_to_internet();
            }
        }

    }

    private class CheckNameAndPasswordAsyncTask extends AsyncTask<String, Void, Void> {
        private WsResult wsResult = null;
        private String hangzhouToken;
        private String financeLoginName;
        private String financeLoginPassword;
        private String hangzhouError;
        private CommProgressDialog progressDialog;

        @Override
        protected Void doInBackground(String... params) {
//            String Name = nameEditText.getText().toString();
//            String password = passwordEditText.getText().toString();
            if (params != null && params.length > 1) {
                String userName = params[0];
                String password = params[1];
//                wsResult = WebServiceUtil.getTryLogin(userName, password);
//                if (UserSingleton.get().isTestEnvironment()) {
//                    wsResult = WebServiceUtil.getTryLogin_Test(userName, password);
//                } else {
//                    wsResult = WebServiceUtil.getTryLogin(userName, password);
//                }
                wsResult = WebServiceUtil.getTryLogin(userName, password);
                if (wsResult != null && wsResult.getResult()) {
                    // 只从本次成功的主登录交接；不将密码存到单例、Intent或本地。
                    financeLoginName = userName;
                    financeLoginPassword = password;
                    // 只在普通主登录成功后交接，密码不存入全局、界面参数或本地。
                    WsResult session = WebServiceUtil.openHangzhouStocktakeSession(userName, password);
                    if (session.getResult() && wsResult.getID().equals(session.getID())) {
                        try {
                            hangzhouToken = new org.json.JSONObject(session.getInfo()).getString("SessionToken");
                        } catch (org.json.JSONException e) {
                            hangzhouError = "杭州盘点登录回执不完整";
                        }
                    } else {
                        hangzhouError = session.getResult() ? "杭州盘点与本次登录的人员不一致" : session.getErrorInfo();
                    }
                }
                return null;
            }
            return null;
        }

        @Override
        protected void onPreExecute() {
            UserSingleton.get().setHangzhouStocktakeSession(null, null);
            UserSingleton.get().clearFinanceStocktakeLogin();
            UserSingleton.get().clearAndroidEntryContext();
//            progressBar.setVisibility(View.VISIBLE);
            progressDialog = new CommProgressDialog.Builder(LoginActivity.this)
                    .setTitle(getString(R.string.logining)).create();
            progressDialog.show();
        }

        @Override
        protected void onPostExecute(Void result) {
            if (this.wsResult != null && this.wsResult.getResult()) {
//                UserInfoEntity.ID = this.wsResult.getID().intValue();

//                Intent resultIntent = new Intent();
//                setResult(1, resultIntent);
//                finish();

//                try {
//                    EncryptDecryptUtil.encode("89123456");
//                } catch (Exception e) {
//                    e.printStackTrace();
//                }
                UserSingleton.get().setHRID(wsResult.getID().intValue());
                applyAndroidEntryContext(wsResult);
                UserSingleton.get().setHangzhouStocktakeSession(hangzhouToken, hangzhouError);
                if (financeLoginPassword != null) {
                    int financeHrId = wsResult.getID().intValue();
                    int generation = UserSingleton.get().beginFinanceStocktakeLogin();
                    new FinanceLoginHandoff(getApplicationContext(), financeHrId, generation)
                            .executeOnExecutor(AsyncTask.THREAD_POOL_EXECUTOR, financeLoginName, financeLoginPassword);
                    financeLoginName = null;
                    financeLoginPassword = null;
                }
                UserSingleton.get().setHRName(nameEditText.getText().toString());
                if (!TextUtils.isEmpty(wsResult.getHR_NO())) {
                    UserSingleton.get().setHRNO(wsResult.getHR_NO());
                }
                if (!TextUtils.isEmpty(wsResult.getHR_IDCardNO())) {
                    UserSingleton.get().setHR_IDCardNO(wsResult.getHR_IDCardNO());
                }
                SPSingleton.get().putString(SPDefine.SP_login_user_name, nameEditText.getText().toString());

                MobclickAgent.onEvent(LoginActivity.this, StringConstantUtil.Umeng_event_login);

                Intent intent = new Intent(LoginActivity.this, MobileMainActivity.class);
                intent.putExtra(IntentConstant.Intent_Extra_from_name_pwd, true);
                intent.putExtra(IntentConstant.Intent_Extra_hr_id, wsResult.getID().intValue());
                startActivity(intent);
                finish();
            } else {
                ToastUtil.showToastLong(wsResult == null ? "登录服务未返回结果" : wsResult.getErrorInfo());
                //2021-09-26 因为最近频繁的手机登录异常问题，报“未将对象实例等”，原因servicecontract问题，故切换环境
                //2024-01-04 john 这个备用的去掉
//                if (wsResult != null && wsResult.getErrorInfo() != null && wsResult.getErrorInfo().contains("对象引用")) {
//                    swtichService();
//                }
                UserSingleton.get().setTestEnvironment(false);
            }
//            progressBar.setVisibility(View.INVISIBLE);
            progressDialog.dismiss();
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

    }

    private void applyAndroidEntryContext(WsResult login) {
        String info = login.getInfo();
        if (info == null || info.isEmpty()) {
            return; // The old login endpoint has no entry context.
        }
        try {
            org.json.JSONObject context = new org.json.JSONObject(info);
            if (!"AndroidEntryContextV1".equals(context.optString("Kind"))
                    || context.optLong("HR_ID") != login.getID().longValue()) {
                throw new org.json.JSONException("Unexpected entry context");
            }
            org.json.JSONArray scopes = context.getJSONArray("Scopes");
            java.util.ArrayList<com.chinashb.www.mobileerp.bean.BUItemBean> entries = new java.util.ArrayList<>();
            com.google.gson.Gson gson = new com.google.gson.Gson();
            for (int i = 0; i < scopes.length(); i++) {
                entries.add(gson.fromJson(scopes.getJSONObject(i).toString(), com.chinashb.www.mobileerp.bean.BUItemBean.class));
            }
            UserSingleton.get().setAndroidEntryContext(entries, context.optString("ErrorInfo", ""));
        } catch (org.json.JSONException | com.google.gson.JsonParseException invalid) {
            UserSingleton.get().setAndroidEntryContext(
                    java.util.Collections.emptyList(), "部门权限回执不完整，请重新登录。");
        }
    }

    // 后台交接不阻塞普通登录，页面只消费票据或错误，不需要再次输入密码。
    private static class FinanceLoginHandoff extends AsyncTask<String, Void, WsResult> {
        private final Context context;
        private final int hrId;
        private final int generation;

        FinanceLoginHandoff(Context context, int hrId, int generation) {
            this.context = context;
            this.hrId = hrId;
            this.generation = generation;
        }

        @Override
        protected WsResult doInBackground(String... credentials) {
            try {
                return WebServiceUtil.openFinanceStocktakeSession(context, credentials[0], credentials[1]);
            } finally {
                credentials[0] = null;
                credentials[1] = null;
            }
        }

        @Override
        protected void onPostExecute(WsResult reply) {
            String session = "";
            String error = "财务 SOAP 未返回有效回执";
            if (reply != null) {
                if (!reply.getResult()) {
                    error = reply.getErrorInfo();
                } else if (reply.getID() != null && reply.getID().longValue() == hrId) {
                    try {
                        session = new org.json.JSONObject(reply.getInfo()).getString("SessionToken");
                        error = "";
                    } catch (org.json.JSONException e) {
                        error = "财务 SOAP 回执缺少会话票据";
                    }
                } else {
                    error = "财务回执账号与当前登录人员不一致";
                }
            }
            UserSingleton.get().finishFinanceStocktakeLogin(generation, hrId, session, error);
        }
    }

    //    private UserInfoEntity userInfo;
//
//
    private class GetHrNameAsyncTask extends AsyncTask<String, Void, Void> {
        //Image hr_photo;
        @Override
        protected Void doInBackground(String... params) {
            int hrId = Integer.parseInt(params[0]);
//            userInfo = WebServiceUtil.getHRName_Bu(userInfo.getHR_ID());
            UserInfoEntity userInfo = WebServiceUtil.getHRName_Bu(hrId);
            UserSingleton.get().setHRID(hrId);
            UserSingleton.get().setHRName(userInfo.getHR_Name());
            UserSingleton.get().setUserInfo(userInfo);
//            if (userInfo != null) {
//                Bitmap userPic = CommonUtil.getUserPic(LoginActivity.this, userPictureMap, userInfo.getHR_ID());
//            }
            return null;
        }

        @Override
        protected void onPreExecute() {
//            scanProgressBar.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(Void result) {
//            if (userInfo != null) {
////                setTvUserName();
////                if (pictureBitmap != null) {
////                    avatarImageView.setImageBitmap(pictureBitmap);
////                }
//            } else {
//                Toast.makeText(LoginActivity.this, "无法访问服务器，请检查网络连接是否正常", Toast.LENGTH_LONG).show();
//            }

//            scanProgressBar.setVisibility(View.GONE);
            MobclickAgent.onEvent(LoginActivity.this, StringConstantUtil.Umeng_event_scan_hr_login);
            if (UserSingleton.get().getUserInfo() != null) {
                Intent intent = new Intent(LoginActivity.this, MobileMainActivity.class);
//            intent.putExtra(IntentConstant.Intent_Extra_hr_id, Integer.parseInt(qrContent[2]));
                intent.putExtra(IntentConstant.Intent_Extra_hr_id, UserSingleton.get().getHRID());
                UserSingleton.get().setHasSwitchedBu(false);//每次登录进来置空
                startActivity(intent);
                finish();
            }
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

    }

    private class GetDownloadUrlTask extends AsyncTask<String, Void, WsResult> {
        //Image hr_photo;
        String updateLog = "";

        @Override
        protected WsResult doInBackground(String... params) {
            if (params != null && params.length > 0) {
                updateLog = params[0];
            }
            WsResult result = WebServiceUtil.getDownloadUrl();
            return result;
        }

        @Override
        protected void onPreExecute() {
//            scanProgressBar.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(WsResult result) {
//
//            MobclickAgent.onEvent(LoginActivity.this, StringConstantUtil.Umeng_event_scan_hr_login);
            if (result != null && result.getResult() && !TextUtils.isEmpty(result.getErrorInfo())) {
                APPUpgradeManager.with(LoginActivity.this)
                        .setNeedShowToast(true)
//                                .setAPIService(APIDefine.SERVICE_BASE)
//                                .setAPIUrl(APIDefine.API_check_new_version)
//                                .setAppName(getString(R.string.app_name))
                        .setApkDownloadedPath(FileUtil.getCachePath())
//                                .setVersionName(APPUtil.getVersionName()).setVersionCode(APPUtil.getVersionCode() + "")
//                                .builder().checkNewVersion(APPUpgradeManager.NAME_MaterialsManager);
                        .builder().showForceUpdateDialog(updateLog, result.getErrorInfo());
            } else {
                ToastUtil.showToastShort(R.string.get_download_url_fail);
            }
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

    }

    private class GetTestNameListTask extends AsyncTask<String, Void, WsResult> {
        //Image hr_photo;
        String updateLog = "";

        @Override
        protected WsResult doInBackground(String... params) {
            if (params != null && params.length > 0) {
                updateLog = params[0];
            }
            WsResult result = WebServiceUtil.getDownloadUrl();
            return result;
        }

        @Override
        protected void onPreExecute() {
//            scanProgressBar.setVisibility(View.VISIBLE);
        }

        @Override
        protected void onPostExecute(WsResult result) {
//
//            MobclickAgent.onEvent(LoginActivity.this, StringConstantUtil.Umeng_event_scan_hr_login);
            if (result != null && result.getResult() && !TextUtils.isEmpty(result.getErrorInfo())) {
                APPUpgradeManager.with(LoginActivity.this)
                        .setNeedShowToast(true)
//                                .setAPIService(APIDefine.SERVICE_BASE)
//                                .setAPIUrl(APIDefine.API_check_new_version)
//                                .setAppName(getString(R.string.app_name))
                        .setApkDownloadedPath(FileUtil.getCachePath())
//                                .setVersionName(APPUtil.getVersionName()).setVersionCode(APPUtil.getVersionCode() + "")
//                                .builder().checkNewVersion(APPUpgradeManager.NAME_MaterialsManager);
                        .builder().showForceUpdateDialog(updateLog, result.getErrorInfo());
            } else {
                ToastUtil.showToastShort("获取下载链接失败！");
            }
        }

        @Override
        protected void onProgressUpdate(Void... values) {
        }

    }

}
