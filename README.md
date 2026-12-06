# Yubi Bond Pricing Engine – Java prototype

A deterministic command-line prototype for fixed-rate bond valuation. It generates regular coupon cash flows, discounts them to settlement, and reports accrued interest, dirty price, and clean price.

## Implemented scope and assumptions

- Fixed-rate bonds with annual or semiannual coupons.
- Regular coupon periods generated backwards from maturity.
- Actual/Actual coupon-period fraction: actual elapsed days divided by actual days in the coupon period.
- Nominal annual yield compounded at the coupon frequency.
- Input validation and deterministic calculations using the Java standard library.
- No external dependencies; JDK 17 or later is required.

**Important limitations:** this prototype does not yet implement live market-data ingestion, irregular/stub coupon schedules, business-day calendars, multiple day-count conventions, floating-rate terms, or a calibrated price-elasticity-of-demand model. It is not a production pricing platform. These limitations should be considered during evaluation.

## Run in one command

Windows Command Prompt:

```bat
run.bat
```

macOS/Linux:

```bash
chmod +x run.sh && ./run.sh
```

The command compiles the Java sources and runs a sample valuation. For interactive input, compile and run `java -cp out com.yubi.bond.Main`.

## Run automated tests

Windows: `test.bat`

macOS/Linux: `chmod +x test.sh && ./test.sh`

The tests verify par pricing on a coupon date, yield/price direction, accrued-interest calculation, clean/dirty price relationship, zero-coupon behaviour, and invalid inputs. The suite uses explicit numerical assertions; it is not a substitute for independent market-pricing validation.

## Docker

```bash
docker build -t yubi-bond-pricing .
docker run --rm yubi-bond-pricing
```

## Layout

```text
README.md
SUBMISSION.md
Dockerfile
run.bat / run.sh
test.bat / test.sh
src/main/java/com/yubi/bond/{Bond.java,BondPricer.java,Main.java}
tests/com/yubi/bond/BondPricerTest.java
```
