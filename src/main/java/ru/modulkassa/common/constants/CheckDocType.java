package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CheckDocType {

    SALE("SALE", "Приход", "sell"),
    RETURN("RETURN", "Возврат прихода", "sell_refund"),
    BUY("PURCHASE", "Расход", "buy"),
    BUY_RETURN("RETURN_PURCHASE", "Возврат Расхода", "buy_refund");

    private final String fiscalName;
    private final String ruCheckName;
    private final String atol;
}
