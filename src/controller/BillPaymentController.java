
package controller;

import dao.BillPaymentDao;
import java.math.BigDecimal;
import model.BillPaymentData;

public class BillPaymentController {

    private final BillPaymentDao paymentDao = new BillPaymentDao();

    private String errorMessage = "";

    public boolean makePayment(int accountId,
            String serviceType,
            String provider,
            String consumerNumber,
            String amountText) {

        errorMessage = "";

        if (accountId <= 0) {
            errorMessage = "Invalid bank account.";
            return false;
        }

        if (serviceType == null || serviceType.trim().isEmpty()) {
            errorMessage = "Please select a service.";
            return false;
        }

        if (provider == null || provider.trim().isEmpty()) {
            errorMessage = "Please select a provider.";
            return false;
        }

        if (consumerNumber == null
                || consumerNumber.trim().isEmpty()) {
            errorMessage = "Please enter your mobile or consumer number.";
            return false;
        }

        if (!consumerNumber.trim().matches("[0-9]{7,15}")) {
            errorMessage = "Enter a valid number using 7 to 15 digits.";
            return false;
        }

        BigDecimal amount;

        try {
            amount = new BigDecimal(amountText.trim());
        } catch (Exception e) {
            errorMessage = "Please enter a valid payment amount.";
            return false;
        }

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            errorMessage = "Amount must be greater than zero.";
            return false;
        }

        if (amount.scale() > 2) {
            errorMessage = "Amount cannot have more than two decimal places.";
            return false;
        }

        if (amount.compareTo(new BigDecimal("100000")) > 0) {
            errorMessage = "Payment amount cannot exceed NPR 100,000.";
            return false;
        }

        BillPaymentData payment = new BillPaymentData(
                accountId,
                serviceType.trim(),
                provider.trim(),
                consumerNumber.trim(),
                amount
        );

        boolean success = paymentDao.makePayment(payment);

        if (!success) {
            errorMessage = "Payment failed. Check your balance or database connection.";
        }

        return success;
    }

    public BigDecimal getAccountBalance(int accountId) {
        return paymentDao.getAccountBalance(accountId);
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}
