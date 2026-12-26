/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controller;
import com.google.zxing.*;
import com.google.zxing.client.j2se.*;
import com.google.zxing.common.HybridBinarizer;
import dao.TransactionDao;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.*;

public class QrController {
    public static ImageIcon myQr(String name) throws Exception {
        var m = new MultiFormatWriter().encode(name, BarcodeFormat.QR_CODE, 200, 200);
        return new ImageIcon(MatrixToImageWriter.toBufferedImage(m));
    }
    public static void uploadAndPay() {
        JFileChooser f = new JFileChooser();
        if (f.showOpenDialog(null) != JFileChooser.APPROVE_OPTION) return;
        try {
            File file = f.getSelectedFile();
            var source = new BufferedImageLuminanceSource(ImageIO.read(file));
            String merchant = new MultiFormatReader()
                .decode(new BinaryBitmap(new HybridBinarizer(source))).getText();
            String input = JOptionPane.showInputDialog("Pay " + merchant + ". Amount:");
            if (input == null) return;
            double amount = Double.parseDouble(input);
            if (!(amount > 0)) throw new IllegalArgumentException("Amount must be positive");
            Object category = JOptionPane.showInputDialog(null, "Category", "Pay",
                JOptionPane.QUESTION_MESSAGE, null, new String[]{"Food and Dining",
                "Bills and Utilities", "Transport", "Shopping", "Others"}, "Others");
            if (category == null) return;
            new TransactionDao().pay(merchant, category.toString(), amount);
            JOptionPane.showMessageDialog(null, "Payment successful");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Payment failed: " + e);
        }
    }
}