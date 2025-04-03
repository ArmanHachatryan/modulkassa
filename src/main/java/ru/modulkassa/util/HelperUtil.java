package ru.modulkassa.util;

import ru.modulkassa.dto.InventPosition;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Comparator;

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

    public static String deleteSecondsFromDate(String date) {
        return Instant.parse(date).truncatedTo(java.time.temporal.ChronoUnit.MINUTES)
                .toString();
    }
}
