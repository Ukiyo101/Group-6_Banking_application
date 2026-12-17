
package model;

import java.math.BigDecimal;

public class BillPayment {

    private int paymentId;
    private int accountId;
    private String serviceType;
    private String provider;
    private String consumerNumber;
    private BigDecimal amount;
    private String paymentStatus;

    public BillPayment(int accountId, String serviceType,
            String provider, String consumerNumber, BigDecimal amount) {

        this.accountId = accountId;
        this.serviceType = serviceType;
        this.provider = provider;
        this.consumerNumber = consumerNumber;
        this.amount = amount;
        this.paymentStatus = "SUCCESS";
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getServiceType() {
        return serviceType;
    }

    public String getProvider() {
        return provider;
    }

    public String getConsumerNumber() {
        return consumerNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }
}
