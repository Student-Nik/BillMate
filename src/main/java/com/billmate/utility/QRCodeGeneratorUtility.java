package com.billmate.utility;

import java.io.ByteArrayOutputStream;

import org.springframework.stereotype.Component;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;

@Component
public class QRCodeGeneratorUtility {

	public byte[] generateQRCode(String text) {

        try {
            BitMatrix bitMatrix = new MultiFormatWriter().encode(
                    text,
                    BarcodeFormat.QR_CODE,
                    300,
                    300);

            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(
                    bitMatrix,
                    "PNG",
                    outputStream);
            return outputStream.toByteArray();

        } catch (Exception e) {
            throw new RuntimeException("Unable to generate QR Code", e);
        }
    }
}
