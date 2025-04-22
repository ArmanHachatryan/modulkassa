package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import ru.modulkassa.common.constants.CheckDocType;
import ru.modulkassa.common.constants.PaymentMethod;
import ru.modulkassa.common.constants.PaymentType;
import ru.modulkassa.common.constants.TaxMode;
import ru.modulkassa.util.FakerUtil;

import static com.codeborne.selenide.Selenide.$x;

public class CreateChequePage extends DocumentPage{

    private final SelenideElement createChequeButton = $x("//button[text()='Создать чек']");
    private final SelenideElement successNotification = $x("//div[text()='Чек создан']");

    private class Form {

        private final static SelenideElement title = $x("//h1");
        private final static String field = "//div[text()='%s']/following-sibling::*";
        private final static String chequeType = "//div[text()='%s']";
        private final static SelenideElement saveButton = $x("//button[text()='Сохранить']");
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
        $x(String.format(Form.chequeType, docType.getRuCheckName())).click();
        return this;
    }

    public CreateChequePage choosePaymentType(PaymentType paymentType) {
        $x(String.format(Form.field, "Способ оплаты")).click();
        $x(String.format(Form.chequeType, paymentType.getRuName())).click();
        return this;
    }

    public CreateChequePage choosePaymentMethod(PaymentMethod paymentMethod) {
        $x(String.format(Form.field, "Признак расчета")).click();
        $x(String.format(Form.chequeType, paymentMethod.getRuName())).click();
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
        $x(String.format(Form.chequeType, taxMode.getRuName())).click();
        return this;
    }

    private class Table {
        private final static SelenideElement inventNameField = $x("(//table/tbody/tr/td)[1]");
    }

    public CreateChequePage chooseInventDemo(Integer inventNumber) {
        Table.inventNameField.click();
        $x(String.format("(//div[@class='Select-option'])[%s]", inventNumber)).click();
        return this;
    }

    public CreateChequePage setRandomChequeBody() {
        choosePaymentType(FakerUtil.generateRandomEnumValue(PaymentType.class));
        choosePaymentMethod(FakerUtil.generateRandomEnumValue(PaymentMethod.class));
        inputPhoneNumberOrEmail(FakerUtil.generateRandomEmail());
        inputCashierName(FakerUtil.generateRandomUserFullName());
        chooseTaxMode(FakerUtil.generateRandomEnumValue(TaxMode.class));
        chooseInventDemo(FakerUtil.generateRandomIntegerBetween1_9());
        return this;
    }

    public CreateChequePage clickSaveButton() {
        Form.saveButton.click();
        return this;
    }

    public Boolean successNotificationIsDisplayed() {
        return successNotification.shouldBe(Condition.visible).isDisplayed();
    }
}
