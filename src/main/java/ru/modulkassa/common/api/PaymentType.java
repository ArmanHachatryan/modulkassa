package ru.modulkassa.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum PaymentType {

    CASH,
    PREPAID,
    POSTPAY,
    OTHER,
    CARD
}
