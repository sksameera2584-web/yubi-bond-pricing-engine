# Problem 1 – High-Precision Bond Pricing Engine

**Candidate Name:** Shaik Sameera Begum  
**Institution \& Roll Identifier:** Vellore Institute of Technology, Amaravati | 23BCE20126  
**GitHub Repository Link:** https://github.com/sksameera2584-web/yubi-bond-pricing-engine  
**Target Commit Hash:** TO\_BE\_FILLED\_AFTER\_FINAL\_PUSH

## 1\. Problem Definition

The task is to calculate the theoretical value of a fixed-rate bond from its face value, coupon rate, market yield, coupon frequency, settlement date, and maturity date. Future coupon and principal cash flows must be discounted to settlement. The prototype also reports accrued interest and clean and dirty prices.

## 2\. Solution Approach with Use Case

A user enters bond terms through a command-line interface. The application validates the inputs, generates coupon dates, calculates each future cash flow, discounts the cash flows, and displays accrued interest and bond prices. Annual and semiannual coupon frequencies are supported.

The command-line interface was selected over a web application to keep the prototype small, easy to run, and focused on pricing correctness.

## 3\. User Interface Design

The interface is a guided command-line prompt. It requests the face value, coupon rate, annual yield, frequency, settlement date, and maturity date, then prints the accrued interest, dirty price, and clean price.

## 4\. System Architecture \& Technical Approach

The implementation separates the bond input model (`Bond`), pricing calculations (`BondPricer`), and user interaction (`Main`). Coupon dates are generated backwards from maturity in regular six- or twelve-month intervals. For each future coupon date, the coupon amount is face value multiplied by the annual coupon rate divided by frequency. Principal is added to the final maturity cash flow.

The present value is calculated as the sum of each future cash flow divided by `(1 + yield/frequency)` raised to its fractional coupon-period exponent. The fraction is based on actual days from settlement to the next coupon divided by actual days in that coupon period. Accrued interest uses the same elapsed-day fraction. Clean price equals dirty price minus accrued interest.

## 5\. Invariants, Concurrency \& Edge Conditions

The application rejects non-positive face value, negative coupon rate, unsupported frequency, settlement on or after maturity, and yields that make the discount base non-positive. It tests par-price behaviour, premium/discount direction, accrued interest, and invalid inputs. The current command-line prototype processes one valuation at a time and does not claim concurrent-call guarantees.

## 6\. Empirical Benchmarks \& Performance Metrics

No performance figures are claimed before measurement. The supplied test suite checks numerical behaviour using a tolerance. The sample execution and test output should be recorded with the actual local JDK version and machine details before final submission.

## 7\. Trade-Off Analysis \& Scalability Limits

The prototype prioritizes transparent calculations and zero third-party dependencies over broad convention coverage. At ten times the workload, the main limitation would be one-at-a-time command-line processing. A service version could expose a stateless pricing API, process independent valuations concurrently, cache immutable reference data, and add load tests. Production use would also require explicit calendars, business-day adjustments, irregular coupon schedules, additional day-count conventions, and independent financial validation.

## 8\. AI Assistance Audit Log

AI assistance was used to help plan the project structure, explain the pricing formula, and draft documentation and test ideas. All generated code and calculations must be reviewed and tested by the candidate. During validation, check that coupon-period fractions use the actual number of days in the specific coupon period rather than assuming every period has a fixed number of days; the implementation uses the actual period length for this reason. Any additional AI-generated defect discovered during testing should be recorded here with the failing test, diagnosis, and correction. The candidate should not claim a defect was observed unless it was actually reproduced.

