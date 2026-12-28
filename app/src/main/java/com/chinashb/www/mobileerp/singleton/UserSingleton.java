package com.chinashb.www.mobileerp.singleton;

import com.chinashb.www.mobileerp.basicobject.UserAllInfoEntity;
import com.chinashb.www.mobileerp.basicobject.UserInfoEntity;
import com.chinashb.www.mobileerp.bean.BUItemBean;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/***
 * @date 创建时间 2019/6/17 10:46 AM
 * @author 作者: liweifeng
 * @description 用单例模式管理用户，包含登录状态等
 */
public class UserSingleton {
    public boolean hasSwitchedBu;
    private HashMap<Integer, String> departmentMap;
    private UserAllInfoEntity userAllInfoEntity;
    private boolean isCurrentInnerNetLink;
    //2024-01-04暂时去掉serverback的判断
//    private boolean serverBack;
    private boolean testEnvironment;
    private UserInfoEntity userInfo;
    private int HRID;
    private String HRName;
    // 杭州盘点票据仅在当前手机登录周期的内存中保留。
    private String hangzhouStocktakeToken;
    private String hangzhouStocktakeError;
    // 财务抽盘票据只在当前手机登录内存保留，退出或换站点后重新验证。
    private String financeStocktakeToken = "";
    private String financeStocktakeError = "";
    private boolean financeStocktakePending;
    private int financeLoginGeneration;
    private String HRNO;
    private String HR_IDCardNO;
    private boolean stockPermit = false;
    private List<BUItemBean> androidEntryScopes;
    private BUItemBean selectedEntryScope;
    private String androidEntryError;
    //// TODO: 5/6/25  全局变量，给查冻结备注使用
    private int itemID;

    private UserSingleton() {

    }

    public static UserSingleton get() {
        return UserSingletonHelper.instance;
    }

    public boolean isTestEnvironment() {
        return testEnvironment;
    }

    public UserSingleton setTestEnvironment(boolean testEnvironment) {
        if (this.testEnvironment != testEnvironment) {
            setHangzhouStocktakeSession(null, null);
            clearFinanceStocktakeLogin();
            invalidateAndroidEntryContext();
        }
        this.testEnvironment = testEnvironment;
        return this;
    }

//    public boolean isServerBack() {
//        return serverBack;
//    }
//
//    public void setServerBack(boolean serverBack) {
//        this.serverBack = serverBack;
//    }

    public boolean isCurrentInnerNetLink() {
        return isCurrentInnerNetLink;
    }

    public void setCurrentInnerNetLink(boolean currentInnerNetLink) {
        if (isCurrentInnerNetLink != currentInnerNetLink) {
            setHangzhouStocktakeSession(null, null);
            clearFinanceStocktakeLogin();
            invalidateAndroidEntryContext();
        }
        isCurrentInnerNetLink = currentInnerNetLink;
    }

    public boolean isHasSwitchedBu() {
        return hasSwitchedBu;
    }

    public void setHasSwitchedBu(boolean hasSwitchedBu) {
        this.hasSwitchedBu = hasSwitchedBu;
    }

    public UserInfoEntity getUserInfo() {
        return userInfo;
    }

    public UserSingleton setUserInfo(UserInfoEntity userInfo) {
        // 首次加载本人资料、切换本人BU都不能清空主登录交接的财务票据。
        if (userInfo == null || userInfo.getHR_ID() != HRID) {
            clearFinanceStocktakeLogin();
            clearAndroidEntryContext();
        }
        this.userInfo = userInfo;
        if (hasAndroidEntryContext()) {
            // 默认业务BU必须在本次登入回执里；财务部门由用户显式切换，不把普通BU当财务。
            selectedEntryScope = null;
            stockPermit = false;
            if (userInfo != null) {
                for (BUItemBean entry : androidEntryScopes) {
                    if (!entry.isFinance() && entry.getBUId() == userInfo.getBu_ID()
                            && entry.getCompanyID() == userInfo.getCompany_ID()) {
                        selectedEntryScope = entry;
                        stockPermit = entry.hasWarehousePermit();
                        break;
                    }
                }
            }
        }
        return this;
    }

    public String getHR_IDCardNO() {
        return HR_IDCardNO;
    }

    public void setHR_IDCardNO(String HR_IDCardNO) {
        this.HR_IDCardNO = HR_IDCardNO;
    }

    public String getHRNO() {
        return HRNO;
    }

    public void setHRNO(String HRNO) {
        this.HRNO = HRNO;
    }

    public String getHRName() {
        return HRName;
    }

    public int getItemID() {
        return itemID;
    }

    public UserSingleton setItemID(int itemID) {
        this.itemID = itemID;
        return this;
    }

    public UserSingleton setHRName(String HRName) {
        this.HRName = HRName;
        return this;
    }

    public boolean isStockPermit() {
        return stockPermit;
    }

    public void setStockPermit(boolean b) {
        stockPermit = b;
    }

    public int getHRID() {
        return HRID;
    }

    public UserSingleton setHRID(int HRID) {
        if (this.HRID != HRID) {
            setHangzhouStocktakeSession(null, null);
            clearFinanceStocktakeLogin();
            clearAndroidEntryContext();
        }
        this.HRID = HRID;
        return this;
    }

