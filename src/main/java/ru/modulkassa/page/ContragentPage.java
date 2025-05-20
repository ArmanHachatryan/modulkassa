package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import ru.modulkassa.common.constants.ContragentRole;

import java.util.Arrays;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;

public class ContragentPage extends BasePage {

    private static final SelenideElement h1 = $x("//h1[text()='Контрагенты']");
    private static final SelenideElement toggle = $x("//span[text()='Показывать только кассиров']/..");
    private static final SelenideElement counter = $x("//div[@class='table-caption__counter']");
    private static final SelenideElement title = $x("//div[text()='Контрагенты не заданы']");
    private static final SelenideElement addButton = $x("//button[text()='Добавить контрагента']");

    private static class Notification {

        private static final SelenideElement selectedDeleted
                = $x("//div[text()='Контрагенты успешно удалены']");
        private static final SelenideElement deleted =
                $x("//div[text()='Контрагент успешно удален']");
        private static final SelenideElement added =
                $x("//div[text()='Контрагент успешно сохранен']");
    }

    private static class Table {

        private static final ElementsCollection raws = $$x("//table/tbody/tr");
        private static final String column = "//table/tbody/tr[%s]/td[%s]";
        private static final SelenideElement searchField = $x("//input[@placeholder='Введите наименование']");
        private static final SelenideElement chooseAllCheckBox = $x("//label[@for='contragent-list-all']");
    }

    private static class SelectLayer {

        private static final SelenideElement deleteButton = $x("//a[text()='Удалить выделенные']");
        private static final SelenideElement count
                = $x("//span[text()='Выбрано контрагентов:']/following-sibling::span");
    }

    private static class DeleteLayer {

        private static final SelenideElement title = $x("//h1[text()='Удалить выбранных контрагентов?']");
        private static final SelenideElement text =
                $x("//p[text()='Контрагенты будут удалены из личного кабинета и станут недоступны на кассе']");
        private static final SelenideElement acceptButton = $x("//button[text()='Подтвердить']");
    }

    private static class Joyride {

        private static final SelenideElement close = $x("//button[@data-type='close']");
    }

    private static class AddForm {

        private static final String rolesCheckBox = "//span[text()='%s']";
        private static final SelenideElement title = $x("//h1[text()='Добавление контрагента']");
        private static final SelenideElement rolesTitle = $x("//span[text()='Роль контрагента']");
        private static final SelenideElement dataTitle = $x("//span[text()='Данные контрагента']");
        private static final SelenideElement nameDescription = $x("//div[contains(text(), 'Укажите')]");
        private static final SelenideElement passwordDescription =
                $x("//div[text()='Если не хотите указывать пароль, оставьте это поле пустым']");
        private static final SelenideElement nameField = $x("//div[text()='Наименование']/following-sibling::div/input");
        private static final SelenideElement passwordField = $x("//div[text()='Пароль']/following-sibling::div/input");
        private static final SelenideElement positionField = $x("//div[text()='Должность']/following-sibling::div/input");
        private static final SelenideElement INNField = $x("//div[text()='ИНН']/following-sibling::div/input");
        private static final SelenideElement statusButtonActive =
                $x("//div[text()='Статус']/following-sibling::div//label[text()='Активный']");
        private static final SelenideElement statusButtonDisabled =
                $x("//div[text()='Статус']/following-sibling::div//label[text()='Неактивный']");
        private static final SelenideElement KPPField = $x("//div[text()='КПП']/following-sibling::div/input");
        private static final SelenideElement addressField = $x("//div[text()='Адрес']/following-sibling::div/input");
        private static final SelenideElement phoneField = $x("//div[text()='Телефон']/following-sibling::div/input");
        private static final SelenideElement saveButton = $x("//button[text()='Сохранить']");
        private static final SelenideElement canselButton = $x("//a[text()='Отмена']");
    }

