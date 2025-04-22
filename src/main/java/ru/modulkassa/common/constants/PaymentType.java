package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentType {

    CASH("Наличный"),
    CARD("Безналичный"),
    PREPAID("Предоплата (зачет аванса и/или предыдущих платежей)"),
    POSTPAY("Постоплата (кредит)"),
    OTHER("Другой");

    private final String ruName;
}
