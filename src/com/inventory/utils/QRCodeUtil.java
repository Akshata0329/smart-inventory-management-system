package com.inventory.utils;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Paths;
import javax.imageio.ImageIO;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.BinaryBitmap;
import com.google.zxing.LuminanceSource;
import com.google.zxing.MultiFormatReader;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.Result;
import com.google.zxing.client.j2se.BufferedImageLuminanceSource;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.common.HybridBinarizer;
import com.inventory.model.Customer;

/**
 * Utility class for generating and decoding QR Codes using the Google ZXing Library.
 */
public class QRCodeUtil {

    private static final String QR_DIR = "qrcodes";

    /**
     * Generates a QR Code image for a customer containing their unique QR token.
     * The image is saved as qrcodes/cust_[id].png.
     * 
     * @param customer the Customer object to generate the QR for
     * @return true if generation is successful, false otherwise
     */
    public static boolean generateCustomerQRCode(Customer customer) {
        if (customer == null || customer.getCustomerId() <= 0) {
            return false;
        }

        try {
            // Ensure output directory exists
            File dir = new File(QR_DIR);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Customer QR Content structure
            String qrContent = "QR_CUST_" + customer.getCustomerId();
            String fileName = "cust_" + customer.getCustomerId() + ".png";
            File qrFile = new File(dir, fileName);

            // Generate BitMatrix using ZXing
            BitMatrix matrix = new MultiFormatWriter().encode(
                    qrContent,
                    BarcodeFormat.QR_CODE,
                    250, // Width
                    250  // Height
            );

            // Write matrix to PNG file
            MatrixToImageWriter.writeToPath(matrix, "PNG", Paths.get(qrFile.getAbsolutePath()));
            return true;
        } catch (Exception e) {
            System.err.println("Error generating QR code for customer " + customer.getCustomerId() + ": " + e.getMessage());
            return false;
        }
    }

    /**
     * Reads a QR code from an image file and returns its decoded text content.
     * 
     * @param file the QR code PNG/JPG image file
     * @return the decoded string, or null if decoding fails
     */
    public static String decodeQRCode(File file) {
        if (file == null || !file.exists()) {
            return null;
        }

        try {
            // Read image from file
            BufferedImage image = ImageIO.read(file);
            if (image == null) {
                return null;
            }

            // Prepare ZXing BinaryBitmap
            LuminanceSource source = new BufferedImageLuminanceSource(image);
            BinaryBitmap bitmap = new BinaryBitmap(new HybridBinarizer(source));

            // Decode image
            Result result = new MultiFormatReader().decode(bitmap);
            return result.getText();
        } catch (Exception e) {
            System.err.println("Error decoding QR code: " + e.getMessage());
            return null;
        }
    }
}
