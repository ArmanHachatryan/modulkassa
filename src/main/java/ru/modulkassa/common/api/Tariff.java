package ru.modulkassa.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Tariff {

    BASIC("basic"),
    STANDART("standart");

    private final String name;
}
