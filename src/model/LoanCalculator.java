package model;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Loan rules and EMI maths. No Swing and no SQL in here.
 * To change an interest rate or the loan limit, change it in this file only.
 */
public final class LoanCalculator {

    /** The most a customer can have in pending + active loans. */
    public static final BigDecimal LOAN_LIMIT = new BigDecimal("500000");

    private static final MathContext MC = MathContext.DECIMAL64;
    private static final BigDecimal TWELVE_HUNDRED = new BigDecimal("1200");

    private LoanCalculator() {
    }

    /** One row of the repayment schedule. */
    public static class Installment {
        public final int number;
        public final BigDecimal emi;
        public final BigDecimal principal;
        public final BigDecimal interest;
        public final BigDecimal balance;     // what is still owed after this installment

        Installment(int number, BigDecimal emi, BigDecimal principal, BigDecimal interest, BigDecimal balance) {
            this.number = number;
            this.emi = emi;
            this.principal = principal;
            this.interest = interest;
            this.balance = balance;
        }
    }

    /** Interest rate (% per year) for each loan type in the drop-down. */
    public static BigDecimal rateFor(String loanType) {
        switch (loanType) {
            case "Home & Housing Loans":
                return new BigDecimal("9.5");
            case "Auto / Vehicle Loans":
                return new BigDecimal("10.5");
            case "Education Loans":
                return new BigDecimal("8.5");
            default:                                   // Personal Loans
                return new BigDecimal("11.5");
        }
    }

    /** Turns the tenure drop-down text into months: "1 month", "3 months", "6 months", "1 year". */
    public static int monthsFor(String tenure) {
        switch (tenure) {
            case "3 months":
                return 3;
            case "6 months":
                return 6;
            case "1 year":
                return 12;
            default:                                   // 1 month
                return 1;
        }
    }

    /** Monthly installment, rounded to paisa: P * r * (1+r)^n / ((1+r)^n - 1), r = rate / 12 / 100. */
    public static BigDecimal emi(BigDecimal amount, BigDecimal yearlyRate, int months) {
        BigDecimal r = yearlyRate.divide(TWELVE_HUNDRED, MC);
        BigDecimal growth = BigDecimal.ONE.add(r).pow(months, MC);
        BigDecimal emi = amount.multiply(r).multiply(growth).divide(growth.subtract(BigDecimal.ONE), MC);
        return emi.setScale(2, RoundingMode.HALF_UP);
    }

    /** Month-by-month schedule. The last row is adjusted so the balance ends at exactly 0. */
    public static List<Installment> schedule(BigDecimal amount, BigDecimal yearlyRate, int months) {
        BigDecimal emi = emi(amount, yearlyRate, months);
        BigDecimal monthlyRate = yearlyRate.divide(TWELVE_HUNDRED, MC);
        BigDecimal balance = amount;
        List<Installment> rows = new ArrayList<>();
        for (int i = 1; i <= months; i++) {
            BigDecimal interest = balance.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
            BigDecimal principal = (i == months) ? balance : emi.subtract(interest);
            balance = balance.subtract(principal);
            rows.add(new Installment(i, principal.add(interest), principal, interest, balance));
        }
        return rows;
    }

    /** Everything the customer pays back (sum of all installments). */
    public static BigDecimal totalPayable(List<Installment> schedule) {
        BigDecimal total = BigDecimal.ZERO;
        for (Installment row : schedule) {
            total = total.add(row.emi);
        }
        return total;
    }
}
