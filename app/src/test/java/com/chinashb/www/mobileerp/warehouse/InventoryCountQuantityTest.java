package com.chinashb.www.mobileerp.warehouse;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class InventoryCountQuantityTest {
    @Test(expected = IllegalArgumentException.class)
    public void blankIsNotZero() {
        InventoryCountQuantity.fromInput("", " ", "");
    }

    @Test public void explicitZeroIsKept() {
        assertEquals("0", InventoryCountQuantity.fromInput("", "", "0").total.toPlainString());
    }

    @Test public void packagesAndLooseAreCalculated() {
        assertEquals("123", InventoryCountQuantity.fromInput("4", "30", "3").total.toPlainString());
    }

    @Test public void fractionalUnitsKeepTheirPrecision() {
        assertEquals("1.07", InventoryCountQuantity.fromInput("2", "0.35", "0.37").total.toPlainString());
    }

    @Test public void looseOnlyAcceptsBlankAndZeroPackageFields() {
        for (String packages : new String[]{"", "0"}) {
            for (String perPackage : new String[]{"", "0.0"}) {
                InventoryCountQuantity quantity = InventoryCountQuantity.fromInput(packages, perPackage, "5.5");
                assertEquals(0, quantity.packageCount);
                assertEquals(0, quantity.perPackage.signum());
                assertEquals("5.5", quantity.total.toPlainString());
            }
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void partialPackageEntryIsRejected() {
        InventoryCountQuantity.fromInput("2", "", "5");
    }

    @Test(expected = IllegalArgumentException.class)
    public void positivePerPackageStillRequiresPackageCount() {
        InventoryCountQuantity.fromInput("", "30", "5");
    }

    @Test public void unchangedSuggestionDoesNotBlockLooseOnlyCount() {
        InventoryCountQuantity quantity = InventoryCountQuantity.fromInput("", "25", "5", "25");
        assertEquals("5", quantity.total.toPlainString());
        assertEquals(0, quantity.perPackage.signum());
    }

    @Test public void editedSuggestionIsUsedWhenPackagesAreEntered() {
        assertEquals("43", InventoryCountQuantity.fromInput("2", "20", "3", "25").total.toPlainString());
    }

    @Test(expected = IllegalArgumentException.class)
    public void suggestionAloneIsNotAnActualCount() {
        InventoryCountQuantity.fromInput("", "25", "", "25");
    }

    @Test(expected = IllegalArgumentException.class)
    public void packagingCountMustBeAnInteger() {
        InventoryCountQuantity.fromInput("1.5", "30", "");
    }

    @Test(expected = IllegalArgumentException.class)
    public void negativeQuantityIsRejected() {
        InventoryCountQuantity.fromInput("", "", "-1");
    }
}
