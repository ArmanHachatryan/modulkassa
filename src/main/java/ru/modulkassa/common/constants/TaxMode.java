package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TaxMode {

    COMMON("ОСН"),
    SIMPLIFIED("УСН Доходы"),
    SIMPLIFIED_WITH_EXPENSE("УСН Доход минус расход"),
    PATENT("ПСН");

    private final String ruName;
}
