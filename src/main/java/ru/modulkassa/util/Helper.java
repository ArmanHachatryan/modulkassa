package ru.modulkassa.util;

import org.assertj.core.api.Assertions;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.common.constants.KKM;
import ru.modulkassa.common.constants.TextMessage;
import ru.modulkassa.dto.iShopDocument.FiscalInfo;
import ru.modulkassa.dto.iShopDocument.IShopDocumentBadResponse;
import ru.modulkassa.dto.iShopDocument.IShopDocumentFiscalized;
import ru.modulkassa.dto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.dto.iShopDocument.InventPosition;
import ru.modulkassa.dto.iShopDocument.Status;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Helper {

	public static final Comparator<InventPosition> COMPARATOR = Comparator
			.comparing(InventPosition::getPaymentMethod, String.CASE_INSENSITIVE_ORDER)
			.thenComparing(InventPosition::getPaymentObject, String.CASE_INSENSITIVE_ORDER)
			.thenComparing(InventPosition::getMeasure, String.CASE_INSENSITIVE_ORDER)
			.thenComparing(InventPosition::getName)
			.thenComparing(InventPosition::getQuantity)
			.thenComparing(InventPosition::getBarcode)
			.thenComparing(InventPosition::getVatTag)
			.thenComparing(InventPosition::getPrice);

	public static void iShopDocumentRootAsserts(IShopDocumentFiscalized actual, IShopDocumentRequest expected) {
		Assertions.assertThat(actual.getCreationDateTime()).isEqualTo(expected.getCheckoutDateTime());
		Assertions.assertThat(actual.getDocType()).isEqualTo(expected.getDocType());
		Assertions.assertThat(actual.getDocNum()).isEqualTo(expected.getDocNum());
		Assertions.assertThat(actual.getRemoteId()).isEqualTo(expected.getId());
		Assertions.assertThat(actual.getDocSum()).isEqualTo(expected.getResultSum());
		Assertions.assertThat(actual.getTaxMode()).isEqualTo(expected.getTaxMode());
		Assertions.assertThat(actual.getCorrectionInfoDTO()).isEqualTo(expected.getCorrectionInfo());
	}

	public static void iShopDocumentPositionsAsserts(IShopDocumentFiscalized actual, IShopDocumentRequest expected) {
		Assertions.assertThat(actual.getPositions())
				.usingElementComparator(Helper.COMPARATOR)
				.isEqualTo(expected.getInventPositions());
	}

	public static void iShopDocumentFiscalInfoAsserts(FiscalInfo actualFiscalInfo, IShopDocumentRequest expected,
													  String docTypeFiscalName, KKM kkm) {

		Assertions.assertThat(actualFiscalInfo.getCheckType()).isEqualTo(docTypeFiscalName);
		Assertions.assertThat(actualFiscalInfo.getKktNumber()).isEqualTo(kkm.getSerialNo());
		Assertions.assertThat(actualFiscalInfo.getFnNumber()).isEqualTo(kkm.getFn());
		Assertions.assertThat(actualFiscalInfo.getSum()).isEqualTo(expected.getResultSum());
		Assertions.assertThat(actualFiscalInfo.getFnDocNumber()).isNotNull();
		Assertions.assertThat(actualFiscalInfo.getShiftNumber()).isNotNull();
		Assertions.assertThat(actualFiscalInfo.getCheckNumber()).isNotNull();
		Assertions.assertThat(actualFiscalInfo.getFnDocNumber()).isNotNull();
		Assertions.assertThat(isValidTimestampFormat(actualFiscalInfo.getDate()))
				.as(TextMessage.TIMESTAMP_PATTERN + actualFiscalInfo.getDate())
				.isTrue();
	}

	public static void iShopDocumentStatusAsserts(IShopDocumentFiscalized actual, IShopDocumentRequest expected) {

		Status actualStatus = actual.getStatus();
		Assertions.assertThat(actualStatus.getMessage()).isEqualTo("Document successfully completed with no callback");
		Assertions.assertThat(actualStatus.getFailureInfo()).isNull();
		Assertions.assertThat(Helper.isValidTimestampFormat(actualStatus.getTimeStatusChanged()))
				.as(TextMessage.TIMESTAMP_PATTERN + actualStatus.getTimeStatusChanged())
				.isTrue();

	}

	public static void iShopDocumentPaymentsAsserts(IShopDocumentFiscalized actual, IShopDocumentRequest expected) {
		Assertions.assertThat(actual.getPayments()).isEqualTo(expected.getMoneyPositions());
	}

	public static void apiV2DocIShopDocumentBadRequestAsserts(IShopDocumentBadResponse response) {
		Assertions.assertThat(Helper.isValidTimestampFormat(response.getTimestamp())).isTrue();
		Assertions.assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.getCode());
		Assertions.assertThat(response.getError()).isEqualTo(HttpStatus.BAD_REQUEST.getName());
		Assertions.assertThat(response.getPath()).isEqualTo("/fn/v2/doc");
	}

	public static double round(double value, int places) {
		return new BigDecimal(value)
				.setScale(places, RoundingMode.HALF_UP)
				.doubleValue();
	}

	public static boolean isValidTimestampFormat(String timestamp) {
		Pattern pattern = Pattern.compile("^\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}Z$");
		return pattern.matcher(timestamp).matches();
	}

	public static String extractDocumentType(String text) {
		Pattern pattern = Pattern.compile("^(.+?)\\s*№");
		Matcher matcher = pattern.matcher(text);
		if (matcher.find()) {
			return matcher.group(1).trim();
		}
		return null;
	}

	public static boolean isGuid(String guid) {
		return guid.matches("^[0-9a-fA-F]{8}(-[0-9a-fA-F]{4}){3}-[0-9a-fA-F]{12}$");
	}

	public static boolean isAtolTimestamp(String timestamp) {
		return timestamp.matches("^\\d{2}\\.\\d{2}\\.\\d{4} \\d{2}:\\d{2}:\\d{2}$");
	}

	public static String formatSmart(String value) {
		return new BigDecimal(value)
				.stripTrailingZeros()
				.toPlainString();
	}

	public static boolean isFilesIdentical(File file1, File file2) throws IOException {
		byte[] bytes1 = Files.readAllBytes(file1.toPath());
		byte[] bytes2 = Files.readAllBytes(file2.toPath());
		return Arrays.equals(bytes1, bytes2);
	}

	public static String extractParam(String url, String param) {
		Pattern pattern = Pattern.compile(param + "=([^&]+)");
		Matcher matcher = pattern.matcher(url);

		if (matcher.find()) {
			return matcher.group(1); // Возвращаем значение param
		}
		return null; // Если параметр не найден
	}
}
