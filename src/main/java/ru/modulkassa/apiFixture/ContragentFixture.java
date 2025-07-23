package ru.modulkassa.apiFixture;

import ru.modulkassa.common.constants.ContragentRole;
import ru.modulkassa.page.contragent.dto.UIContragentFormData;
import ru.modulkassa.util.FakerDataGenerator;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ContragentFixture {

	public static UIContragentFormData generateFormData() {

		return UIContragentFormData.builder()
				.name(FakerDataGenerator.generateUserFullName())
				.password(FakerDataGenerator.generateContragentPassword())
				.position(FakerDataGenerator.generatePosition())
				.inn(FakerDataGenerator.generateIndividualInn())
				.kpp(FakerDataGenerator.generateKPP())
				.address(FakerDataGenerator.generateAddress())
				.phone(FakerDataGenerator.generateNumber())
				.role(generateListRoles())
				.status(FakerDataGenerator.generateContragentStatus())
				.build();
	}

	private static List<String> getListWithAllRoles() {
		List<String> listRoles = new ArrayList<>();
		Collections.addAll(listRoles, ContragentRole.CASHIER.getRuName(), ContragentRole.CUSTOMER.getRuName(),
				ContragentRole.EMPLOYEE.getRuName(), ContragentRole.ADMINISTRATOR.getRuName(),
				ContragentRole.SERVICE_PROVIDER.getRuName(), ContragentRole.PROVIDER.getRuName());

		return listRoles;
	}

	public static List<String> generateListRoles(ContragentRole... roles) {
		if (roles.length == 0) {
			return getListWithAllRoles();
		}

		List<String> listRoles = new ArrayList<>();
		for (var role : roles) {
			listRoles.add(role.getRuName());
		}

		return listRoles;
	}
}
