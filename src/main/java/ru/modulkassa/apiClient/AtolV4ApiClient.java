package ru.modulkassa.apiClient;

import lombok.SneakyThrows;
import org.assertj.core.api.Assertions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.common.constants.AtolStatus;
import ru.modulkassa.dto.atol.AtolDocument;
import ru.modulkassa.dto.atol.AtolDocumentCreateResponse;
import ru.modulkassa.dto.atol.AtolReport;
import ru.modulkassa.dto.atol.AtolTokenCreateResponse;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.dto.user.User;
import ru.modulkassa.service.AtolV4Service;

import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;

public class AtolV4ApiClient {

	private static final Logger logger = LoggerFactory.getLogger(AtolV4ApiClient.class);

	public static AtolTokenCreateResponse getTokenAtolV4(User user) {
		AtolTokenCreateResponse response = AtolV4Service.getAtolV4Token(user, SUCCESS).as(AtolTokenCreateResponse.class);
		logger.info(response.toString());
		return response;
	}

	public static AtolDocumentCreateResponse createAtolV4Document(AtolTokenCreateResponse atolTokenCreateResponse, RetailPoint retailPoint,
																  String docType, AtolDocument atolDocument) {

		AtolDocumentCreateResponse response = AtolV4Service
				.createAtolV4Document(atolTokenCreateResponse, retailPoint, docType, atolDocument, SUCCESS)
				.as(AtolDocumentCreateResponse.class);

		logger.info(atolDocument.toString());
		return response;
	}

	public static AtolReport getAtolV4DocumentReportByUUID(RetailPoint retailPoint,
														   AtolDocumentCreateResponse atolDocumentCreateResponse,
														   AtolTokenCreateResponse atolTokenCreateResponse,
														   AtolStatus atolStatus) {

		return waitAtolV4DocumentToBe(retailPoint, atolDocumentCreateResponse, atolTokenCreateResponse, atolStatus);
	}

	@SneakyThrows
	private static AtolReport waitAtolV4DocumentToBe(RetailPoint retailPoint, AtolDocumentCreateResponse response,
													 AtolTokenCreateResponse atolTokenCreateResponse, AtolStatus status) {
		int times = 20;
		AtolReport atolReport = null;
		String expectedStatus = status.getName();
		for (int i = 0; i <= times; i++) {
			Thread.sleep(1000);
			atolReport = AtolV4Service.getAtolV4DocumentReport(retailPoint, response.getUuid(), atolTokenCreateResponse, SUCCESS)
					.as(AtolReport.class);

			if (atolReport.getStatus().equals(expectedStatus) || atolReport.getStatus().equals(AtolStatus.FAIL.getName())) {
				break;
			}
			if (i == times) {
				logger.info("State waiting time is over");
				Assertions.assertThat(atolReport.getStatus()).isEqualTo(expectedStatus);
			}
		}

		logger.info(atolReport.toString());
		return atolReport;
	}
}
