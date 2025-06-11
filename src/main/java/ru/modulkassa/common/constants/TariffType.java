package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum TariffType {

	BASIC("basic"),
	STANDART("standart");

	private final String name;
}
