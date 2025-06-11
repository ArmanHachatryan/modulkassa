package ru.modulkassa.apiClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.dto.contragent.ContragentData;
import ru.modulkassa.dto.contragent.Contragents;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.dto.user.User;
import ru.modulkassa.service.ContragentService;

public class ContragentApiClient {

	private static final Logger logger = LoggerFactory.getLogger(ContragentApiClient.class);

	public static ContragentData getFirstContragent(User user, RetailPoint retailPoint) {
		Contragents response = ContragentService.getCatalogContragent(user, retailPoint, HttpStatus.SUCCESS)
				.then().extract().as(Contragents.class);
		logger.info(response.toString());
		return response.getData().get(0);
	}
}
