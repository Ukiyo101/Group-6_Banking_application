package model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/** One standing instruction (one row of the standing_instructions table). */
public class StandingInstruction {

    private int instructionId;
    private int userId;
    private String payee;
    private BigDecimal amount;
    private String frequency;          // WEEKLY, MONTHLY or YEARLY
    private LocalDate startDate;
    private LocalDate endDate;         // null = no end date
    private boolean active = true;
    private LocalDateTime createdDate;

    /**
     * The first payment date on or after {@code today}. The first payment is on the start date.
     * Returns null if the end date means there are no more payments.
     */
    public LocalDate nextPaymentDate(LocalDate today) {
        LocalDate next = startDate;
        // Always count from the start date, so 31 Jan -> 28 Feb -> 31 Mar (not 28 Mar)
        for (int n = 1; next.isBefore(today); n++) {
            if (frequency.equals("WEEKLY")) {
                next = startDate.plusWeeks(n);
            } else if (frequency.equals("YEARLY")) {
                next = startDate.plusYears(n);
            } else {
                next = startDate.plusMonths(n);
            }
        }
        if (endDate != null && next.isAfter(endDate)) {
            return null;
        }
        return next;
    }

    public int getInstructionId() { return instructionId; }
    public void setInstructionId(int instructionId) { this.instructionId = instructionId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getPayee() { return payee; }
    public void setPayee(String payee) { this.payee = payee; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public LocalDateTime getCreatedDate() { return createdDate; }
    public void setCreatedDate(LocalDateTime createdDate) { this.createdDate = createdDate; }
}
