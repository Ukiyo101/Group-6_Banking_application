
package controller;

import dao.BillPaymentDao;
import java.math.BigDecimal;
import model.BillPaymentData;

public class BillPaymentController {

    private final BillPaymentDao billPaymentDao;
    private String errorMessage;

    public BillPaymentController() {
        billPaymentDao = new BillPaymentDao();
    }

    public boolean makePayment(
            int accountId,
            String serviceType,
            String provider,
            String consumerNumber,
            String amountText) {

        try {
            if (accountId <= 0) {
                throw new IllegalArgumentException("Invalid account.");
            }

            if (serviceType == null || serviceType.trim().isEmpty()
                    || provider == null || provider.trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Select a service and provider."
                );
            }

            if (consumerNumber == null
                    || !consumerNumber.trim().matches("\\d{7,15}")) {
                throw new IllegalArgumentException(
                        "Enter a valid mobile or consumer number."
                );
            }

            BigDecimal amount = new BigDecimal(amountText.trim());

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException(
                        "Amount must be greater than zero."
                );
            }

            if (amount.scale() > 2 || amount.compareTo(
                    new BigDecimal("100000")) > 0) {
                throw new IllegalArgumentException(
                        "Maximum payment is NPR 100,000 with two decimal places."
                );
            }

            BillPaymentData payment = new BillPaymentData(
                    accountId,
                    serviceType,
                    provider,
                    consumerNumber.trim(),
                    amount
            );

            boolean result = billPaymentDao.makePayment(payment);

            if (!result) {
                throw new IllegalStateException(
                        "Payment could not be completed. Check your balance and database."
                );
            }

            errorMessage = null;
            return true;

        } catch (NumberFormatException e) {
            errorMessage = "Enter a valid payment amount.";
            return false;
        } catch (Exception e) {
            errorMessage = e.getMessage();
            return false;
        }
    }

    public BigDecimal getAccountBalance(int accountId) {
        return billPaymentDao.getAccountBalance(accountId);
    }

    public String getErrorMessage() {
        return errorMessage == null
                ? "An unexpected payment error occurred."
                : errorMessage;
    }
}
