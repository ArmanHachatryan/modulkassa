package ru.modulkassa.apiFixture;

import ru.modulkassa.apiDto.iShopDocument.CorrectionInfo;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.apiDto.iShopDocument.InventPosition;
import ru.modulkassa.apiDto.iShopDocument.MoneyPosition;
import ru.modulkassa.common.constants.Measure;
import ru.modulkassa.common.constants.PaymentObject;
import ru.modulkassa.common.constants.VatTag;
import ru.modulkassa.util.FakerDataGenerator;
import ru.modulkassa.util.Helper;

import java.util.ArrayList;
import java.util.List;

public class IShopDocumentFixture {

	public static IShopDocumentRequest getIShopDocumentCheque() {
		String docType = FakerDataGenerator.generateChequeDocType().name();
		String taxMode = FakerDataGenerator.generateTaxMode().name();
		List<InventPosition> inventPositionsArray = getInventPositions(FakerDataGenerator.generateDigit());
		List<MoneyPosition> moneyPositionArrayList = getMoneyPositions(inventPositionsArray);

		return IShopDocumentRequest.builder()
				.id(FakerDataGenerator.generateGUID())
				.docNum(FakerDataGenerator.generateGUID())
				.docType(docType)
				.checkoutDateTime(FakerDataGenerator.generateCurrentIsoTimestamp())
				.email(FakerDataGenerator.generateEmail())
				.printReceipt(FakerDataGenerator.generateBoolean())
				.cashierName(FakerDataGenerator.generateUserFullName())
				.taxMode(taxMode)
				.inventPositions(inventPositionsArray)
				.moneyPositions(moneyPositionArrayList)
				.build();
	}

	public static IShopDocumentRequest getIShopDocumentChequeCorrection() {
		String docType = FakerDataGenerator.generateChequeCorrectionDocType().name();
		CorrectionInfo correctionInfo = getCorrectionInfo();
		IShopDocumentRequest document = getIShopDocumentCheque();
		document.setDocType(docType);
		document.setCorrectionInfo(correctionInfo);
		return document;
	}

	public static CorrectionInfo getCorrectionInfo() {
		String reason = FakerDataGenerator.generateReason().name();
		String fiscalSign = FakerDataGenerator.generateBoolean()
				? FakerDataGenerator.generateFiscalSign() : null;

		return CorrectionInfo.builder()
				.documentDate(FakerDataGenerator.generateCurrentIsoTimestamp())
				.documentNum(FakerDataGenerator.generateDocumentNum())
				.reason(reason)
				.fiscalSign(fiscalSign)
				.build();
	}

	public static InventPosition getInventPosition() {
		return InventPosition.builder()
				.barcode(FakerDataGenerator.generateBarcode())
				.name(FakerDataGenerator.generateItemName())
				.measure(FakerDataGenerator.generateEnumValue(Measure.class).name())
				.price(FakerDataGenerator.generatePrice())
				.quantity(FakerDataGenerator.generateWholeQuantity())
				.vatTag(FakerDataGenerator.generateEnumValue(VatTag.class).getValue())
				.paymentObject(FakerDataGenerator.generateEnumValue(PaymentObject.class).name())
				.paymentMethod(FakerDataGenerator.generatePaymentMethod().name())
				.agentInfo(null)
				.supplierInfo(null)
				.build();
	}

	public static List<InventPosition> getInventPositions(int inventCount) {
		List<InventPosition> inventPositionArrayList = new ArrayList<>();
		for (int i = 0; i < inventCount; i++) {
			inventPositionArrayList.add(getInventPosition());
		}
		return inventPositionArrayList;
	}

	public static List<MoneyPosition> getMoneyPositions(List<InventPosition> inventPositionArray) {
		List<MoneyPosition> moneyPositions = new ArrayList<>();
		double sum = 0.0;
		for (var inventPosition : inventPositionArray) {
			sum += inventPosition.getPrice() * inventPosition.getQuantity();
		}
		sum = Helper.round(sum, 2);

		MoneyPosition moneyPosition = getMoneyPosition(sum);
		moneyPositions.add(moneyPosition);
		return moneyPositions;
	}

	private static MoneyPosition getMoneyPosition(double sum) {
		return MoneyPosition.builder()
				.sum(sum)
				.paymentType(FakerDataGenerator.generatePaymentType().name())
				.build();
	}
}
