package ru.modulkassa.apiClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.apiDto.assotiation.Association;
import ru.modulkassa.apiDto.assotiation.AssociationStatusResponse;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiDto.user.User;
import ru.modulkassa.apiService.AssociationService;

import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;

public class AssociationApiClient {

	private static final Logger logger = LoggerFactory.getLogger(AssociationApiClient.class);

	public static Association createAssociationForRetailPoint(User user, RetailPoint retailPoint) {
		Association association = AssociationService.createAssociate(user, retailPoint.getId(), SUCCESS)
				.as(Association.class);

		logger.info(association.toString());
		return association;
	}

	public static AssociationStatusResponse getAssociationStatus(Association association) {

		return AssociationService
				.getAssociateStatus(association.getUserName(), association.getPassword(), SUCCESS)
				.as(AssociationStatusResponse.class);
	}
}
