package ru.modulkassa.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum RetailPointType {
    BLANK("BLANK"),
    DEMO("DEMO");

    private final String name;
}
