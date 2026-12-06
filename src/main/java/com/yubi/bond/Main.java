package com.yubi.bond;

import java.time.LocalDate;
import java.util.Scanner;

public final class Main {
    private Main() { }

    public static void main(String[] args) {
        if (args.length > 0 && "--sample".equals(args[0])) {
            runPricing(new Bond(1000.0, 0.05, 0.06, 2,
                    LocalDate.parse("2026-01-01"), LocalDate.parse("2028-01-01")));
            return;
        }

        try (Scanner scanner = new Scanner(System.in)) {
            try {
                System.out.print("Face value (e.g. 1000): ");
                double face = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("Annual coupon rate (5% = 0.05): ");
                double coupon = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("Annual market yield (6% = 0.06): ");
                double yield = Double.parseDouble(scanner.nextLine().trim());
                System.out.print("Coupon frequency (1=annual, 2=semiannual): ");
                int frequency = Integer.parseInt(scanner.nextLine().trim());
                System.out.print("Settlement date (YYYY-MM-DD): ");
                LocalDate settlement = LocalDate.parse(scanner.nextLine().trim());
                System.out.print("Maturity date (YYYY-MM-DD): ");
                LocalDate maturity = LocalDate.parse(scanner.nextLine().trim());

                runPricing(new Bond(face, coupon, yield, frequency, settlement, maturity));
            } catch (RuntimeException ex) {
                System.err.println("Input/pricing error: " + ex.getMessage());
                System.exit(1);
            }
        }
    }

    private static void runPricing(Bond bond) {
        BondPricer.Result result = BondPricer.price(bond);
        System.out.println("\n--- Bond Valuation ---");
        System.out.printf("Future cash flows: %d%n", result.futureCashFlowCount);
        System.out.printf("Accrued interest: %.6f%n", result.accruedInterest);
        System.out.printf("Dirty price:      %.6f%n", result.dirtyPrice);
        System.out.printf("Clean price:      %.6f%n", result.cleanPrice);
    }
}
