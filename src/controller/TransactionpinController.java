
package controller;

import dao.TransactionPinDao;
import model.TransactionPinData;
import view.transactionpin;

import javax.swing.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.lang.reflect.Field;

public class TransactionPinController {

    private final transactionpin view;
    private final TransactionPinDao dao;
    private final int accountId;

    private String newPin = "";
    private String confirmPin = "";

    private boolean qrPinRequired = true;
    private boolean biometricEnabled = false;

    private boolean saving = false;

    public TransactionPinController(
            transactionpin view, int accountId) {

        if (view == null || accountId <= 0) {
            throw new IllegalArgumentException(
                    "Valid view and account ID are required."
            );
        }

        this.view = view;
        this.accountId = accountId;
        this.dao = new TransactionPinDao();

        if (!dao.createTable()) {
            JOptionPane.showMessageDialog(
                    view,
                    "Unable to initialize Transaction PIN database."
            );
            return;
        }

        initializePage();
    }

    private <T> T getComponent(String name, Class<T> type) {

        try {
            Field field = view.getClass().getDeclaredField(name);
            field.setAccessible(true);

            return type.cast(field.get(view));

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to access UI component: " + name, e
            );
        }
    }

    private void initializePage() {

        initializePinFields();
        initializeKeypad();
        initializeSlider();
        initializeSecurityOptions();
        initializeSaveButton();
        initializeForgotPin();
        initializeVerification();

        loadExistingSettings();

        view.setLocationRelativeTo(null);
    }

    private void initializePinFields() {

        String[] fields = {
            "newpin1", "newpin2", "newpin3", "newpin4",
            "confirmpin1", "confirmpin2",
            "confirmpin3", "confirmpin4"
        };

        for (String name : fields) {

            JTextField field =
                    getComponent(name, JTextField.class);

            field.setEditable(false);
            field.setFocusable(false);
            field.setHorizontalAlignment(
                    JTextField.CENTER
            );
        }
    }

    private void initializeKeypad() {

        String[] buttonNames = {
            "pin1", "pin2", "pin3", "pin4", "pin5",
            "pin6", "pin7", "pin8", "pin9", "pin0"
        };

        String[] digits = {
            "1", "2", "3", "4", "5",
            "6", "7", "8", "9", "0"
        };

        for (int i = 0; i < buttonNames.length; i++) {

            JButton button =
                    getComponent(buttonNames[i], JButton.class);

            String digit = digits[i];

            button.addActionListener(e -> addDigit(digit));
        }

        JButton backspace =
                getComponent("arrobutton", JButton.class);

        backspace.addActionListener(e -> removeDigit());
    }

    private void addDigit(String digit) {

        if (saving) {
            return;
        }

        if (newPin.length() < 4) {

            newPin += digit;

            updatePinFields(
                    newPin,
                    "newpin1", "newpin2",
                    "newpin3", "newpin4"
            );

        } else if (confirmPin.length() < 4) {

            confirmPin += digit;

            updatePinFields(
                    confirmPin,
                    "confirmpin1", "confirmpin2",
                    "confirmpin3", "confirmpin4"
            );
        }
    }

    private void removeDigit() {

        if (saving) {
            return;
        }

        if (!confirmPin.isEmpty()) {

            confirmPin =
                    confirmPin.substring(
                            0, confirmPin.length() - 1
                    );

            updatePinFields(
                    confirmPin,
                    "confirmpin1", "confirmpin2",
                    "confirmpin3", "confirmpin4"
            );

        } else if (!newPin.isEmpty()) {

            newPin =
                    newPin.substring(
                            0, newPin.length() - 1
                    );

            updatePinFields(
                    newPin,
                    "newpin1", "newpin2",
                    "newpin3", "newpin4"
            );
        }
    }

    private void updatePinFields(
            String pin, String... fieldNames) {

        for (int i = 0; i < fieldNames.length; i++) {

            JTextField field =
                    getComponent(fieldNames[i], JTextField.class);

            field.setText(
                    i < pin.length() ? "\u2022" : ""
            );
        }
    }

    private void clearPinFields() {

        newPin = "";
        confirmPin = "";

        updatePinFields(
                newPin,
                "newpin1", "newpin2",
                "newpin3", "newpin4"
        );

        updatePinFields(
                confirmPin,
                "confirmpin1", "confirmpin2",
                "confirmpin3", "confirmpin4"
        );
    }

    private void initializeSlider() {

        JSlider slider =
                getComponent("slidebar", JSlider.class);

        slider.setMinimum(1000);
        slider.setMaximum(100000);
        slider.setValue(10000);

        updateAmountLabel();

        slider.addChangeListener(e -> updateAmountLabel());
    }

    private void updateAmountLabel() {

        int amount =
                getComponent("slidebar", JSlider.class).getValue();

        getComponent("rs10000", JLabel.class)
                .setText("Rs. " + String.format("%,d", amount));
    }

    private void initializeSecurityOptions() {

        JLabel qrLabel =
                getComponent(
                        "requirepinforqrpayaments",
                        JLabel.class
                );

        JLabel biometricLabel =
                getComponent(
                        "confirmwithfingerprintorface",
                        JLabel.class
                );

        qrLabel.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );

        biometricLabel.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );

        qrLabel.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                qrPinRequired = !qrPinRequired;
                updateSecurityLabels();

                saveSettings();
            }
        });

        biometricLabel.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                biometricEnabled = !biometricEnabled;
                updateSecurityLabels();

                saveSettings();
            }
        });
    }

    private void updateSecurityLabels() {

        JLabel qrLabel =
                getComponent(
                        "requirepinforqrpayaments",
                        JLabel.class
                );

        JLabel biometricLabel =
                getComponent(
                        "confirmwithfingerprintorface",
                        JLabel.class
                );

        qrLabel.setText(
                "Require PIN for QR payments: "
                + (qrPinRequired ? "ON" : "OFF")
        );

        biometricLabel.setText(
                "Fingerprint/Face preference: "
                + (biometricEnabled ? "ON" : "OFF")
        );
    }

    private void loadExistingSettings() {

        if (dao.hasPin(accountId)) {

            getComponent("slidebar", JSlider.class)
                    .setValue(dao.getPinLimit(accountId));

            qrPinRequired = dao.isQrPinRequired(accountId);

            biometricEnabled =
                    dao.isBiometricEnabled(accountId);

            updateSecurityLabels();
            updateAmountLabel();
        }
    }

    private void initializeSaveButton() {

        JButton saveButton =
                getComponent("savepinbutton", JButton.class);

        saveButton.addActionListener(e -> savePin());
    }

    private void savePin() {

        if (saving) {
            return;
        }

        if (newPin.length() != 4
                || confirmPin.length() != 4) {

            JOptionPane.showMessageDialog(
                    view,
                    "Please enter and confirm your 4-digit PIN."
            );

            return;
        }

        if (!newPin.equals(confirmPin)) {

            JOptionPane.showMessageDialog(
                    view,
                    "New PIN and Confirm PIN do not match."
            );

            confirmPin = "";

            updatePinFields(
                    confirmPin,
                    "confirmpin1", "confirmpin2",
                    "confirmpin3", "confirmpin4"
            );

            return;
        }

        int limit =
                getComponent("slidebar", JSlider.class).getValue();

        TransactionPinData data =
                new TransactionPinData(
                        accountId,
                        newPin,
                        limit,
                        qrPinRequired,
                        biometricEnabled
                );

        if (!data.isValid()) {

            JOptionPane.showMessageDialog(
                    view,
                    "Invalid PIN or security settings."
            );

            return;
        }

        saving = true;

        try {

            if (dao.hasPin(accountId)) {

                JPasswordField passwordField =
                        new JPasswordField();

                int result = JOptionPane.showConfirmDialog(
                        view,
                        new Object[]{
                            "Enter your current transaction PIN:",
                            passwordField
                        },
                        "Confirm PIN Change",
                        JOptionPane.OK_CANCEL_OPTION,
                        JOptionPane.PLAIN_MESSAGE
                );

                if (result != JOptionPane.OK_OPTION) {
                    return;
                }

                char[] currentChars =
                        passwordField.getPassword();

                String currentPin =
                        new String(currentChars);

                java.util.Arrays.fill(currentChars, '\0');

                if (!dao.verifyPin(accountId, currentPin)) {

                    JOptionPane.showMessageDialog(
                            view,
                            "Incorrect current PIN. PIN was not changed."
                    );

                    return;
                }
            }

            boolean success = dao.savePin(data);

            if (success) {

                JOptionPane.showMessageDialog(
                        view,
                        "Transaction PIN saved successfully!"
                );

                clearPinFields();

            } else {

                JOptionPane.showMessageDialog(
                        view,
                        "Unable to save PIN. Please try again."
                );
            }

        } finally {

            saving = false;
        }
    }

    private void saveSettings() {

        if (!dao.hasPin(accountId)) {

            updateSecurityLabels();

            JOptionPane.showMessageDialog(
                    view,
                    "Please create your transaction PIN first. "
                    + "Your security preference will be saved "
                    + "when you save your PIN."
            );

            return;
        }

        int limit =
                getComponent("slidebar", JSlider.class).getValue();

        boolean success = dao.updateSettings(
                accountId,
                limit,
                qrPinRequired,
                biometricEnabled
        );

        if (!success) {

            JOptionPane.showMessageDialog(
                    view,
                    "Unable to update security settings."
            );
        }
    }

    private void initializeVerification() {

        JLabel enterLabel =
                getComponent(
                        "entertransactionpin",
                        JLabel.class
                );

        enterLabel.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );

        enterLabel.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseClicked(MouseEvent e) {

                verifyExistingPin();
            }
        });
    }

    private void verifyExistingPin() {

        if (!dao.hasPin(accountId)) {

            JOptionPane.showMessageDialog(
                    view,
                    "Please create a transaction PIN first."
            );

            return;
        }

        JPasswordField passwordField =
                new JPasswordField();

        int result = JOptionPane.showConfirmDialog(
                view,
                new Object[]{
                    "Enter your 4-digit transaction PIN:",
                    passwordField
                },
                "Verify Transaction PIN",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        char[] enteredChars = passwordField.getPassword();
        String enteredPin = new String(enteredChars);

        java.util.Arrays.fill(enteredChars, '\0');

        if (dao.verifyPin(accountId, enteredPin)) {

            JOptionPane.showMessageDialog(
                    view,
                    "Transaction PIN verified successfully."
            );

        } else {

            JOptionPane.showMessageDialog(
                    view,
                    "Incorrect transaction PIN."
            );
        }
    }

    private void initializeForgotPin() {

        JButton forgotButton =
                getComponent("forgetpinbutton", JButton.class);

        forgotButton.addActionListener(e -> forgotPin());
    }

    private void forgotPin() {

        JOptionPane.showMessageDialog(
                view,
                "For security reasons, a forgotten PIN cannot "
                + "be reset using this button alone.\n\n"
                + "Please contact bank support or use the "
                + "verified PIN recovery process.",
                "Forgot Transaction PIN",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
