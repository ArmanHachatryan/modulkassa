package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CheckCorrectionDocType {

    SALE_CORRECTION("SALE", "Чек коррекции прихода", "sell_correction"),
    SALE_RETURN_CORRECTION("RETURN", "Чек коррекции возврата прихода", "sell_refund_correction"),
    BUY_CORRECTION("PURCHASE", "Чек коррекции расхода", "buy_correction"),
    BUY_RETURN_CORRECTION("RETURN_PURCHASE", "Чек коррекции возврата расхода", "buy_refund_correction");

    private final String fiscalName;
    private final String ruCheckName;
    private final String atol;
}
