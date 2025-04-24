package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CheckCorrectionDocType {

    SALE_CORRECTION("SALE", "Чек коррекции прихода"),
    SALE_RETURN_CORRECTION("RETURN", "Чек коррекции возврата прихода"),
    BUY_CORRECTION("PURCHASE", "Чек коррекции расхода"),
    BUY_RETURN_CORRECTION("RETURN_PURCHASE", "Чек коррекции возврата расхода");

    private final String fiscalName;
    private final String ruCheckName;
}
