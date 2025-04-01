package ru.modulkassa.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentMethod {

    FULL_PREPAYMENT,
    PREPAYMENT,
    ADVANCE,
    FULL_PAYMENT,
    PARTIAL_PAYMENT,
    CREDIT,
    CREDIT_PAYMENT
}
