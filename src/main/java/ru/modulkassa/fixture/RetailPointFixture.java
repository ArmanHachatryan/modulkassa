package ru.modulkassa.fixture;

import ru.modulkassa.common.constants.VatTag;
import ru.modulkassa.dto.retailPoint.PosLinkToken;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.dto.retailPoint.Settings;
import ru.modulkassa.util.FakerDataGenerator;

public class RetailPointFixture {

	public static RetailPoint getRetailPoint() {
		return RetailPoint.builder()
				.inn(FakerDataGenerator.generateLegalInn())
				.id(FakerDataGenerator.generateGUID())
				.address(FakerDataGenerator.generateAddress())
				.name(FakerDataGenerator.generateCompanyName())
				.phone(FakerDataGenerator.generateNumber())
				.settings(getSettings())
				.build();
	}

	private static Settings getSettings() {
		return Settings.builder()
				.defaultVatTag(FakerDataGenerator.generateEnumValue(VatTag.class).getValue())
				.build();
	}

	public static PosLinkToken getPosLinkToken() {
		return PosLinkToken.builder()
				.posLinkToken(FakerDataGenerator.generatePosLinkToken())
				.build();
	}
}
