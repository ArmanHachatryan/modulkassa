package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentMethod {

    FULL_PREPAYMENT("Предоплата 100%"),
    PREPAYMENT("Предоплата"),
    ADVANCE("Аванс"),
    FULL_PAYMENT("Полный расчет"),
    PARTIAL_PAYMENT("Частичный расчет и кредит"),
    CREDIT("Передача в кредит"),
    CREDIT_PAYMENT("Оплата кредита");

    private final String ruName;
}
