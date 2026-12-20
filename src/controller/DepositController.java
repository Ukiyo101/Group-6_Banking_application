
package controller;

import dao.DepositDao;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import model.DepositData;

public class DepositController {

    private final DepositDao depositDao;

    private String errorMessage;
    private String lastMaturityAmount;

    public DepositController() {
        depositDao = new DepositDao();
        errorMessage = "";
        lastMaturityAmount = "0.00";
    }

    public String calculateMaturity(
            String amountText,
            String interestRateText,
            String tenureText) {

        errorMessage = "";

        try {

            BigDecimal amount = new BigDecimal(amountText.trim());

            BigDecimal interestRate =
                    new BigDecimal(interestRateText.trim());

            int months = Integer.parseInt(tenureText.trim());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                errorMessage = "Amount must be greater than zero.";
                return null;
            }

            if (interestRate.compareTo(BigDecimal.ZERO) < 0
                    || interestRate.compareTo(new BigDecimal("100")) > 0) {

                errorMessage = "Interest rate must be between 0 and 100.";
                return null;
            }

            if (months <= 0 || months > 600) {
                errorMessage = "Tenure must be between 1 and 600 months.";
                return null;
            }

            BigDecimal interest = amount
                    .multiply(interestRate)
                    .multiply(BigDecimal.valueOf(months))
                    .divide(
                            new BigDecimal("1200"),
                            2,
                            RoundingMode.HALF_UP
                    );

            BigDecimal maturity = amount.add(interest)
                    .setScale(2, RoundingMode.HALF_UP);

            lastMaturityAmount = maturity.toPlainString();

            return lastMaturityAmount;

        } catch (NumberFormatException e) {

            errorMessage = "Enter valid numeric values.";
            return null;

        } catch (Exception e) {

            errorMessage = "Unable to calculate maturity amount.";
            return null;
        }
    }

    public boolean createDeposit(
            int accountId,
            String depositType,
            String amountText,
            String interestRateText,
            String tenureText) {

        errorMessage = "";

        try {

            if (accountId <= 0) {
                errorMessage = "Invalid account ID.";
                return false;
            }

            if (depositType == null
                    || (!depositType.equalsIgnoreCase("FIXED")
                    && !depositType.equalsIgnoreCase("RECURRING"))) {

                errorMessage = "Please select a valid deposit type.";
                return false;
            }

            String maturityResult = calculateMaturity(
                    amountText,
                    interestRateText,
                    tenureText
            );

            if (maturityResult == null) {
                return false;
            }

            BigDecimal amount = new BigDecimal(amountText.trim());

            BigDecimal interestRate =
                    new BigDecimal(interestRateText.trim());

            int months = Integer.parseInt(tenureText.trim());

            BigDecimal maturityAmount =
                    new BigDecimal(maturityResult);

            BigDecimal balance =
                    depositDao.getAccountBalance(accountId);

            if (balance == null) {
                errorMessage = "Unable to retrieve account balance.";
                return false;
            }

            if (balance.compareTo(amount) < 0) {
                errorMessage = "Insufficient account balance.";
                return false;
            }

            String depositNumber =
                    "DEP" + System.currentTimeMillis();

            LocalDate maturityDate =
                    LocalDate.now().plusMonths(months);

            DepositData deposit = new DepositData(
                    accountId,
                    depositNumber,
                    depositType.toUpperCase(),
                    amount,
                    interestRate,
                    months,
                    maturityAmount,
                    maturityDate
            );

            boolean success = depositDao.createDeposit(deposit);

            if (success) {

                lastMaturityAmount =
                        maturityAmount.toPlainString();

                errorMessage = "";
                return true;

            } else {

                errorMessage =
                        "Deposit creation failed. Check your balance "
                        + "and database connection.";

                return false;
            }

        } catch (NumberFormatException e) {

            errorMessage = "Please enter valid deposit details.";
            return false;

        } catch (Exception e) {

            errorMessage = "Deposit error: " + e.getMessage();
            return false;
        }
    }

    public BigDecimal getAccountBalance(int accountId) {

        try {

            if (accountId <= 0) {
                errorMessage = "Invalid account ID.";
                return null;
            }

            return depositDao.getAccountBalance(accountId);

        } catch (Exception e) {

            errorMessage = "Unable to retrieve account balance.";
            return null;
        }
    }

    public String getLastMaturityAmount() {
        return lastMaturityAmount;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
