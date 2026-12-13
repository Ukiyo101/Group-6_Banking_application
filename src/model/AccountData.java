
package model;

import java.math.BigDecimal;

public class AccountData {

    private int accountId;
    private int userId;
    private String accountNumber;
    private String accountType;
    private BigDecimal balance;

    public AccountData(int userId, String accountNumber,
                       String accountType, BigDecimal balance) {
        this.userId = userId;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = balance;
    }

    public int getAccountId() {
        return accountId;
    }

    public int getUserId() {
        return userId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountType() {
        return accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}
