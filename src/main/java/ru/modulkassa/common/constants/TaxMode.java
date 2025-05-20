package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TaxMode {

    COMMON("ОСН", "osn"),
    SIMPLIFIED("УСН Доходы", "usn_income"),
    SIMPLIFIED_WITH_EXPENSE("УСН Доход минус расход", "usn_income_outcome"),
    PATENT("ПСН", "patent");

    private final String ruName;
    private final String atol;
}
