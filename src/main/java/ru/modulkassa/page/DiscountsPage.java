package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;

import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;

public class DiscountsPage extends BasePage {
    private static final SelenideElement h1 = $x("//h1[text()='Скидки']");
    private static final SelenideElement title = $x("//div[text()='Скидки не созданы']");
    private static final SelenideElement underTitleText = $x("//div[text()='Скидка применяется ко всему чеку на кассе']");
    private static final SelenideElement addDiscountButton = $x("//button[text()='Добавить скидку']");
    private static final SelenideElement successAddDiscountNotification = $x("//div[text()='Данные сохранены']");
    private static final SelenideElement successEditDiscountNotification = $x("//div[text()='Данные обновлены']");


    private class SelectedLayer {
        private static final SelenideElement deleteSelectedButton = $x("//a[text()='Удалить выделенные']");
        private static final SelenideElement selectedCount
                = $x("//span[text()='Выбрано скидок:']/following-sibling::span");
        private static final SelenideElement successDeleteSelectedDiscountNotification
                = $x("//div[text()='Скидки успешно удалены']");
    }

    private class Layer {
        private static final SelenideElement h1Create = $x("//h1[text()='Создание скидки']");
        private static final SelenideElement h1Edit = $x("//h1[text()='Редактирование скидки']");
        private static final SelenideElement discountNameField = $x("//div[text()='Наименование']/following-sibling::div/input");
        private static final SelenideElement discountSizeField = $x("//div[text()='Размер, %']/following-sibling::div/input");
        private static final SelenideElement saveButton = $x("//button[text()='Сохранить']");
        private static final SelenideElement canselButton = $x("//a[text()='Отмена']");
        private static final SelenideElement deleteButton = $x("//a[text()='Удалить']");

    }

    private class DeleteLayer {
        private static final SelenideElement title = $x("//h1[text()='Удалить скидку?']");
        private static final SelenideElement text =
                $x("//p[text()='Скидка будет удалена из личного кабинета и станет недоступна на кассе']");
        private static final SelenideElement acceptDeleteButton = $x("//button[text()='Подтвердить']");
        private static final SelenideElement successDeleteDiscountNotification =
                $x("//div[text()='Скидка успешно удалена']");
    }

    private class Table {
        private static final String column = "(//table/tbody/tr[%s]/td)[%s]";
        private static final ElementsCollection raws = $$x("//table/tbody/tr");
        private static final SelenideElement chooseAllCheckBox = $x("(//i)[1]");
        private static final SelenideElement searchField = $x("//input[@placeholder='Введите название скидки']");
    }

    public DiscountsPage checkHasNoOneDiscount() {
        Boolean result = h1.shouldBe(Condition.visible).isDisplayed()
                & title.shouldBe(Condition.visible).isDisplayed()
                & underTitleText.shouldBe(Condition.visible).isDisplayed();
        Assertions.assertThat(result).isTrue();
        return this;
    }

    public DiscountsPage clickAddDiscountButton() {
        addDiscountButton.shouldBe(Condition.interactable).click();
        return this;
    }

    public DiscountsPage titleOnLayerIsDisplayed() {
        Assertions.assertThat(Layer.h1Create.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage inputDiscountName(String discountName) {
        Layer.discountNameField.setValue(discountName);
        return this;
    }

    public DiscountsPage inputDiscountSize(String discountSize) {
        Layer.discountSizeField.setValue(discountSize);
        return this;
    }

    public DiscountsPage clickSaveButton() {
        Layer.saveButton.click();
        return this;
    }

    public DiscountsPage checkAddDiscountNotificationIsDisplayed() {
        Assertions.assertThat(successAddDiscountNotification.should(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public String getDiscountCheckBoxFromRow(Integer row) {
        return $x(String.format(Table.column, row + 1, 1)).shouldBe(Condition.visible).getText();
    }

    public String getDiscountCodeFromRow(Integer row) {
        return $x(String.format(Table.column, row + 1, 2)).shouldBe(Condition.visible).getText();
    }

    public String getDiscountNameFromRow(Integer row) {
        return $x(String.format(Table.column, row + 1, 3)).shouldBe(Condition.visible).getText();
    }

    public String getDiscountSizeFromRow(Integer row) {
        return $x(String.format(Table.column, row + 1, 4)).shouldBe(Condition.visible).getText();
    }

    public Integer getCountRaw() {
        return Table.raws.size() - 1;
    }

    public DiscountsPage clickDiscountRaw(Integer raw) {
        Table.raws.get(raw).shouldBe(Condition.visible).click();
        return this;
    }

    public DiscountsPage clickDeleteDiscountButton() {
        Layer.deleteButton.click();
        return this;
    }

    public DiscountsPage checkDeleteWarningText() {
        Assertions.assertThat(DeleteLayer.title.isDisplayed()).isTrue();
        Assertions.assertThat(DeleteLayer.text.isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage clickAcceptDeleteButton() {
        DeleteLayer.acceptDeleteButton.shouldBe(Condition.interactable).click();
        return this;
    }

    public DiscountsPage checkDeleteNotificationIsDisplayed() {
        Assertions.assertThat(DeleteLayer.successDeleteDiscountNotification.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage checkEditLayerTitle() {
        Assertions.assertThat(Layer.h1Edit.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage checkEditNotificationIsDisplayed() {
        Assertions.assertThat(successEditDiscountNotification.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage clearFormData() {
        Layer.discountNameField.clear();
        Layer.discountSizeField.clear();
        return this;
    }

    public DiscountsPage clickChooseAllCheckBox() {
        Table.chooseAllCheckBox.shouldBe(Condition.enabled).click();
        return this;
    }

    public DiscountsPage clickDeleteSelectedButton() {
        SelectedLayer.deleteSelectedButton.shouldBe(Condition.interactable).click();
        return this;
    }

    public DiscountsPage checkSelectedForDeleteCount(Integer selected) {
        Assertions.assertThat(SelectedLayer.selectedCount.shouldBe(Condition.visible).getText())
                .isEqualTo(String.valueOf(selected));
        return this;
    }

    public DiscountsPage checkDeleteSelectedDiscountNotificationIsDisplayed() {
        Assertions.assertThat(SelectedLayer.successDeleteSelectedDiscountNotification.shouldBe(Condition.visible)
                .isDisplayed()).isTrue();
        return this;
    }

    public DiscountsPage inputSearchField(String discountName) {
        Table.searchField.click();
        Table.searchField.setValue(discountName);
        return this;
    }
}
