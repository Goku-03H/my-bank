package com.example.mybank;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.UUID;

public class AccountNumberUtil {

    public static String generateAccountNumber() {
        String prefix = "SB";
        String year = new SimpleDateFormat("yyyy", Locale.getDefault()).format(new Date());

        // Generate 6-digit unique number
        String unique = String.valueOf(
                Math.abs(UUID.randomUUID().hashCode()) % 1_000_000
        );

        return prefix + year + String.format("%06d", Integer.parseInt(unique));
    }
}
