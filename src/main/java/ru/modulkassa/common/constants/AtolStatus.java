package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AtolStatus {

    WAIT("wait"),
    DONE("done"),
    FAIL("fail");

    private final String name;

}