    public ContragentPage checkTitle() {
        Assertions.assertThat(h1.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public ContragentPage checkCounter(int expectedContragentCount) {
        Assertions.assertThat(Integer.parseInt(counter.shouldHave(text(String.valueOf(expectedContragentCount)))
                .getText().split("")[0])).isEqualTo(expectedContragentCount);
        Assertions.assertThat(Table.raws.size() - 1).isEqualTo(expectedContragentCount);
        return this;
    }

    public ContragentPage switchToggle() {
        toggle.shouldBe(Condition.interactable).click();
        return this;
    }

    public String getContragentRoleFromRaw(int row) {
        return $x(String.format(Table.column, row + 1, 4)).shouldBe(Condition.visible).getText();
    }

    public ContragentPage clickChooseAllCheckBox() {
        Table.chooseAllCheckBox.shouldBe(Condition.interactable).click();
        return this;
    }

    public ContragentPage checkSelectedForDeleteCount(int expectedSelected) {
        Assertions.assertThat(SelectLayer.count.shouldBe(Condition.visible).getText())
                .isEqualTo(String.valueOf(expectedSelected));
        return this;
    }

    public ContragentPage clickDeleteSelectedButton() {
        ContragentPage.SelectLayer.deleteButton.shouldBe(Condition.interactable).click();
        return this;
    }

    public ContragentPage clickAcceptDeleteButton() {
        ContragentPage.DeleteLayer.acceptButton.shouldBe(Condition.interactable).click();
        return this;
    }

    public ContragentPage checkNotificationAfterDeleteSelectedContragent() {
        Assertions.assertThat(Notification.selectedDeleted.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public ContragentPage checkHasNoOneContragent() {
        Assertions.assertThat(title.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public ContragentPage closeJoyride() {
        Joyride.close.click();
        return this;
    }

    public ContragentPage clickAddContragentButton() {
        addButton.click();
        return this;
    }

    public ContragentPage chooseContragentRole(ContragentRole... contragentRoles) {
        Arrays.stream(contragentRoles)
                .map(x -> $x(String.format(AddForm.rolesCheckBox, x.getRuName())))
                .forEach(x -> x.shouldBe(Condition.interactable).click());
        return this;
    }

    public ContragentPage checkAddLayerText() {
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(AddForm.title.shouldBe(Condition.visible).isDisplayed()).isTrue();
            softly.assertThat(AddForm.rolesTitle.shouldBe(Condition.visible).isDisplayed()).isTrue();
            softly.assertThat(AddForm.dataTitle.shouldBe(Condition.visible).isDisplayed()).isTrue();
            softly.assertThat(AddForm.nameDescription.shouldBe(Condition.visible).isDisplayed()).isTrue();
            softly.assertThat(AddForm.nameDescription.getText()).isEqualTo(
                    "Укажите реальные имя и фамилию — будут выводиться на чеке в графе «Кассир»");
            softly.assertThat(AddForm.passwordDescription.shouldBe(Condition.visible).isDisplayed()).isTrue();
        });
        return this;
    }

    public ContragentPage inputNameField(String contragentName) {
        AddForm.nameField.setValue(contragentName);
        return this;
    }

    public ContragentPage inputPasswordField(String password) {
        AddForm.passwordField.setValue(password);
        return this;
    }

    public ContragentPage inputPositionField(String position) {
        AddForm.positionField.setValue(position);
        return this;
    }

    public ContragentPage inputINNField(String INN) {
        AddForm.INNField.setValue(INN);
        return this;
    }

    public ContragentPage inputKPPField(String kpp) {
        AddForm.KPPField.setValue(kpp);
        return this;
    }

    public ContragentPage inputAddressField(String address) {
        AddForm.addressField.setValue(address);
        return this;
    }

    public ContragentPage inputPhoneField(String phone) {
        AddForm.phoneField.setValue(phone);
        return this;
    }

    public ContragentPage clickSaveButton() {
        AddForm.saveButton.click();
        return this;
    }

    public ContragentPage checkNotificationAfterAddContragent() {
        Assertions.assertThat(Notification.added.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }
}
