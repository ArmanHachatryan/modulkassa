package ru.modulkassa.page.createCheque;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;
import ru.modulkassa.common.constants.DocType;
import ru.modulkassa.common.constants.PaymentMethod;
import ru.modulkassa.common.constants.PaymentType;
import ru.modulkassa.common.constants.Reason;
import ru.modulkassa.common.constants.TaxMode;
import ru.modulkassa.util.FakerDataGenerator;

import static com.codeborne.selenide.Selenide.$x;

public class CreateChequePageAddLayer {

	private final static SelenideElement title = $x("//h1[text()='Создание чека']");
	private final static String field = "//div[text()='%s']/following-sibling::*";
	private final static String list = "//div[text()='%s']";
	private final static SelenideElement saveButton = $x("//button[text()='Сохранить']");
	private final static SelenideElement checkCorrectionCheckBox = $x("//span[text()='Чек коррекции']");

	public CreateChequePageAddLayer titleIsDisplayed() {
		Assertions.assertThat(title.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	public CreateChequePageAddLayer chooseCheckType(DocType docType) {
		$x(String.format(CreateChequePageAddLayer.field, "Тип чека")).click();
		$x(String.format(CreateChequePageAddLayer.list, docType.getRuName())).click();
		return this;
	}

	public CreateChequePageAddLayer choosePaymentType(PaymentType paymentType) {
		$x(String.format(CreateChequePageAddLayer.field, "Способ оплаты")).click();
		$x(String.format(CreateChequePageAddLayer.list, paymentType.getRuName())).click();
		return this;
	}

	public CreateChequePageAddLayer choosePaymentMethod(PaymentMethod paymentMethod) {
		$x(String.format(CreateChequePageAddLayer.field, "Признак расчета")).click();
		$x(String.format(CreateChequePageAddLayer.list, paymentMethod.getRuName())).click();
		return this;
	}

	public CreateChequePageAddLayer inputPhoneNumberOrEmail(String phoneNumberOrEmail) {
		$x(String.format(CreateChequePageAddLayer.field, "Телефон или почта покупателя")).setValue(phoneNumberOrEmail);
		return this;
	}

	public CreateChequePageAddLayer inputCashierName(String cashierName) {
		$x(String.format(CreateChequePageAddLayer.field, "ФИО кассира")).setValue(cashierName);
		return this;
	}

	public CreateChequePageAddLayer chooseTaxMode(TaxMode taxMode) {
		$x(String.format(CreateChequePageAddLayer.field, "СНО")).click();
		$x(String.format(CreateChequePageAddLayer.list, taxMode.getRuName())).click();
		return this;
	}

	public CreateChequePageAddLayer clickCheckCorrectionCheckbox() {
		CreateChequePageAddLayer.checkCorrectionCheckBox.click();
		return this;
	}

	public CreateChequePageAddLayer chooseReason(Reason reason) {
		$x(String.format(CreateChequePageAddLayer.field, "Тип коррекции")).click();
		$x(String.format(CreateChequePageAddLayer.list, reason.getRuName())).click();
		return this;
	}

	public CreateChequePageAddLayer inputDocumentDate(String DocumentDate) {
		$x(String.format(CreateChequePageAddLayer.field, "Дата совершения расчета")).setValue(DocumentDate);
		return this;
	}

	public CreateChequePageAddLayer inputDocumentNum(String documentNum) {
		$x(String.format(CreateChequePageAddLayer.field, "Номер документа основания коррекции")).setValue(documentNum);
		return this;
	}

	public CreateChequePageAddLayer inputFiscalSign(String fiscalSign) {
		$x(String.format(CreateChequePageAddLayer.field, "Номер фискального признака документа")).setValue(fiscalSign);
		return this;
	}

	public CreateChequePageAddLayer chooseInventDemo(int inventNumber) {
		InventTable.inventNameField.click();
		$x(String.format("(//div[@class='Select-option'])[%s]", inventNumber)).click();
		return this;
	}

	public CreateChequePage clickSaveButton() {
		CreateChequePageAddLayer.saveButton.click();
		return new CreateChequePage();
	}

	public CreateChequePageAddLayer fillFormCheque(DocType docType) {
		chooseCheckType(docType);
		choosePaymentType(FakerDataGenerator.generatePaymentType());
		choosePaymentMethod(FakerDataGenerator.generatePaymentMethod());
		inputPhoneNumberOrEmail(FakerDataGenerator.generateEmail());
		inputCashierName(FakerDataGenerator.generateUserFullName());
		chooseTaxMode(FakerDataGenerator.generateTaxMode());
		chooseInventDemo(FakerDataGenerator.generateDigit());
		return this;
	}

	public CreateChequePageAddLayer fillFormCorrection(DocType docType) {
		fillFormCheque(docType);
		clickCheckCorrectionCheckbox();
		chooseReason(FakerDataGenerator.generateReason());
		inputDocumentDate(FakerDataGenerator.generateDocumentDate());
		inputDocumentNum(FakerDataGenerator.generateDocumentNum());
		inputFiscalSign(FakerDataGenerator.generateFiscalSign());
		return this;
	}

	private static class InventTable {

		private final static SelenideElement inventNameField = $x("(//table/tbody/tr/td)[1]");
	}
}
