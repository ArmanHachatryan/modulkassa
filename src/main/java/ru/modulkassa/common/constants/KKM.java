package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum KKM {

    BFR_1_05("http://172.20.12.2", "9999078900008994", "1992321030002104"),
    BFR_2_0("http://172.20.12.9", "9999078902008770", "1992321030090001");

    private final String url;
    private final String fn;
    private final String serialNo;
}
