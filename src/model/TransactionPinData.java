package model;

public class TransactionPinData {

    private int accountId;
    private String newPin;
    private int pinLimit;
    private boolean qrPinRequired;
    private boolean biometricEnabled;

    public TransactionPinData(int accountId, String newPin,
            int pinLimit, boolean qrPinRequired,
            boolean biometricEnabled) {

        this.accountId = accountId;
        this.newPin = newPin;
        this.pinLimit = pinLimit;
        this.qrPinRequired = qrPinRequired;
        this.biometricEnabled = biometricEnabled;
    }

    public int getAccountId() {
        return accountId;
    }

    public String getNewPin() {
        return newPin;
    }

    public int getPinLimit() {
        return pinLimit;
    }

    public boolean isQrPinRequired() {
        return qrPinRequired;
    }

    public boolean isBiometricEnabled() {
        return biometricEnabled;
    }

    public boolean isValid() {

        return accountId > 0
                && newPin != null
                && newPin.matches("\\d{4}")
                && pinLimit >= 1000
                && pinLimit <= 100000;
    }
}