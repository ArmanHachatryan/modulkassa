package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;
import ru.modulkassa.common.constants.*;

import static com.codeborne.selenide.Selenide.$x;

public class CreateChequePage extends DocumentPage{

    private final SelenideElement createChequeButton = $x("//button[text()='Создать чек']");
    private final SelenideElement successNotification = $x("//div[text()='Чек создан']");

    private static class Form {

        private final static SelenideElement title = $x("//h1");
        private final static String field = "//div[text()='%s']/following-sibling::*";
        private final static String list = "//div[text()='%s']";
        private final static SelenideElement saveButton = $x("//button[text()='Сохранить']");
        private final static SelenideElement checkCorrectionCheckBox = $x("//span[text()='Чек коррекции']");
    }

    private static class Table {

        private final static SelenideElement inventNameField = $x("(//table/tbody/tr/td)[1]");
    }

    public CreateChequePage clickCreateChequeButton() {
        createChequeButton.click();
        return this;
    }

    public String getTitle() {
        return Form.title.getText();
    }

    public CreateChequePage chooseCheckType(CheckDocType docType) {
        $x(String.format(Form.field, "Тип чека")).click();
        $x(String.format(Form.list, docType.getRuCheckName())).click();
        return this;
    }

    public CreateChequePage choosePaymentType(PaymentType paymentType) {
        $x(String.format(Form.field, "Способ оплаты")).click();
        $x(String.format(Form.list, paymentType.getRuName())).click();
        return this;
    }

    public CreateChequePage choosePaymentMethod(PaymentMethod paymentMethod) {
        $x(String.format(Form.field, "Признак расчета")).click();
        $x(String.format(Form.list, paymentMethod.getRuName())).click();
        return this;
    }

    public CreateChequePage inputPhoneNumberOrEmail(String phoneNumberOrEmail) {
        $x(String.format(Form.field, "Телефон или почта покупателя")).setValue(phoneNumberOrEmail);
        return this;
    }

    public CreateChequePage inputCashierName(String cashierName) {
        $x(String.format(Form.field, "ФИО кассира")).setValue(cashierName);
        return this;
    }

    public CreateChequePage chooseTaxMode(TaxMode taxMode) {
        $x(String.format(Form.field, "СНО")).click();
        $x(String.format(Form.list, taxMode.getRuName())).click();
        return this;
    }

    public CreateChequePage clickCheckCorrectionCheckbox() {
        Form.checkCorrectionCheckBox.click();
        return this;
    }

    public CreateChequePage chooseReason(Reason reason) {
        $x(String.format(Form.field, "Тип коррекции")).click();
        $x(String.format(Form.list, reason.getRuName())).click();
        return this;
    }

    public CreateChequePage inputDocumentDate(String DocumentDate) {
        $x(String.format(Form.field, "Дата совершения расчета")).setValue(DocumentDate);
        return this;
    }

    public CreateChequePage inputDocumentNum(String documentNum) {
        $x(String.format(Form.field, "Номер документа основания коррекции")).setValue(documentNum);
        return this;
    }

    public CreateChequePage inputFiscalSign(String fiscalSign) {
        $x(String.format(Form.field, "Номер фискального признака документа")).setValue(fiscalSign);
        return this;
    }

    public CreateChequePage chooseInventDemo(int inventNumber) {
        Table.inventNameField.click();
        $x(String.format("(//div[@class='Select-option'])[%s]", inventNumber)).click();
        return this;
    }

    public CreateChequePage clickSaveButton() {
        Form.saveButton.click();
        return this;
    }

    public CreateChequePage successCreatingChequeNotificationIsDisplayed() {
        Boolean result = successNotification.shouldBe(Condition.visible).isDisplayed();
        Assertions.assertThat(result).isTrue();
        return this;
    }
}
