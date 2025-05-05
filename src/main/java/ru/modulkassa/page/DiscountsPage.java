package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;

public class DiscountsPage extends BasePage {

    private static final SelenideElement h1 = $x("//h1[text()='Скидки']");
    private static final SelenideElement title = $x("//div[text()='Скидки не созданы']");
    private static final SelenideElement text = $x("//div[text()='Скидка применяется ко всему чеку на кассе']");
    private static final SelenideElement addDiscountButton = $x("//button[text()='Добавить скидку']");
    private static final SelenideElement counter = $x("//div[@class='table-caption__counter']");


    private static class SelectLayer {

        private static final SelenideElement deleteSelectedButton = $x("//a[text()='Удалить выделенные']");
        private static final SelenideElement selectedCount
                = $x("//span[text()='Выбрано скидок:']/following-sibling::span");
    }

    private static class CreateLayer {

        private static final SelenideElement createTitleText = $x("//h1[text()='Создание скидки']");
        private static final SelenideElement editTitleText = $x("//h1[text()='Редактирование скидки']");
        private static final SelenideElement discountNameField = $x("//div[text()='Наименование']/following-sibling::div/input");
        private static final SelenideElement discountSizeField = $x("//div[text()='Размер, %']/following-sibling::div/input");
        private static final SelenideElement saveButton = $x("//button[text()='Сохранить']");
        private static final SelenideElement canselButton = $x("//a[text()='Отмена']");
        private static final SelenideElement deleteButton = $x("//a[text()='Удалить']");

    }

    private static class DeleteLayer {

        private static final SelenideElement title = $x("//h1[text()='Удалить скидку?']");
        private static final SelenideElement text =
                $x("//p[text()='Скидка будет удалена из личного кабинета и станет недоступна на кассе']");
        private static final SelenideElement acceptButton = $x("//button[text()='Подтвердить']");

    }

    private static class Table {

        private static final String column = "(//table/tbody/tr[%s]/td)[%s]";
        private static final ElementsCollection raws = $$x("//table/tbody/tr");
        private static final SelenideElement chooseAllCheckBox = $x("(//i)[1]");
        private static final SelenideElement searchField = $x("//input[@placeholder='Введите название скидки']");
    }

    private static class Notification {

        private static final SelenideElement delete = $x("//div[text()='Скидка успешно удалена']");
        private static final SelenideElement add = $x("//div[text()='Данные сохранены']");
        private static final SelenideElement edit = $x("//div[text()='Данные обновлены']");
        private static final SelenideElement deleteSelected = $x("//div[text()='Скидки успешно удалены']");

    }

    public DiscountsPage checkHasNoOneDiscount() {
        Boolean result = h1.shouldBe(Condition.visible).isDisplayed()
                & title.shouldBe(Condition.visible).isDisplayed()
                & text.shouldBe(Condition.visible).isDisplayed();
        Assertions.assertThat(result).isTrue();
        return this;
    }

    public DiscountsPage clickAddDiscountButton() {
        addDiscountButton.shouldBe(Condition.interactable).click();
        return this;
    }

    public DiscountsPage titleOnLayerIsDisplayed() {
        Assertions.assertThat(CreateLayer.createTitleText.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage inputDiscountName(String discountName) {
        CreateLayer.discountNameField.setValue(discountName);
        return this;
    }

    public DiscountsPage inputDiscountSize(String discountSize) {
        CreateLayer.discountSizeField.setValue(discountSize);
        return this;
    }

    public DiscountsPage clickSaveButton() {
        CreateLayer.saveButton.click();
        return this;
    }

    public DiscountsPage checkAddDiscountNotificationIsDisplayed() {
        Assertions.assertThat(Notification.add.should(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public String getDiscountCheckBoxFromRow(int row) {
        return $x(String.format(Table.column, row + 1, 1)).shouldBe(Condition.visible).getText();
    }

    public String getDiscountCodeFromRow(int row) {
        return $x(String.format(Table.column, row + 1, 2)).shouldBe(Condition.visible).getText();
    }

    public String getDiscountNameFromRow(int row) {
        return $x(String.format(Table.column, row + 1, 3)).shouldBe(Condition.visible).getText();
    }

    public String getDiscountSizeFromRow(int row) {
        return $x(String.format(Table.column, row + 1, 4)).shouldBe(Condition.visible).getText();
    }

    public DiscountsPage checkCounter(int expectedCount) {
        Assertions.assertThat(Integer.parseInt(counter.shouldHave(text(String.valueOf(expectedCount)))
                .getText().split("")[0])).isEqualTo(expectedCount);
        Assertions.assertThat(Table.raws.size() - 1).isEqualTo(expectedCount);
        return this;
    }

    public DiscountsPage clickDiscountRaw(int raw) {
        Table.raws.get(raw).shouldBe(Condition.visible).click();
        return this;
    }

    public DiscountsPage clickDeleteDiscountButton() {
        CreateLayer.deleteButton.click();
        return this;
    }

    public DiscountsPage checkDeleteWarningText() {
        Assertions.assertThat(DeleteLayer.title.isDisplayed()).isTrue();
        Assertions.assertThat(DeleteLayer.text.isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage clickAcceptDeleteButton() {
        DeleteLayer.acceptButton.shouldBe(Condition.interactable).click();
        return this;
    }

    public DiscountsPage checkDeleteNotificationIsDisplayed() {
        Assertions.assertThat(Notification.delete.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage checkEditLayerTitle() {
        Assertions.assertThat(CreateLayer.editTitleText.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage checkEditNotificationIsDisplayed() {
        Assertions.assertThat(Notification.edit.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage clearFormData() {
        CreateLayer.discountNameField.clear();
        CreateLayer.discountSizeField.clear();
        return this;
    }

    public DiscountsPage clickChooseAllCheckBox() {
        Table.chooseAllCheckBox.shouldBe(Condition.interactable).click();
        return this;
    }

    public DiscountsPage clickDeleteSelectedButton() {
        SelectLayer.deleteSelectedButton.shouldBe(Condition.interactable).click();
        return this;
    }

    public DiscountsPage checkSelectedForDeleteCount(Integer selected) {
        Assertions.assertThat(SelectLayer.selectedCount.shouldBe(Condition.visible).getText())
                .isEqualTo(String.valueOf(selected));
        return this;
    }

    public DiscountsPage checkDeleteSelectedDiscountNotificationIsDisplayed() {
        Assertions.assertThat(Notification.deleteSelected.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage inputSearchField(String discountName) {
        Table.searchField.click();
        Table.searchField.setValue(discountName);
        return this;
    }
}
