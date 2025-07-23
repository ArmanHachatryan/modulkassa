package ru.modulkassa.apiClient;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.apiDto.assotiation.Association;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentCreateResponse;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.apiFixture.IShopDocumentFixture;
import ru.modulkassa.apiService.V2DocService;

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

	public static void createIShopDocumentByV2Doc(IShopDocumentRequest iShopDocumentRequest, Association association, int count) {
		for (int i = 0; i < count; i++) {
			V2DocApiClient.createIShopDocumentByV2Doc(IShopDocumentFixture.getIShopDocumentCheque(), association);
		}
	}
}
