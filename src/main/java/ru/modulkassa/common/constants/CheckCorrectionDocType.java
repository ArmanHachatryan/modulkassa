package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CheckCorrectionDocType {

    SALE_CORRECTION("SALE"),
    SALE_RETURN_CORRECTION("RETURN"),
    BUY_CORRECTION("PURCHASE"),
    BUY_RETURN_CORRECTION("RETURN_PURCHASE");

    private final String fiscalName;
}
