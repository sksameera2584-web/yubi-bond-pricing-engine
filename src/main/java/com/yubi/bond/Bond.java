package com.yubi.bond;

import java.time.LocalDate;

/** Immutable input terms for a regular fixed-rate bond. */
public final class Bond {
    private final double faceValue;
    private final double annualCouponRate;
    private final double annualYield;
    private final int frequency;
    private final LocalDate settlementDate;
    private final LocalDate maturityDate;

    public Bond(double faceValue, double annualCouponRate, double annualYield,
                int frequency, LocalDate settlementDate, LocalDate maturityDate) {
        if (!Double.isFinite(faceValue) || faceValue <= 0) {
            throw new IllegalArgumentException("Face value must be a positive finite number.");
        }
        if (!Double.isFinite(annualCouponRate) || annualCouponRate < 0) {
            throw new IllegalArgumentException("Coupon rate must be a non-negative finite number.");
        }
        if (!Double.isFinite(annualYield)) {
            throw new IllegalArgumentException("Yield must be finite.");
        }
        if (frequency != 1 && frequency != 2) {
            throw new IllegalArgumentException("Frequency must be 1 (annual) or 2 (semiannual).");
        }
        if (settlementDate == null || maturityDate == null
                || !settlementDate.isBefore(maturityDate)) {
            throw new IllegalArgumentException("Settlement date must be before maturity date.");
        }
        if (1.0 + annualYield / frequency <= 0.0) {
            throw new IllegalArgumentException("Yield produces a non-positive discount base.");
        }
        this.faceValue = faceValue;
        this.annualCouponRate = annualCouponRate;
        this.annualYield = annualYield;
        this.frequency = frequency;
        this.settlementDate = settlementDate;
        this.maturityDate = maturityDate;
    }

    public double getFaceValue() { return faceValue; }
    public double getAnnualCouponRate() { return annualCouponRate; }
    public double getAnnualYield() { return annualYield; }
    public int getFrequency() { return frequency; }
    public LocalDate getSettlementDate() { return settlementDate; }
    public LocalDate getMaturityDate() { return maturityDate; }
}
