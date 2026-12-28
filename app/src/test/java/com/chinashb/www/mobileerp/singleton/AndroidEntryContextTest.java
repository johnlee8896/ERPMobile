package com.chinashb.www.mobileerp.singleton;

import com.chinashb.www.mobileerp.basicobject.UserInfoEntity;
import com.chinashb.www.mobileerp.bean.BUItemBean;
import com.google.gson.Gson;

import org.junit.After;
import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class AndroidEntryContextTest {
    private final UserSingleton user = UserSingleton.get();

    @After
    public void reset() {
        user.clearAndroidEntryContext();
        user.setUserInfo(null);
        user.setHRID(0);
        user.setStockPermit(false);
    }

    @Test
    public void selectedScopeSeparatesWarehouseAndStocktakePermissions() {
        BUItemBean stocktakeOnly = scope(100, 60, false, false, true);
        BUItemBean warehouse = scope(101, 60, false, true, false);
        BUItemBean finance = scope(0, 61, true, false, false);
        user.setHRID(7);
        user.setAndroidEntryContext(Arrays.asList(stocktakeOnly, warehouse, finance), "");

        select(stocktakeOnly);
        assertTrue(user.canOpenAndroidPartStocktake());
        assertFalse(user.isStockPermit());
        select(warehouse);
        assertTrue(user.isStockPermit());
        assertFalse(user.canOpenAndroidPartStocktake());
        select(finance);
        assertTrue(user.isAndroidFinanceEntry());
        assertFalse(user.isStockPermit());
        assertNull(user.findAndroidEntryScope(scope(0, 99, true, true, true)));
    }

    @Test
    public void changingSiteDoesNotFallBackToLegacyMenus() {
        BUItemBean warehouse = scope(101, 60, false, true, false);
        user.setHRID(7);
        user.setAndroidEntryContext(Collections.singletonList(warehouse), "");
        select(warehouse);
        user.setCurrentInnerNetLink(!user.isCurrentInnerNetLink());

        assertTrue(user.hasAndroidEntryContext());
        assertTrue(user.getAndroidEntryScopes().isEmpty());
        assertFalse(user.isStockPermit());
    }

    private void select(BUItemBean entry) {
        UserInfoEntity profile = new UserInfoEntity();
        profile.setHR_ID(7);
        profile.setCompany_ID(38);
        profile.setBu_ID(entry.getBUId());
        user.setUserInfo(profile);
        user.selectAndroidEntryScope(entry);
    }

    private static BUItemBean scope(int bu, int department, boolean finance, boolean legacy, boolean stocktake) {
        return new Gson().fromJson("{\"Company_ID\":38,\"bu_id\":" + bu
                + ",\"Department_ID\":" + department + ",\"IsFinance\":" + finance
                + ",\"HasWarehousePermit\":" + legacy + ",\"CanOpenPartStocktake\":" + stocktake + "}", BUItemBean.class);
    }
}
