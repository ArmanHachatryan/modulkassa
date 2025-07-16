package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum KKM {

	//FFD1_05("http://172.20.12.2", "9999078900008994", "1992321030002104"),
	FFD1_05("http://172.20.12.4", "9999078900012478", "1992321030044001"),
	FFD1_2("http://172.20.12.9", "9999078902008770", "1992321030090001");

	private final String url;
	private final String fn;
	private final String serialNo;
}
