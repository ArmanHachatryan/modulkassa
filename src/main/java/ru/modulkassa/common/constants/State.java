package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum State {

    COMPLETED("Выполнен"),
    QUEUED("В очереди"),
    FAILED("Ошибка"),
    PRINTED("Фискализирован"),
    PENDING("Обработке");

    private final String ruStateName;
}
