
package controller;

import dao.DepositDao;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDate;
import model.DepositData;

public class DepositController {

    private final DepositDao depositDao = new DepositDao();

    private String errorMessage = "";

    public boolean createDeposit(int accountId,
            String depositType,
            String amountText,
            String interestRateText,
            String tenureText) {

        errorMessage = "";

        if (accountId <= 0) {
            errorMessage = "Invalid bank account.";
            return false;
        }

        if (depositType == null
                || !(depositType.equalsIgnoreCase("FIXED")
                || depositType.equalsIgnoreCase("RECURRING"))) {
            errorMessage = "Select Fixed or Recurring Deposit.";
            return false;
        }

        BigDecimal amount;
        BigDecimal interestRate;
        int tenure;

        try {
            amount = new BigDecimal(amountText.trim());
            interestRate = new BigDecimal(interestRateText.trim());
            tenure = Integer.parseInt(tenureText.trim());
        } catch (Exception e) {
            errorMessage = "Enter valid amount, interest rate and tenure.";
            return false;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0
                || amount.scale() > 2) {
            errorMessage = "Enter a valid positive deposit amount.";
            return false;
        }

        if (interestRate.compareTo(BigDecimal.ZERO) < 0
                || interestRate.compareTo(new BigDecimal("30")) > 0
                || interestRate.scale() > 2) {
            errorMessage = "Interest rate must be between 0 and 30%.";
            return false;
        }

        if (tenure < 1 || tenure > 120) {
            errorMessage = "Tenure must be between 1 and 120 months.";
            return false;
        }

        if (amount.compareTo(new BigDecimal("10000000")) > 0) {
            errorMessage = "Deposit amount is too high.";
            return false;
        }

        // Estimated simple interest calculation.
        BigDecimal interest = amount
                .multiply(interestRate)
                .multiply(BigDecimal.valueOf(tenure))
                .divide(new BigDecimal("1200"), 2,
                        RoundingMode.HALF_UP);

        BigDecimal maturityAmount = amount.add(interest)
                .setScale(2, RoundingMode.HALF_UP);

        String depositNumber = "DEP"
                + System.currentTimeMillis();

        Date maturityDate = Date.valueOf(
                LocalDate.now().plusMonths(tenure));

        DepositData deposit = new DepositData(
                accountId,
                depositNumber,
                depositType.toUpperCase(),
                amount,
                interestRate,
                tenure,
                maturityAmount,
                maturityDate
        );

        boolean success = depositDao.createDeposit(deposit);

        if (!success) {
            errorMessage = "Deposit creation failed. Check your balance or database connection.";
        }

        return success;
    }

    public BigDecimal getAccountBalance(int accountId) {
        return depositDao.getAccountBalance(accountId);
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
