
package model;

import java.time.LocalDateTime;

public class PasswordResetData {

    private int resetId;
    private String email;
    private String codeHash;
    private LocalDateTime expiresAt;
    private int attempts;
    private boolean used;

    public PasswordResetData(String email, String codeHash,
            LocalDateTime expiresAt) {

        this.email = email;
        this.codeHash = codeHash;
        this.expiresAt = expiresAt;
        this.attempts = 0;
        this.used = false;
    }

    public int getResetId() {
        return resetId;
    }

    public void setResetId(int resetId) {
        this.resetId = resetId;
    }

    public String getEmail() {
        return email;
    }

    public String getCodeHash() {
        return codeHash;
    }

    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }

    public int getAttempts() {
        return attempts;
    }

    public void setAttempts(int attempts) {
        this.attempts = attempts;
    }

    public boolean isUsed() {
        return used;
    }

    public void setUsed(boolean used) {
        this.used = used;
    }
}
