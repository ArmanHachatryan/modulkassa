package ru.modulkassa.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TaxMode {

    COMMON,
    SIMPLIFIED,
    SIMPLIFIED_WITH_EXPENSE,
    PATENT
}
