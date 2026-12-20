package util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import model.Transaction;
import model.UserData;

/**
 * Writes a mini statement as a PDF file. It needs no extra library: the PDF is written by hand
 * using the built-in Helvetica font (so only English letters, digits and common symbols print;
 * any other character is shown as "?").
 */
public final class StatementPdf {

    private static final double PAGE_W = 595, PAGE_H = 842, MARGIN = 40;
    private static final double ROW_H = 17;
    private static final double[] BLUE = {29 / 255.0, 78 / 255.0, 216 / 255.0};
    private static final double[] GRAY = {91 / 255.0, 103 / 255.0, 132 / 255.0};
    private static final double[] LIGHT = {234 / 255.0, 240 / 255.0, 254 / 255.0};
    private static final double[] LINE = {226 / 255.0, 232 / 255.0, 240 / 255.0};
    private static final double[] BLACK = {0, 0, 0};
    private static final double[] WHITE = {1, 1, 1};
    private static final double[] GREEN = {22 / 255.0, 163 / 255.0, 74 / 255.0};
    private static final double[] RED = {220 / 255.0, 38 / 255.0, 38 / 255.0};
    private static final double[] AMBER = {217 / 255.0, 119 / 255.0, 6 / 255.0};

    // Column left edges (from the left margin) and widths. Amount and Balance are right-aligned.
    private static final double[] COL_X = {0, 62, 205, 285, 328, 385, 450};
    private static final double[] COL_W = {62, 143, 80, 43, 57, 65, 65};
    private static final String[] COL_NAMES = {"Date", "Description", "Reference", "Type", "Status", "Amount", "Balance"};

    // Helvetica character widths (1000 units per em) for characters 32..126, from Adobe's font metrics
    private static final int[] REGULAR = {278, 278, 355, 556, 556, 889, 667, 221, 333, 333, 389, 584, 278, 333, 278, 278,
        556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 278, 278, 584, 584, 584, 556, 1015, 667, 667, 722, 722, 667,
        611, 778, 722, 278, 500, 667, 556, 833, 722, 778, 667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 278,
        278, 278, 469, 556, 222, 556, 556, 500, 556, 556, 278, 556, 556, 222, 222, 500, 222, 833, 556, 556, 556, 556,
        333, 500, 278, 556, 500, 722, 500, 500, 500, 334, 260, 334, 584};
    private static final int[] BOLD = {278, 333, 474, 556, 556, 889, 722, 278, 333, 333, 389, 584, 278, 333, 278, 278,
        556, 556, 556, 556, 556, 556, 556, 556, 556, 556, 333, 333, 584, 584, 584, 611, 975, 722, 722, 722, 722, 667,
        611, 778, 722, 278, 556, 722, 611, 833, 722, 778, 667, 778, 722, 667, 611, 722, 667, 944, 667, 667, 611, 333,
        278, 333, 584, 556, 278, 556, 611, 556, 611, 556, 333, 611, 611, 278, 278, 556, 278, 889, 611, 611, 611, 611,
        389, 556, 333, 611, 556, 778, 556, 556, 500, 389, 280, 389, 584};

    private StatementPdf() {
    }

    /** Creates the PDF file with the customer details, the period and the given transactions. */
    public static void write(File file, UserData user, String period, List<Transaction> transactions,
            LocalDateTime generated) throws IOException {
        List<StringBuilder> pages = new ArrayList<>();
        layout(pages, user, period, transactions, generated);
        Files.write(file.toPath(), build(pages, user, generated));
    }

    // ------------------------------------------------------------------
    // Page layout
    // ------------------------------------------------------------------

