package com.chinashb.www.mobileerp.warehouse;

import java.util.Locale;

final class StockInLocationCheck {
    private StockInLocationCheck() {
    }

    static boolean isMismatch(String recommendation, String actual, int recommendedBu, int actualBu) {
        String expected = normalize(recommendation);
        if (!isLocationRecommendation(expected)) { return false; }
        if (recommendedBu > 0 && actualBu > 0 && recommendedBu != actualBu) { return true; }

        // Normal suggestions use Area.Slot; a same-lot rework suggestion may contain just Slot.
        // The scanner can prefix the same location with Layout, e.g. Layout.Area.Slot.
        String scanned = normalize(actual);
        return !scanned.equals(expected) && !scanned.endsWith("." + expected);
    }

    private static boolean isLocationRecommendation(String expected) {
        // Legacy SOAP uses IstName for either a real suggestion or a display-only message.
        return !expected.isEmpty() && !expected.equals("NULL") && !expected.startsWith("ANYTYPE")
                && !expected.contains("已满") && !expected.contains("放置设置")
                && !expected.contains("没有启用") && !expected.contains("查询失败")
                && !expected.contains("查询超时") && !expected.contains("不推荐")
                && !expected.contains("溢库") && !expected.contains("之前存放")
                && !expected.contains("请") && !expected.contains("出错");
    }

    private static String normalize(String value) {
        if (value == null) { return ""; }
        return value.trim().replace('．', '.').replace('－', '-')
                .replaceAll("\\s*\\.\\s*", ".").toUpperCase(Locale.ROOT);
    }
}
