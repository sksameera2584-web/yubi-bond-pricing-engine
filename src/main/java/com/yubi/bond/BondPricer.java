package com.yubi.bond;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Pricing for regular fixed-rate bonds using an Actual/Actual coupon-period fraction. */
public final class BondPricer {
    private BondPricer() { }

    public static final class Result {
        public final double accruedInterest;
        public final double dirtyPrice;
        public final double cleanPrice;
        public final int futureCashFlowCount;

        private Result(double accruedInterest, double dirtyPrice,
                       double cleanPrice, int futureCashFlowCount) {
            this.accruedInterest = accruedInterest;
            this.dirtyPrice = dirtyPrice;
            this.cleanPrice = cleanPrice;
            this.futureCashFlowCount = futureCashFlowCount;
        }
    }

    public static Result price(Bond bond) {
        List<LocalDate> dates = couponDates(bond);
        LocalDate nextCoupon = dates.get(0);
        // The previous coupon is one regular coupon interval BEFORE the next coupon.
        // Do not use dates.get(1): that is the coupon AFTER the next coupon.
        LocalDate previousCoupon = nextCoupon.minusMonths(12L / bond.getFrequency());

        double periodDays = ChronoUnit.DAYS.between(previousCoupon, nextCoupon);
        double elapsedDays = ChronoUnit.DAYS.between(previousCoupon, bond.getSettlementDate());
        double daysToNextCoupon = ChronoUnit.DAYS.between(bond.getSettlementDate(), nextCoupon);
        double fractionToNext = daysToNextCoupon / periodDays;

        double coupon = bond.getFaceValue() * bond.getAnnualCouponRate() / bond.getFrequency();
        double accrued = coupon * elapsedDays / periodDays;
        double periodicYield = bond.getAnnualYield() / bond.getFrequency();

        double dirty = 0.0;
        for (int i = 0; i < dates.size(); i++) {
            LocalDate paymentDate = dates.get(i);
            double cashFlow = coupon;
            if (paymentDate.equals(bond.getMaturityDate())) {
                cashFlow += bond.getFaceValue();
            }
            double exponent = fractionToNext + i;
            dirty += cashFlow / Math.pow(1.0 + periodicYield, exponent);
        }

        return new Result(accrued, dirty, dirty - accrued, dates.size());
    }

    /** Returns future coupon dates in ascending order, including maturity. */
    private static List<LocalDate> couponDates(Bond bond) {
        long months = 12L / bond.getFrequency();
        List<LocalDate> reverse = new ArrayList<>();
        LocalDate date = bond.getMaturityDate();
        while (date.isAfter(bond.getSettlementDate())) {
            reverse.add(date);
            date = date.minusMonths(months);
        }
        Collections.reverse(reverse);
        if (reverse.isEmpty()) {
            throw new IllegalArgumentException("No future coupon dates found.");
        }
        return reverse;
    }
}
