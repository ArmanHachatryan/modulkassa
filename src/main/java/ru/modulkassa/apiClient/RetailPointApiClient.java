package ru.modulkassa.apiClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiDto.user.User;
import ru.modulkassa.apiFixture.RetailPointFixture;
import ru.modulkassa.apiService.RetailPointService;
import ru.modulkassa.common.constants.RetailPointType;

import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;

public class RetailPointApiClient {

	private static final Logger logger = LoggerFactory.getLogger(RetailPointApiClient.class);

	public static RetailPoint createRetailPoint(User user, RetailPointType retailPointType) {
		RetailPoint retailPoint = RetailPointFixture.getRetailPoint();
		createRetailPoint(user, retailPointType, retailPoint);
		return retailPoint;
	}

	public static RetailPoint createRetailPoint(User user, RetailPointType retailPointType, RetailPoint retailPoint) {
		RetailPointService.createRetailPoint(user, retailPointType, retailPoint, SUCCESS);
		logger.info("Created RetailPointId=" + retailPoint.getId() + " for user=" + user.getEmail());
		return retailPoint;
	}

}
