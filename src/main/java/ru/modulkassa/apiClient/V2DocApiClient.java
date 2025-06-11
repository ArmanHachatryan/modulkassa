package ru.modulkassa.apiClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.dto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.dto.iShopDocument.IShopDocumentCreateResponse;
import ru.modulkassa.dto.iShopDocument.Association;
import ru.modulkassa.service.V2DocService;

import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;

public class V2DocApiClient {

	private static final Logger logger = LoggerFactory.getLogger(V2DocApiClient.class);

	public static IShopDocumentCreateResponse createIShopDocumentByV2Doc(IShopDocumentRequest iShopDocumentRequest, Association association) {
		IShopDocumentCreateResponse response = V2DocService
				.createIShopDocumentByV2Doc(association, iShopDocumentRequest, SUCCESS)
				.as(IShopDocumentCreateResponse.class);

		logger.info(iShopDocumentRequest.toString());
		return response;
	}
}
