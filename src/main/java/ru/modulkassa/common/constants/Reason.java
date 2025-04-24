package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Reason {

    INDEPENDENT("Самостоятельная"),
    BY_ORDER("По предписанию");

    private final String ruName;
}
