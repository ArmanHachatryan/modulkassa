package ru.modulkassa.fixture;

import ru.modulkassa.common.constants.TariffType;
import ru.modulkassa.dto.user.Tariff;
import ru.modulkassa.dto.user.User;
import ru.modulkassa.util.FakerDataGenerator;

public class UserFixture {

	public static User getUser() {
		return User.builder()
				.email(FakerDataGenerator.generateEmail())
				.password(FakerDataGenerator.generatePassword())
				.phone(FakerDataGenerator.generateNumber("+7"))
				.userName(FakerDataGenerator.generateUserFullName())
				.userCompanyName(FakerDataGenerator.generateCompanyName())
				.build();
	}

	public static Tariff getTariff(TariffType tariffType) {
		return Tariff.builder()
				.name(tariffType.getName())
				.build();
	}
}