    public void setAndroidEntryContext(List<BUItemBean> scopes, String error) {
        androidEntryScopes = new ArrayList<>(scopes);
        androidEntryError = error;
        selectedEntryScope = null;
        stockPermit = false;
    }

    public void clearAndroidEntryContext() {
        if (androidEntryScopes != null) {
            stockPermit = false;
        }
        androidEntryScopes = null;
        selectedEntryScope = null;
        androidEntryError = null;
    }

    private void invalidateAndroidEntryContext() {
        if (hasAndroidEntryContext()) {
            // 换站点后不要把旧站点的菜单权限带进去，也不要降级到旧SQL名单。
            setAndroidEntryContext(java.util.Collections.emptyList(), "已切换站点，请重新登录后选择部门。");
        }
    }

    public boolean hasAndroidEntryContext() {
        return androidEntryScopes != null;
    }

    public List<BUItemBean> getAndroidEntryScopes() {
        return androidEntryScopes == null ? null : new ArrayList<>(androidEntryScopes);
    }

    public String getAndroidEntryError() {
        return androidEntryError;
    }

    public BUItemBean findAndroidEntryScope(BUItemBean choice) {
        if (choice == null || androidEntryScopes == null) {
            return null;
        }
        for (BUItemBean entry : androidEntryScopes) {
            if (entry.getCompanyID() == choice.getCompanyID() && entry.getBUId() == choice.getBUId()
                    && entry.getDepartmentId() == choice.getDepartmentId() && entry.isFinance() == choice.isFinance()) {
                return entry;
            }
        }
        return null;
    }

    public void selectAndroidEntryScope(BUItemBean verifiedEntry) {
        selectedEntryScope = findAndroidEntryScope(verifiedEntry);
        stockPermit = selectedEntryScope != null && selectedEntryScope.hasWarehousePermit();
    }

    public boolean isAndroidFinanceEntry() {
        return selectedEntryScope != null && selectedEntryScope.isFinance();
    }

    public boolean canOpenAndroidPartStocktake() {
        return selectedEntryScope != null && selectedEntryScope.canOpenPartStocktake();
    }

    public void setHangzhouStocktakeSession(String token, String error) {
        hangzhouStocktakeToken = token;
        hangzhouStocktakeError = error;
    }

    public String getHangzhouStocktakeToken() {
        return hangzhouStocktakeToken;
    }

    public String getHangzhouStocktakeError() {
        return hangzhouStocktakeError;
    }

    public String getFinanceStocktakeToken() {
        return financeStocktakeToken;
    }

    public int beginFinanceStocktakeLogin() {
        clearFinanceStocktakeLogin();
        financeStocktakePending = true;
        return financeLoginGeneration;
    }

    public void finishFinanceStocktakeLogin(int generation, int hrId, String token, String error) {
        // 退出、换账号或换站点后，迟到的旧回执不能给新的登录会话恢复权限。
        if (generation != financeLoginGeneration || hrId != HRID) {
            return;
        }
        financeStocktakePending = false;
        financeStocktakeToken = token == null ? "" : token;
        financeStocktakeError = error == null ? "" : error;
    }

    public void clearFinanceStocktakeLogin() {
        financeLoginGeneration++;
        financeStocktakePending = false;
        financeStocktakeToken = "";
        financeStocktakeError = "";
    }

    public boolean isFinanceStocktakePending() {
        return financeStocktakePending;
    }

    public String getFinanceStocktakeError() {
        return financeStocktakeError;
    }

    public HashMap<Integer, String> getDepartmentMap() {
        return departmentMap;
    }

    public void setDepartmentMap(HashMap<Integer, String> departmentIDNameMap) {
        this.departmentMap = departmentIDNameMap;
    }

    public UserAllInfoEntity getUserAllInfoEntity() {
        return userAllInfoEntity;
    }

    public void setUserAllInfoEntity(UserAllInfoEntity userAllInfoEntity) {
        this.userAllInfoEntity = userAllInfoEntity;
    }

    public boolean hasLogin() {
        return userInfo != null && userInfo.getHR_ID() > 0;
    }

//    public boolean isUserLogin() {
//        if (userInfo != null) {
//            if (userInfo.getHR_ID() > 0) {
//                return true;
//            } else {
//                CommonUtil.ShowToast(this, "请先登录", R.mipmap.warning, Toast.LENGTH_SHORT);
//                return false;
//            }
//
//        } else {
//            CommonUtil.ShowToast(this, "请先登录", R.mipmap.warning, Toast.LENGTH_SHORT);
//            return false;
//        }
//
//    }

    private static class UserSingletonHelper {
        private static UserSingleton instance = new UserSingleton();

    }

//    protected Boolean isUserLogin() {
//        if (userInfo != null) {
//            if (userInfo.getHR_ID() > 0) {
//                return true;
//            } else {
//                CommonUtil.ShowToast(this, "请先登录", R.mipmap.warning, Toast.LENGTH_SHORT);
//                return false;
//            }
//
//        } else {
//            CommonUtil.ShowToast(this, "请先登录", R.mipmap.warning, Toast.LENGTH_SHORT);
//            return false;
//        }
//
//    }

}
