package ru.modulkassa.util;

import ru.modulkassa.dto.InventPosition;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class HelperUtil {
    public static final Comparator<InventPosition> COMPARATOR = Comparator
            .comparing(InventPosition::getPaymentMethod, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(InventPosition::getPaymentObject, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(InventPosition::getMeasure, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(InventPosition::getName)
            .thenComparing(InventPosition::getQuantity)
            .thenComparing(InventPosition::getBarcode)
            .thenComparing(InventPosition::getVatTag)
            .thenComparing(InventPosition::getPrice);

    public static double round(double value, int places) {
        return new BigDecimal(value)
                .setScale(places, RoundingMode.HALF_UP)
                .doubleValue();
    }

    public static boolean isValidTimestampFormat(String timestamp) {
        Pattern pattern = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z$");
        return pattern.matcher(timestamp).matches();
    }

    public static String extractDocumentType(String text) {
        Pattern pattern = Pattern.compile("^(.+?)\\s*№");
        Matcher matcher = pattern.matcher(text);
        if (matcher.find()) {
            return matcher.group(1).trim();
        }
        return null;
    }

    public static boolean isUuid(String input) {
        return input.matches("^[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}$");
    }

}
