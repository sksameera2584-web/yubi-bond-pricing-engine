package com.yubi.bond;

import java.time.LocalDate;

public final class BondPricerTest {
    private static int passed = 0;

    public static void main(String[] args) {
        testParBondOnCouponDate();
        testHigherYieldMeansLowerPrice();
        testAccruedInterestIsPositiveBetweenCoupons();
        testInvalidFrequencyRejected();
        testSettlementAfterMaturityRejected();
        System.out.println("All " + passed + " tests passed.");
    }

    private static void testParBondOnCouponDate() {
        Bond bond = new Bond(1000, 0.05, 0.05, 1,
                LocalDate.parse("2025-01-01"), LocalDate.parse("2027-01-01"));
        BondPricer.Result result = BondPricer.price(bond);
        check(Math.abs(result.dirtyPrice - 1000.0) < 0.01, "Par bond price should be near face value");
        check(Math.abs(result.accruedInterest) < 0.000001, "Accrued interest on coupon date should be zero");
    }

    private static void testHigherYieldMeansLowerPrice() {
        LocalDate settlement = LocalDate.parse("2025-01-01");
        LocalDate maturity = LocalDate.parse("2028-01-01");
        BondPricer.Result lowYield = BondPricer.price(new Bond(1000, 0.05, 0.04, 1, settlement, maturity));
        BondPricer.Result highYield = BondPricer.price(new Bond(1000, 0.05, 0.07, 1, settlement, maturity));
        check(lowYield.cleanPrice > highYield.cleanPrice, "Higher yield should reduce bond price");
    }

    private static void testAccruedInterestIsPositiveBetweenCoupons() {
        Bond bond = new Bond(1000, 0.06, 0.06, 2,
                LocalDate.parse("2025-04-01"), LocalDate.parse("2027-01-01"));
        BondPricer.Result result = BondPricer.price(bond);
        check(result.accruedInterest > 0.0, "Accrued interest should be positive between coupon dates");
        check(Math.abs((result.dirtyPrice - result.cleanPrice) - result.accruedInterest) < 0.000001,
                "Dirty minus clean price should equal accrued interest");
    }

    private static void testInvalidFrequencyRejected() {
        expectFailure(() -> new Bond(1000, 0.05, 0.05, 4,
                LocalDate.parse("2025-01-01"), LocalDate.parse("2027-01-01")),
                "Unsupported frequency should be rejected");
    }

    private static void testSettlementAfterMaturityRejected() {
        expectFailure(() -> new Bond(1000, 0.05, 0.05, 1,
                LocalDate.parse("2028-01-01"), LocalDate.parse("2027-01-01")),
                "Settlement after maturity should be rejected");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        passed++;
        System.out.println("PASS: " + message);
    }

    private static void expectFailure(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError(message);
        } catch (IllegalArgumentException expected) {
            passed++;
            System.out.println("PASS: " + message);
        }
    }
}
