package ru.modulkassa.apiClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.apiDto.contragent.ContragentData;
import ru.modulkassa.apiDto.contragent.Contragents;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiDto.user.User;
import ru.modulkassa.apiService.ContragentService;
import ru.modulkassa.common.constants.HttpStatus;

public class ContragentApiClient {

	private static final Logger logger = LoggerFactory.getLogger(ContragentApiClient.class);

	public static ContragentData getFirstContragent(User user, RetailPoint retailPoint) {
		Contragents response = ContragentService.getCatalogContragent(user, retailPoint, HttpStatus.SUCCESS)
				.then().extract().as(Contragents.class);
		logger.info(response.toString());
		return response.getData().get(0);
	}
}
