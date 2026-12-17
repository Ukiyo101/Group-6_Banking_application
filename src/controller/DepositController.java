
package controller;

import dao.DepositDao;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Date;
import java.time.LocalDate;
import model.DepositData;

public class DepositController {

    private final DepositDao depositDao;
    private String errorMessage;
    private String lastMaturityAmount;

    public DepositController() {
        depositDao = new DepositDao();
    }

    public String calculateMaturity(
            String amountText,
            String rateText,
            String tenureText) {

        try {
            BigDecimal amount = new BigDecimal(amountText.trim());
            BigDecimal rate = new BigDecimal(rateText.trim());
            int months = Integer.parseInt(tenureText.trim());

            validateDeposit(amount, rate, months);

            BigDecimal interest = amount
                    .multiply(rate)
                    .multiply(BigDecimal.valueOf(months))
                    .divide(new BigDecimal("1200"), 2,
                            RoundingMode.HALF_UP);

            BigDecimal maturity = amount.add(interest)
                    .setScale(2, RoundingMode.HALF_UP);

            errorMessage = null;
            return maturity.toPlainString();

        } catch (NumberFormatException e) {
            errorMessage = "Enter valid numbers for amount, interest and tenure.";
            return null;
        } catch (Exception e) {
            errorMessage = e.getMessage();
            return null;
        }
    }

    public boolean createDeposit(
            int accountId,
            String depositType,
            String amountText,
            String rateText,
            String tenureText) {

        try {
            if (accountId <= 0) {
                throw new IllegalArgumentException("Invalid account.");
            }

            if (!"FIXED".equals(depositType)
                    && !"RECURRING".equals(depositType)) {
                throw new IllegalArgumentException(
                        "Select a valid deposit type."
                );
            }

            BigDecimal amount = new BigDecimal(amountText.trim());
            BigDecimal rate = new BigDecimal(rateText.trim());
            int months = Integer.parseInt(tenureText.trim());

            validateDeposit(amount, rate, months);

            BigDecimal interest = amount
                    .multiply(rate)
                    .multiply(BigDecimal.valueOf(months))
                    .divide(new BigDecimal("1200"), 2,
                            RoundingMode.HALF_UP);

            BigDecimal maturity = amount.add(interest)
                    .setScale(2, RoundingMode.HALF_UP);

            LocalDate maturityDate = LocalDate.now().plusMonths(months);

            String depositNumber = "DEP"
                    + System.currentTimeMillis();

            DepositData deposit = new DepositData(
                    accountId,
                    depositNumber,
                    depositType,
                    amount,
                    rate,
                    months,
                    maturity,
                    Date.valueOf(maturityDate)
            );

            if (!depositDao.createDeposit(deposit)) {
                throw new IllegalStateException(
                        "Deposit could not be created. Check your balance and database."
                );
            }

            lastMaturityAmount = maturity.toPlainString();
            errorMessage = null;
            return true;

        } catch (NumberFormatException e) {
            errorMessage = "Enter valid numbers for amount, rate and tenure.";
            return false;
        } catch (Exception e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    private void validateDeposit(
            BigDecimal amount,
            BigDecimal rate,
            int months) {

        if (amount.compareTo(BigDecimal.ZERO) <= 0
                || amount.compareTo(new BigDecimal("10000000")) > 0) {
            throw new IllegalArgumentException(
                    "Deposit amount must be between NPR 0 and NPR 10,000,000."
            );
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Deposit amount can have a maximum of two decimal places."
            );
        }

        if (rate.compareTo(BigDecimal.ZERO) < 0
                || rate.compareTo(new BigDecimal("30")) > 0) {
            throw new IllegalArgumentException(
                    "Interest rate must be between 0 and 30 percent."
            );
        }

        if (months < 1 || months > 120) {
            throw new IllegalArgumentException(
                    "Tenure must be between 1 and 120 months."
            );
        }
    }

    public BigDecimal getAccountBalance(int accountId) {
        return depositDao.getAccountBalance(accountId);
    }

    public String getLastMaturityAmount() {
        return lastMaturityAmount == null ? "0.00" : lastMaturityAmount;
    }

    public String getErrorMessage() {
        return errorMessage == null
                ? "An unexpected deposit error occurred."
                : errorMessage;
    }
}
