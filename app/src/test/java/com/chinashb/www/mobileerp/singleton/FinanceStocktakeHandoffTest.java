package com.chinashb.www.mobileerp.singleton;

import com.chinashb.www.mobileerp.basicobject.UserInfoEntity;

import org.junit.After;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class FinanceStocktakeHandoffTest {
    private final UserSingleton user = UserSingleton.get();

    @After
    public void clear() {
        user.setUserInfo(null);
        user.setHRID(0);
        user.clearFinanceStocktakeLogin();
    }

    @Test
    public void samePersonLoadsProfileAndSwitchesBuWithoutLosingToken() {
        user.setHRID(100);
        int generation = user.beginFinanceStocktakeLogin();
        assertTrue(user.isFinanceStocktakePending());
        user.finishFinanceStocktakeLogin(generation, 100, "test-token", null);
        UserInfoEntity profile = new UserInfoEntity();
        profile.setHR_ID(100);
        user.setUserInfo(profile);
        UserInfoEntity finance = new UserInfoEntity();
        finance.setHR_ID(100);
        finance.setBu_ID(212);
        user.setUserInfo(finance);
        assertEquals("test-token", user.getFinanceStocktakeToken());
        assertFalse(user.isFinanceStocktakePending());
    }

    @Test
    public void resultsFromEarlierLoginCannotBecomeCurrentToken() {
        user.setHRID(100);
        int old = user.beginFinanceStocktakeLogin();
        int current = user.beginFinanceStocktakeLogin();
        user.finishFinanceStocktakeLogin(old, 100, "stale-token", null);
        assertTrue(user.isFinanceStocktakePending());
        user.finishFinanceStocktakeLogin(current, 200, "other-person-token", null);
        assertTrue(user.getFinanceStocktakeToken().isEmpty());
        user.finishFinanceStocktakeLogin(current, 100, "", "connection failed");
        assertFalse(user.isFinanceStocktakePending());
        assertEquals("connection failed", user.getFinanceStocktakeError());
    }

    @Test
    public void logoutAndChangingEnvironmentInvalidatePendingAuthorization() {
        user.setHRID(100);
        int old = user.beginFinanceStocktakeLogin();
        user.clearFinanceStocktakeLogin();
        user.finishFinanceStocktakeLogin(old, 100, "logged-out-token", null);
        assertTrue(user.getFinanceStocktakeToken().isEmpty());
        int pending = user.beginFinanceStocktakeLogin();
        user.setTestEnvironment(!user.isTestEnvironment());
        user.finishFinanceStocktakeLogin(pending, 100, "wrong-environment-token", null);
        assertTrue(user.getFinanceStocktakeToken().isEmpty());
        assertFalse(user.isFinanceStocktakePending());
    }
}
