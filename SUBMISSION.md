# Problem 1 – High-Precision Bond Pricing Engine (scoped prototype)

**Candidate Name:** SHAIK SAMEERA BEGUM 
**Institution & Roll Identifier:** Vellore Institute of Technology, Amaravati | 23BCE20126  
**GitHub Repository Link:** https://github.com/sksameera2584-web/yubi-bond-pricing-engine  
**Target Commit Hash:** UPDATE_AFTER_FINAL_CORRECTION_COMMIT

## 1. Problem Definition

The selected challenge asks for a deterministic bond-pricing engine. This submission is a scoped prototype for regular fixed-rate bonds: it generates coupon and principal cash flows, discounts them to settlement, and reports accrued interest plus clean and dirty prices.

## 2. Solution Approach with use case

A user enters face value, annual coupon rate, annual market yield, coupon frequency, settlement date, and maturity date. The program validates the terms, builds future coupon dates, calculates cash flows, discounts them, and prints the valuation. A command-line interface was chosen to keep the prototype simple and reproducible within the available development time.

## 3. User Interface Design

The interface is a guided command-line prompt. Rates are entered as decimals (5% as `0.05`); dates use `YYYY-MM-DD`.

## 4. System Architecture & Technical Approach

`Bond` stores validated immutable input terms, `BondPricer` performs date and valuation calculations, and `Main` handles user interaction. The periodic coupon is `face value × annual coupon rate / frequency`. The final maturity cash flow includes principal. Dirty price is the sum of future cash flows discounted by `(1 + annual yield / frequency) ^ period fraction`. The period fraction is based on actual days from settlement to payment relative to actual days in the coupon period. Accrued interest is coupon amount multiplied by elapsed days divided by coupon-period days. Clean price equals dirty price minus accrued interest.

## 5. Invariants, Concurrency & Edge Conditions

The model rejects non-positive face value, negative coupon rate, non-finite inputs, unsupported coupon frequency, settlement on/after maturity, and a non-positive discount base. Tests cover par pricing, yield/price direction, accrued interest, clean/dirty price reconciliation, zero-coupon bonds, and invalid inputs. The CLI is single-request and does not claim concurrent throughput guarantees.

## 6. Empirical Benchmarks & Performance Metrics

The automated suite currently contains 11 numerical/validation assertions. It is a correctness check, not a throughput benchmark. No latency or throughput claim is made because a controlled benchmark on the target evaluation environment has not been performed. The application uses the Java standard library and has no third-party runtime dependencies.

## 7. Trade-Off Analysis & Scalability Limits

The prototype prioritizes a small, inspectable implementation and reproducible build over broad convention coverage. At 10× workload, the single-request CLI and repeated date/cash-flow generation would be the first architectural limits. A next iteration would expose a stateless pricing API, add batch processing and concurrency tests, cache immutable schedules where appropriate, and benchmark throughput. Production coverage also requires market-data integration, irregular coupon/stub periods, business-day calendars, multiple day-count conventions, and a properly specified price-elasticity-of-demand model. Those items are not implemented in this prototype.

## 8. AI Assistance Audit Log

ChatGPT was used to help plan the project, explain formulas, draft code, and propose tests. During review, an AI-generated version incorrectly selected the *following* coupon date as the previous coupon date when calculating accrued interest. This produced an incorrect elapsed-day interval. The defect was diagnosed by tracing the dates for a semiannual bond settling on 2025-04-01 with a 2025-07-01 next coupon. The code was corrected to derive the previous coupon as one coupon interval before the next coupon, and a regression assertion was added. The corrected suite was compiled and all 11 assertions passed in the development environment. The candidate should independently run the tests and be prepared to explain this defect and correction.
