package com.chinashb.www.mobileerp.warehouse;

import java.math.BigDecimal;

/** The operator supplies package count, per-package quantity and/or loose units. */
final class InventoryCountQuantity {
    final int packageCount;
    final BigDecimal perPackage;
    final BigDecimal loose;
    final BigDecimal total;

    private InventoryCountQuantity(int packageCount, BigDecimal perPackage, BigDecimal loose) {
        this.packageCount = packageCount;
        this.perPackage = perPackage;
        this.loose = loose;
        this.total = BigDecimal.valueOf(packageCount).multiply(perPackage).add(loose).stripTrailingZeros();
    }

    static InventoryCountQuantity fromInput(String packageCount, String perPackage, String loose) {
        return fromInput(packageCount, perPackage, loose, "");
    }

    static InventoryCountQuantity fromInput(String packageCount, String perPackage, String loose,
                                            String suggestedPerPackage) {
        String packages = packageCount.trim();
        String per = perPackage.trim();
        String pieces = loose.trim();
        // Only loose pieces were entered. An unchanged suggestion is not an entered package count.
        if (packages.isEmpty() && !pieces.isEmpty() && per.equals(suggestedPerPackage)) {
            per = "";
        }
        if (packages.isEmpty() && per.isEmpty() && pieces.isEmpty()) {
            throw new IllegalArgumentException("请手工填写整箱数量和每箱数量，或填写散件数");
        }
        try {
            int n = packages.isEmpty() ? 0 : Integer.parseInt(packages);
            BigDecimal pn = decimal(per);
            BigDecimal dq = decimal(pieces);
            if (n < 0 || pn.signum() < 0 || dq.signum() < 0) {
                throw new IllegalArgumentException("盘点数量不能为负数");
            }
            // 纯散件时，两项整箱数据可留空或填0；例如0、空、5按0×0+5提交。
            boolean looseOnly = n == 0 && pn.signum() == 0 && dq.signum() > 0;
            if (packages.isEmpty() != per.isEmpty() && !looseOnly) {
                throw new IllegalArgumentException("整箱数和每箱数量请一起填写；没有整箱时只填散件数");
            }
            return new InventoryCountQuantity(n, pn, dq);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("整箱数必须是整数，请核对每箱数量和散件数");
        }
    }

    private static BigDecimal decimal(String text) {
        if (text.isEmpty()) {
            return BigDecimal.ZERO;
        }
        if (!text.matches("[+-]?(?:[0-9]+(?:\\.[0-9]*)?|\\.[0-9]+)")) {
            throw new NumberFormatException();
        }
        return new BigDecimal(text);
    }
}
