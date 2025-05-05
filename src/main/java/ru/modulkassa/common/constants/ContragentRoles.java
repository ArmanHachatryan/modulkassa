package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum ContragentRoles {

    CASHIER("Кассир"),
    CUSTOMER("Покупатель"),
    EMPLOYEE("Сотрудник"),
    ADMINISTRATOR("Администратор"),
    SERVICE_PROVIDER("Поставщик услуг"),
    PROVIDER("Поставщик");

    private final String ruName;
}
