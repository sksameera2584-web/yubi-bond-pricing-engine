package com.yubi.bond;

import java.time.LocalDate;

public final class BondPricerTest {
    private static int passed = 0;

    public static void main(String[] args) {
        testParBondOnCouponDate();
        testHigherYieldMeansLowerPrice();
        testLowerYieldMeansHigherPrice();
        testAccruedInterestIsPositiveBetweenCoupons();
        testAccruedInterestUsesCorrectPreviousCoupon();
        testZeroCouponBond();
        testInvalidFrequencyRejected();
        testSettlementAfterMaturityRejected();
        System.out.println("All " + passed + " assertions passed.");
    }

    private static void testParBondOnCouponDate() {
        Bond bond = new Bond(1000, 0.05, 0.05, 1,
                LocalDate.parse("2025-01-01"), LocalDate.parse("2027-01-01"));
        BondPricer.Result result = BondPricer.price(bond);
        check(Math.abs(result.dirtyPrice - 1000.0) < 0.01, "Par bond price is near face value");
        check(Math.abs(result.accruedInterest) < 0.000001, "Accrued interest on coupon date is zero");
    }

    private static void testHigherYieldMeansLowerPrice() {
        LocalDate settlement = LocalDate.parse("2025-01-01");
        LocalDate maturity = LocalDate.parse("2028-01-01");
        BondPricer.Result low = BondPricer.price(new Bond(1000, 0.05, 0.04, 1, settlement, maturity));
        BondPricer.Result high = BondPricer.price(new Bond(1000, 0.05, 0.07, 1, settlement, maturity));
        check(low.cleanPrice > high.cleanPrice, "Higher yield reduces bond price");
    }

    private static void testLowerYieldMeansHigherPrice() {
        LocalDate settlement = LocalDate.parse("2025-01-01");
        LocalDate maturity = LocalDate.parse("2028-01-01");
        BondPricer.Result low = BondPricer.price(new Bond(1000, 0.05, 0.03, 1, settlement, maturity));
        BondPricer.Result atCoupon = BondPricer.price(new Bond(1000, 0.05, 0.05, 1, settlement, maturity));
        check(low.cleanPrice > atCoupon.cleanPrice, "Yield below coupon produces a premium price");
    }

    private static void testAccruedInterestIsPositiveBetweenCoupons() {
        Bond bond = new Bond(1000, 0.06, 0.06, 2,
                LocalDate.parse("2025-04-01"), LocalDate.parse("2027-01-01"));
        BondPricer.Result result = BondPricer.price(bond);
        check(result.accruedInterest > 0.0, "Accrued interest is positive between coupon dates");
        check(Math.abs((result.dirtyPrice - result.cleanPrice) - result.accruedInterest) < 0.000001,
                "Dirty price minus clean price equals accrued interest");
    }

    private static void testAccruedInterestUsesCorrectPreviousCoupon() {
        Bond bond = new Bond(1000, 0.06, 0.06, 2,
                LocalDate.parse("2025-04-01"), LocalDate.parse("2027-01-01"));
        BondPricer.Result result = BondPricer.price(bond);
        // Jan 1 to Jul 1 2025 is the current coupon period: 90 elapsed days out of 181.
        double expected = 30.0 * 90.0 / 181.0;
        check(Math.abs(result.accruedInterest - expected) < 0.000001,
                "Accrued interest uses Jan 1 as previous coupon date");
    }

    private static void testZeroCouponBond() {
        Bond bond = new Bond(1000, 0.0, 0.05, 1,
                LocalDate.parse("2025-01-01"), LocalDate.parse("2026-01-01"));
        BondPricer.Result result = BondPricer.price(bond);
        check(result.accruedInterest == 0.0, "Zero-coupon bond has zero accrued coupon interest");
        check(result.dirtyPrice > 0.0 && result.dirtyPrice < 1000.0,
                "Positive-yield zero-coupon bond is priced below face value");
    }

    private static void testInvalidFrequencyRejected() {
        expectFailure(() -> new Bond(1000, 0.05, 0.05, 4,
                LocalDate.parse("2025-01-01"), LocalDate.parse("2027-01-01")),
                "Unsupported coupon frequency is rejected");
    }

    private static void testSettlementAfterMaturityRejected() {
        expectFailure(() -> new Bond(1000, 0.05, 0.05, 1,
                LocalDate.parse("2028-01-01"), LocalDate.parse("2027-01-01")),
                "Settlement on/after maturity is rejected");
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError("FAIL: " + message);
        passed++;
        System.out.println("PASS: " + message);
    }

    private static void expectFailure(Runnable action, String message) {
        try {
            action.run();
            throw new AssertionError("FAIL: " + message);
        } catch (IllegalArgumentException expected) {
            passed++;
            System.out.println("PASS: " + message);
        }
    }
}
