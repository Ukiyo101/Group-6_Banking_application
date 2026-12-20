package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * One line of a mini statement (one row of the transactions table).
 * Type: CREDIT (money in) or DEBIT (money out). The amount is always positive.
 * Status: COMPLETED, PENDING or FAILED.
 */
public class Transaction {

    private long transactionId;
    private int userId;
    private LocalDateTime transactionDate;
    private String description;
    private String referenceNo;
    private String transactionType;
    private BigDecimal amount;
    private BigDecimal fee;
    private String status;
    private BigDecimal balanceAfter;     // account balance right after this transaction

    public Transaction() {
    }

    public boolean isCredit() { return "CREDIT".equals(transactionType); }
    public boolean isCompleted() { return "COMPLETED".equals(status); }

    public long getTransactionId() { return transactionId; }
    public void setTransactionId(long transactionId) { this.transactionId = transactionId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public LocalDateTime getTransactionDate() { return transactionDate; }
    public void setTransactionDate(LocalDateTime transactionDate) { this.transactionDate = transactionDate; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getReferenceNo() { return referenceNo; }
    public void setReferenceNo(String referenceNo) { this.referenceNo = referenceNo; }

    public String getTransactionType() { return transactionType; }
    public void setTransactionType(String transactionType) { this.transactionType = transactionType; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal fee) { this.fee = fee; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public void setBalanceAfter(BigDecimal balanceAfter) { this.balanceAfter = balanceAfter; }
}