    private static void layout(List<StringBuilder> pages, UserData user, String period,
            List<Transaction> transactions, LocalDateTime generated) {
        double firstTableTop = 330;          // y (from the top) where the table header sits on page 1
        double otherTableTop = 70;           // ... and on the following pages
        double bottom = PAGE_H - 55;         // rows must end above this
        int firstRows = (int) ((bottom - firstTableTop - ROW_H) / ROW_H);
        int otherRows = (int) ((bottom - otherTableTop - ROW_H) / ROW_H);
        int pageCount = 1;
        if (transactions.size() > firstRows) {
            pageCount += (int) Math.ceil((transactions.size() - firstRows) / (double) otherRows);
        }

        int next = 0;
        for (int p = 1; p <= pageCount; p++) {
            StringBuilder page = new StringBuilder();
            pages.add(page);
            double tableTop;
            int rows;
            if (p == 1) {
                header(page);
                customerBlock(page, user, period, transactions, generated);
                tableTop = firstTableTop;
                rows = firstRows;
            } else {
                text(page, MARGIN, 45, true, 11, BLUE, "Mini Statement (continued)");
                tableTop = otherTableTop;
                rows = otherRows;
            }
            tableHeader(page, tableTop);
            double y = tableTop + ROW_H;
            for (int i = 0; i < rows && next < transactions.size(); i++, next++) {
                row(page, y, transactions.get(next));
                y += ROW_H;
            }
            if (transactions.isEmpty()) {
                text(page, MARGIN + 4, y + 12, false, 9, GRAY, "No transactions in this period.");
            }
            text(page, MARGIN, PAGE_H - 30, false, 7.5, GRAY,
                    "Computer-generated statement - Unity Banking - " + generated.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")));
            String pageText = "Page " + p + " of " + pageCount;
            text(page, PAGE_W - MARGIN - width(pageText, false, 7.5), PAGE_H - 30, false, 7.5, GRAY, pageText);
        }
    }

    private static void header(StringBuilder page) {
        rect(page, 0, 0, PAGE_W, 70, BLUE);
        text(page, MARGIN, 44, true, 22, WHITE, "Unity");
        String title = "Mini Statement";
        text(page, PAGE_W - MARGIN - width(title, true, 16), 42, true, 16, WHITE, title);
    }

    private static void customerBlock(StringBuilder page, UserData user, String period,
            List<Transaction> transactions, LocalDateTime generated) {
        double y = 100;
        text(page, MARGIN, y, true, 11, BLUE, "Customer information");
        y += 8;
        line(page, MARGIN, y, PAGE_W - MARGIN, y, LINE);
        String[][] info = {
            {"Customer name", user.getFullName()},
            {"Email", user.getEmail()},
            {"Phone", user.getPhoneNumber()},
            {"Address", user.getAddress()},
            {"ID type", user.getIdType()},
        };
        y += 16;
        for (String[] pair : info) {
            text(page, MARGIN, y, false, 9, GRAY, pair[0]);
            text(page, MARGIN + 95, y, true, 9, BLACK, fit(pair[1], true, 9, PAGE_W - 2 * MARGIN - 95));
            y += 15;
        }

        y += 10;
        text(page, MARGIN, y, true, 11, BLUE, "Statement details");
        y += 8;
        line(page, MARGIN, y, PAGE_W - MARGIN, y, LINE);
        y += 16;
        text(page, MARGIN, y, false, 9, GRAY, "Statement period");
        text(page, MARGIN + 95, y, true, 9, BLACK, fit(period, true, 9, PAGE_W - 2 * MARGIN - 95));
        y += 15;
        text(page, MARGIN, y, false, 9, GRAY, "Generated on");
        text(page, MARGIN + 95, y, true, 9, BLACK, generated.format(DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm")));
        y += 15;
        text(page, MARGIN, y, false, 9, GRAY, "Transactions");
        text(page, MARGIN + 95, y, true, 9, BLACK, String.valueOf(transactions.size()));

        // Totals count completed transactions only
        BigDecimal credits = BigDecimal.ZERO;
        BigDecimal debits = BigDecimal.ZERO;
        String balance = "-";
        for (Transaction t : transactions) {                 // newest first
            if (!t.isCompleted()) {
                continue;
            }
            if (balance.equals("-")) {
                balance = "Rs." + Format.money(t.getBalanceAfter());
            }
            if (t.isCredit()) {
                credits = credits.add(t.getAmount());
            } else {
                debits = debits.add(t.getAmount());
            }
        }
        double boxX = 330;
        rect(page, boxX, 205, PAGE_W - MARGIN - boxX, 70, LIGHT);
        text(page, boxX + 10, 222, false, 8.5, GRAY, "Total credits (completed)");
        rightText(page, PAGE_W - MARGIN - 10, 222, true, 8.5, BLUE, "Rs." + Format.money(credits));
        text(page, boxX + 10, 240, false, 8.5, GRAY, "Total debits (completed)");
        rightText(page, PAGE_W - MARGIN - 10, 240, true, 8.5, BLACK, "Rs." + Format.money(debits));
        text(page, boxX + 10, 258, false, 8.5, GRAY, "Latest balance");
        rightText(page, PAGE_W - MARGIN - 10, 258, true, 8.5, BLACK, balance);
    }

    private static void tableHeader(StringBuilder page, double top) {
        rect(page, MARGIN, top, PAGE_W - 2 * MARGIN, ROW_H, BLUE);
        for (int c = 0; c < COL_NAMES.length; c++) {
            if (c >= 5) {
                rightText(page, MARGIN + COL_X[c] + COL_W[c] - 3, top + 12, true, 8, WHITE, COL_NAMES[c]);
            } else {
                text(page, MARGIN + COL_X[c] + 3, top + 12, true, 8, WHITE, COL_NAMES[c]);
            }
        }
    }

    private static void row(StringBuilder page, double top, Transaction t) {
        double base = top + 12;
        text(page, MARGIN + COL_X[0] + 3, base, false, 8, BLACK, Format.date(t.getTransactionDate().toLocalDate()));
        text(page, MARGIN + COL_X[1] + 3, base, false, 8, BLACK, fit(t.getDescription(), false, 8, COL_W[1] - 6));
        text(page, MARGIN + COL_X[2] + 3, base, false, 8, BLACK, fit(t.getReferenceNo(), false, 8, COL_W[2] - 6));
        text(page, MARGIN + COL_X[3] + 3, base, false, 8, BLACK, Format.capitalize(t.getTransactionType()));
        double[] statusColor = t.isCompleted() ? GREEN : ("PENDING".equals(t.getStatus()) ? AMBER : RED);
        text(page, MARGIN + COL_X[4] + 3, base, true, 7.5, statusColor, Format.capitalize(t.getStatus()));
        rightText(page, MARGIN + COL_X[5] + COL_W[5] - 3, base, true, 8, t.isCredit() ? BLUE : BLACK,
                Format.signedAmount(t));
        rightText(page, MARGIN + COL_X[6] + COL_W[6] - 3, base, false, 8, BLACK, Format.money(t.getBalanceAfter()));
        line(page, MARGIN, top + ROW_H, PAGE_W - MARGIN, top + ROW_H, LINE);
    }

    // ------------------------------------------------------------------
    // Drawing helpers. y is measured from the TOP of the page, as people expect.
    // ------------------------------------------------------------------

    private static void text(StringBuilder page, double x, double y, boolean bold, double size, double[] color, String s) {
        page.append(color[0]).append(' ').append(color[1]).append(' ').append(color[2]).append(" rg\n");
        page.append("BT /").append(bold ? "F2" : "F1").append(' ').append(size).append(" Tf ")
                .append(num(x)).append(' ').append(num(PAGE_H - y)).append(" Td (")
                .append(escape(clean(s))).append(") Tj ET\n");
    }

    private static void rightText(StringBuilder page, double rightX, double y, boolean bold, double size,
            double[] color, String s) {
        text(page, rightX - width(clean(s), bold, size), y, bold, size, color, s);
    }

    private static void rect(StringBuilder page, double x, double y, double w, double h, double[] color) {
        page.append(color[0]).append(' ').append(color[1]).append(' ').append(color[2]).append(" rg\n");
        page.append(num(x)).append(' ').append(num(PAGE_H - y - h)).append(' ').append(num(w)).append(' ')
                .append(num(h)).append(" re f\n");
    }

    private static void line(StringBuilder page, double x1, double y1, double x2, double y2, double[] color) {
        page.append(color[0]).append(' ').append(color[1]).append(' ').append(color[2]).append(" RG 0.6 w\n");
        page.append(num(x1)).append(' ').append(num(PAGE_H - y1)).append(" m ")
                .append(num(x2)).append(' ').append(num(PAGE_H - y2)).append(" l S\n");
    }

    private static String num(double d) {
        return String.format(java.util.Locale.ROOT, "%.2f", d);
    }

    /** Keeps only characters the built-in font can print. */
    private static String clean(String s) {
        if (s == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (char c : s.toCharArray()) {
            if (c == '\u2013' || c == '\u2014') {
                sb.append('-');
            } else if (c == '\u2018' || c == '\u2019') {
                sb.append('\'');
            } else if (c == '\u201C' || c == '\u201D') {
                sb.append('"');
            } else if (c == '\n' || c == '\r' || c == '\t') {
                sb.append(' ');
            } else {
                sb.append(c >= 32 && c <= 126 ? c : '?');
            }
        }
        return sb.toString();
    }

    private static String escape(String s) {
        return s.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    static double width(String s, boolean bold, double size) {
        int[] widths = bold ? BOLD : REGULAR;
        double total = 0;
        for (char c : clean(s).toCharArray()) {
            total += widths[c - 32];
        }
        return total * size / 1000.0;
    }

    /** Shortens text with "..." so it fits in maxWidth. */
    static String fit(String s, boolean bold, double size, double maxWidth) {
        String text = clean(s);
        if (width(text, bold, size) <= maxWidth) {
            return text;
        }
        while (!text.isEmpty() && width(text + "...", bold, size) > maxWidth) {
            text = text.substring(0, text.length() - 1);
        }
        return text + "...";
    }

    // ------------------------------------------------------------------
    // PDF file structure
    // ------------------------------------------------------------------

    private static byte[] build(List<StringBuilder> pages, UserData user, LocalDateTime generated) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();
        write(out, "%PDF-1.4\n");
        out.write(new byte[]{'%', (byte) 0xE2, (byte) 0xE3, (byte) 0xCF, (byte) 0xD3, '\n'});

        int pageCount = pages.size();
        // Object numbers: 1 catalog, 2 page list, 3 regular font, 4 bold font, 5 info,
        // then for every page n: page object (6 + 2n) and its content (7 + 2n)
        StringBuilder kids = new StringBuilder();
        for (int n = 0; n < pageCount; n++) {
            kids.append(6 + 2 * n).append(" 0 R ");
        }
        object(out, offsets, 1, "<< /Type /Catalog /Pages 2 0 R >>");
        object(out, offsets, 2, "<< /Type /Pages /Kids [" + kids + "] /Count " + pageCount + " >>");
        object(out, offsets, 3, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>");
        object(out, offsets, 4, "<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>");
        object(out, offsets, 5, "<< /Title (Mini Statement - " + escape(clean(user.getFullName())) + ") /Producer (Unity Banking) "
                + "/CreationDate (D:" + generated.format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + ") >>");
        for (int n = 0; n < pageCount; n++) {
            object(out, offsets, 6 + 2 * n, "<< /Type /Page /Parent 2 0 R /MediaBox [0 0 595 842] "
                    + "/Resources << /Font << /F1 3 0 R /F2 4 0 R >> >> /Contents " + (7 + 2 * n) + " 0 R >>");
            byte[] content = pages.get(n).toString().getBytes(StandardCharsets.ISO_8859_1);
            offsets.add(out.size());
            write(out, (7 + 2 * n) + " 0 obj\n<< /Length " + content.length + " >>\nstream\n");
            out.write(content);
            write(out, "\nendstream\nendobj\n");
        }

        int xref = out.size();
        write(out, "xref\n0 " + (offsets.size() + 1) + "\n0000000000 65535 f \n");
        for (int offset : offsets) {
            write(out, String.format("%010d 00000 n \n", offset));
        }
        write(out, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R /Info 5 0 R >>\nstartxref\n" + xref + "\n%%EOF\n");
        return out.toByteArray();
    }

    private static void object(ByteArrayOutputStream out, List<Integer> offsets, int number, String body) throws IOException {
        offsets.add(out.size());
        write(out, number + " 0 obj\n" + body + "\nendobj\n");
    }

    private static void write(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }
}
