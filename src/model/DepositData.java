
package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DepositData {

    private int depositId;
    private int accountId;
    private String depositNumber;
    private String depositType;
    private BigDecimal amount;
    private BigDecimal interestRate;
    private int tenureMonths;
    private BigDecimal maturityAmount;
    private String status;
    private LocalDate maturityDate;

    public DepositData(int accountId, String depositNumber,
            String depositType, BigDecimal amount,
            BigDecimal interestRate, int tenureMonths,
            BigDecimal maturityAmount, LocalDate maturityDate) {

        this.accountId = accountId;
        this.depositNumber = depositNumber;
        this.depositType = depositType;
        this.amount = amount;
        this.interestRate = interestRate;
        this.tenureMonths = tenureMonths;
        this.maturityAmount = maturityAmount;
        this.maturityDate = maturityDate;
        this.status = "ACTIVE";
    }

    public int getDepositId() {
        return depositId;
    }

    public void setDepositId(int depositId) {
        this.depositId = depositId;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getDepositNumber() {
        return depositNumber;
    }

    public String getDepositType() {
        return depositType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public int getTenureMonths() {
        return tenureMonths;
    }

    public BigDecimal getMaturityAmount() {
        return maturityAmount;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getMaturityDate() {
        return maturityDate;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
