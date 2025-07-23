package ru.modulkassa.apiClient;

import lombok.SneakyThrows;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.apiDto.assotiation.Association;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentBadResponse;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentFiscalized;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentStatusReport;
import ru.modulkassa.apiDto.iShopDocument.IShopDocuments;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiDto.user.User;
import ru.modulkassa.apiService.IShopDocumentService;
import ru.modulkassa.apiService.V2DocService;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.common.constants.State;

import static ru.modulkassa.common.constants.HttpStatus.BAD_REQUEST;
import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;

public class IShopDocument {

	private static final Logger logger = LoggerFactory.getLogger(IShopDocument.class);

	public static IShopDocuments getIShopDocuments(User user, RetailPoint retailPoint) {
		return IShopDocumentService.getIShopDocuments(user, retailPoint, 0, 50, SUCCESS).as(IShopDocuments.class);
	}

	public static IShopDocuments getIShopDocuments(User user, RetailPoint retailPoint, int start, int count) {
		return IShopDocumentService.getIShopDocuments(user, retailPoint, start, count, SUCCESS).as(IShopDocuments.class);
	}

	public static IShopDocumentFiscalized getIShopDocumentById(User user, RetailPoint retailPoint, String id) {
		return IShopDocumentService
				.getIShopDocumentByDocumentId(user, retailPoint, id, SUCCESS)
				.as(IShopDocumentFiscalized.class);
	}

	@SneakyThrows
	public static IShopDocumentFiscalized getIShopDocumentById(User user, RetailPoint retailPoint, String id, State state) {
		int times = 20;
		IShopDocumentFiscalized document = null;
		String expectedState = state.name();
		for (int i = 0; i <= times; i++) {
			Thread.sleep(1000);
			document = getIShopDocumentById(user, retailPoint, id);
			String documentStatus = document.getStatus().getStatus();
			if (documentStatus.equals(expectedState) || documentStatus.equals(State.FAILED.name())) break;
			if (i == times) logger.info("State waiting time is over");
		}

		logger.info(document.toString());
		return document;
	}

	public static IShopDocumentStatusReport getIShopDocumentStatusByRemoteId(Association association, IShopDocumentRequest document) {
		return IShopDocumentService
				.getIShopDocumentStatusByRemoteId(association.getUserName(), association.getPassword(), document.getId(), SUCCESS)
				.as(IShopDocumentStatusReport.class);
	}

	@SneakyThrows
	public static IShopDocumentStatusReport getIShopDocumentStatusByRemoteId(Association association, IShopDocumentRequest document, State state) {
		int times = 20;
		IShopDocumentStatusReport documentReport = null;
		String expectedState = state.name();
		for (int i = 0; i <= times; i++) {
			Thread.sleep(1000);
			documentReport = getIShopDocumentStatusByRemoteId(association, document);
			String documentStatus = documentReport.getStatus();
			if (documentStatus.equals(expectedState) || documentStatus.equals(State.FAILED.name())) break;
			if (i == times) logger.info("State waiting time is over");
		}

		logger.info(documentReport.toString());
		return documentReport;
	}

	public static void changeIShopDocumentFiscalState(User admin, RetailPoint retailPoint,
													  IShopDocumentRequest iShopDocumentRequest, State state) {

		IShopDocumentService.changeIShopDocumentState(admin, retailPoint, iShopDocumentRequest.getId(), state, SUCCESS);
	}

	public static IShopDocumentBadResponse createBadIShopDocument(IShopDocumentRequest document, Association association) {
		return V2DocService
				.createIShopDocumentByV2Doc(association, document, BAD_REQUEST)
				.as(IShopDocumentBadResponse.class);
	}

	public static IShopDocuments getIShopDocuments(User user, RetailPoint retailPoint, State state) {
		return IShopDocumentService.getIShopDocuments(user, retailPoint, 0, 50, state, HttpStatus.SUCCESS)
				.as(IShopDocuments.class);
	}

	@SneakyThrows
	public static Integer getIShopDocumentsAfterAllDocumentsNotBeQueued(User user, RetailPoint retailPoint) {
		int times = 20;
		int total_count = IShopDocument.getIShopDocuments(user, retailPoint, State.QUEUED).getTotal_count();
		for (int i = 0; i <= times; i++) {
			Thread.sleep(2000);
			total_count = IShopDocument.getIShopDocuments(user, retailPoint, State.QUEUED).getTotal_count();
			if (total_count == 0) break;
			if (i == times) logger.info("State waiting time is over");
		}
		return total_count;
	}
}
