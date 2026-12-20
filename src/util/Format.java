package util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import model.Transaction;

/** Turns numbers and dates into the text shown on screen, in the PDF and in receipts. */
public final class Format {

    private static final DateTimeFormatter SHORT_DATE = DateTimeFormatter.ofPattern("dd MMM", Locale.ENGLISH);
    private static final DateTimeFormatter SHORT_DATE_YEAR = DateTimeFormatter.ofPattern("dd MMM yy", Locale.ENGLISH);
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale.ENGLISH);

    private Format() {
    }

    /** 1234.5 -> "1,234.50" */
    public static String money(BigDecimal value) {
        return new DecimalFormat("#,##0.00").format(value);
    }

    /** 65000.00 -> "65,000", 1240.50 -> "1,240.50" (used in the table rows). */
    public static String compactMoney(BigDecimal value) {
        boolean wholeNumber = value.stripTrailingZeros().scale() <= 0;
        return new DecimalFormat(wholeNumber ? "#,##0" : "#,##0.00").format(value);
    }

    /** "+65,000" for money in, "-5,000" for money out. */
    public static String signedAmount(Transaction t) {
        return (t.isCredit() ? "+" : "-") + compactMoney(t.getAmount());
    }

    /** "04 Dec" for this year, "04 Dec 25" for other years. */
    public static String rowDate(LocalDateTime date) {
        return date.format(date.getYear() == LocalDate.now().getYear() ? SHORT_DATE : SHORT_DATE_YEAR);
    }

    public static String date(LocalDate date) { return date.format(DATE); }

    public static String dateTime(LocalDateTime date) { return date.format(DATE_TIME); }

    /** "COMPLETED" -> "Completed" */
    public static String capitalize(String text) {
        return text.isEmpty() ? text : text.charAt(0) + text.substring(1).toLowerCase(Locale.ENGLISH);
    }
}
