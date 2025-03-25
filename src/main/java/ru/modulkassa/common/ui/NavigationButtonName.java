package ru.modulkassa.common.ui;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum NavigationButtonName {
    STATISTIC("Статистика"),
    CONTRAGENTS("Контрагенты"),
    DISCOUNTS("Скидки"),
    DOCUMENTS("Документы"),
    PRODUCTS("Товары"),
    HOTKEYS("Горячие клавиши"),
    RETAIL_POINT("Точки продаж"),
    YANDEX_BUSINESS("Продвижение бизнеса");

    private final String description;
}
