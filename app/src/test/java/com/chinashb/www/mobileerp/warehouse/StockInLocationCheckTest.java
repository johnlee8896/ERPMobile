package com.chinashb.www.mobileerp.warehouse;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class StockInLocationCheckTest {
    @Test
    public void sameLocationMatchesWithOptionalLayoutPrefix() {
        assertFalse(StockInLocationCheck.isMismatch("D1.D1-1-1", "零件库.D1.d1-1-1", 1, 1));
        assertFalse(StockInLocationCheck.isMismatch("D1-1-1", "零件库.D1.D1-1-1", 1, 1));
    }

    @Test
    public void wrongSlotAreaOrBuRequiresConfirmation() {
        assertTrue(StockInLocationCheck.isMismatch("D1.D1-1-1", "D1.D1-1-2", 1, 1));
        assertTrue(StockInLocationCheck.isMismatch("D1.D1-1-1", "D2.D1-1-1", 1, 1));
        assertTrue(StockInLocationCheck.isMismatch("D1.D1-1-1", "D1.D1-1-1", 1, 2));
        assertTrue(StockInLocationCheck.isMismatch("D1.D1-1-1", "", 1, 1));
    }

    @Test
    public void unavailableAndReferenceOnlyRecommendationsDoNotWarn() {
        assertFalse(StockInLocationCheck.isMismatch(null, "D1.D1-1-2", 1, 1));
        assertFalse(StockInLocationCheck.isMismatch("该物料还未进行区域放置设置，请先设置。", "D1.D1-1-2", 1, 1));
        assertFalse(StockInLocationCheck.isMismatch("该物料设置区域的库位已满，之前存放的位置之一是D1.D1-1-1。", "D1.D1-1-2", 1, 1));
        assertFalse(StockInLocationCheck.isMismatch("建议库位查询超时，请按现场情况选择实际库位。", "D1.D1-1-2", 1, 1));
    }
}
