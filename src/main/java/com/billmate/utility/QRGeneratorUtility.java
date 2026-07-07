package com.billmate.utility;

import java.util.UUID;

import org.springframework.stereotype.Component;

@Component
public class QRGeneratorUtility {

	public String generateQrValue() {

        return "SHOP-7-PROD-"
                + UUID.randomUUID().toString().substring(0,8);

    }
}
