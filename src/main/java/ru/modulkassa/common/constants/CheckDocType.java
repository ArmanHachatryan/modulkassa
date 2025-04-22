package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CheckDocType {

    SALE("SALE", "Приход"),
    RETURN("RETURN", "Возврат прихода"),
    BUY("PURCHASE", "Расход"),
    BUY_RETURN("RETURN_PURCHASE", "Возврат Расхода");

    private final String fiscalName;
    private final String ruCheckName;
}
