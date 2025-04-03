package ru.modulkassa.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CheckDocType {

    SALE("SALE"),
    RETURN("RETURN"),
    BUY("PURCHASE"),
    BUY_RETURN("RETURN_PURCHASE");

    private final String fiscalName;
}
