package ru.modulkassa.apiClient;

import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.common.constants.State;
import ru.modulkassa.dto.iShopDocument.Association;
import ru.modulkassa.dto.iShopDocument.IShopDocumentBadResponse;
import ru.modulkassa.dto.iShopDocument.IShopDocumentData;
import ru.modulkassa.dto.iShopDocument.IShopDocumentFiscalized;
import ru.modulkassa.dto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.dto.iShopDocument.IShopDocuments;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.dto.user.User;
import ru.modulkassa.service.IShopDocumentService;
import ru.modulkassa.service.V2DocService;

import static ru.modulkassa.common.constants.HttpStatus.BAD_REQUEST;
import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;

public class IShopDocument {

	private static final Logger logger = LoggerFactory.getLogger(IShopDocument.class);

	@SneakyThrows
	private static IShopDocumentData waitIShopDocumentStateBe(User user, RetailPoint retailPoint, State state) {
		int times = 20;
		IShopDocuments iShopDocuments = null;
		String expectedState = state.name();
		for (int i = 0; i <= times; i++) {
			Thread.sleep(1000);
			iShopDocuments = getIShopDocuments(user, retailPoint);
			String currentState = iShopDocuments.getData().get(0).getCurrentState();
			if (currentState.equals(expectedState)) break;
			if (i == times) {
				logger.info("State waiting time is over");
				Assertions.assertThat(currentState).isEqualTo(expectedState);
			}
		}

		logger.info("iShopDocuments data " + iShopDocuments);
		return iShopDocuments.getData().get(0);
	}

	public static IShopDocuments getIShopDocuments(User user, RetailPoint retailPoint) {
		return IShopDocumentService.getIShopDocuments(user, retailPoint, SUCCESS).as(IShopDocuments.class);
	}

	public static IShopDocumentFiscalized getFirstIShopDocumentAfterWaitStateBe(User user, RetailPoint retailPoint, State state) {
		IShopDocumentData document = waitIShopDocumentStateBe(user, retailPoint, state);
		return getIShopDocumentById(user, retailPoint, document.getId());
	}

	private static IShopDocumentFiscalized getIShopDocumentById(User user, RetailPoint retailPoint, String id) {
		IShopDocumentFiscalized iShopDocument = IShopDocumentService
				.getIShopDocumntById(user, retailPoint, id, SUCCESS)
				.as(IShopDocumentFiscalized.class);
		logger.info("First iShopDocument by id " + iShopDocument);
		return iShopDocument;
	}

	public static void changeIShopDocumentFiscalState(User admin, RetailPoint retailPoint,
													  IShopDocumentRequest iShopDocumentRequest, State state) {

		IShopDocumentService.changeIShopDocumentState(admin, retailPoint, iShopDocumentRequest.getId(), state, SUCCESS);
		logger.info("State changed to " + state.name());
	}

	public static IShopDocumentBadResponse createBadIShopDocument(IShopDocumentRequest document, Association association) {
		IShopDocumentBadResponse response = V2DocService
				.createIShopDocumentByV2Doc(association, document, BAD_REQUEST)
				.as(IShopDocumentBadResponse.class);

		logger.info(response.toString());
		return response;
	}
}
