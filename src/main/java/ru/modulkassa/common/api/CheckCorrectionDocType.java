package ru.modulkassa.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CheckCorrectionDocType {

    SALE_CORRECTION,
    SALE_RETURN_CORRECTION,
    BUY_CORRECTION,
    BUY_RETURN_CORRECTION
}
