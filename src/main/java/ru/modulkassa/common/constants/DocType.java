package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum DocType {

	SALE("SALE", "Приход", "sell"),
	RETURN("RETURN", "Возврат прихода", "sell_refund"),
	BUY("PURCHASE", "Расход", "buy"),
	BUY_RETURN("RETURN_PURCHASE", "Возврат Расхода", "buy_refund"),
	SALE_CORRECTION("SALE", "Чек коррекции прихода", "sell_correction"),
	SALE_RETURN_CORRECTION("RETURN", "Чек коррекции возврата прихода", "sell_refund_correction"),
	BUY_CORRECTION("PURCHASE", "Чек коррекции расхода", "buy_correction"),
	BUY_RETURN_CORRECTION("RETURN_PURCHASE", "Чек коррекции возврата расхода", "buy_refund_correction");

	private final String kkmName;
	private final String ruName;
	private final String atolName;
}
