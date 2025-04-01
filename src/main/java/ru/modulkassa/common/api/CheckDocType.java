package ru.modulkassa.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum CheckDocType {

    SALE,
    RETURN,
    BUY,
    BUY_RETURN;
}
