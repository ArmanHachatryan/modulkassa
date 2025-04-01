package ru.modulkassa.common.api;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum State {

    COMPLETED,
    QUEUE,
    FAILED,
    PRINTED
}
