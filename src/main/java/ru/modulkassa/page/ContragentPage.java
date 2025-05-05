package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;
import org.checkerframework.checker.units.qual.C;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;

public class ContragentPage extends BasePage {

    private static final SelenideElement h1 = $x("//h1[text()='Контрагенты']");
    private static final SelenideElement toggle = $x("//span[text()='Показывать только кассиров']/..");
    private static final SelenideElement contragentCounter = $x("//div[@class='table-caption__counter']");
    private static final SelenideElement title = $x("//div[text()='Контрагенты не заданы']");

    private static class Notification {

        private static final SelenideElement selectedDeleted
                = $x("//div[text()='Контрагенты успешно удалены']");
        private static final SelenideElement deleted =
                $x("//div[text()='Контрагент успешно удален']");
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

    public ContragentPage checkTitle() {
        Assertions.assertThat(h1.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public ContragentPage checkContragentCounter(Integer expectedContragentCount) {
        Assertions.assertThat(Integer.parseInt(contragentCounter.shouldHave(text(String.valueOf(expectedContragentCount)))
                .getText().split("")[0])).isEqualTo(expectedContragentCount);
        Assertions.assertThat(Table.raws.size() - 1).isEqualTo(expectedContragentCount);
        return this;
    }

    public ContragentPage switchToggle() {
        toggle.shouldBe(Condition.interactable).click();
        return this;
    }

    public String getContragentRoleFromRaw(Integer row) {
        return $x(String.format(Table.column, row + 1, 4)).shouldBe(Condition.visible).getText();
    }

    public ContragentPage clickChooseAllCheckBox() {
        Table.chooseAllCheckBox.shouldBe(Condition.interactable).click();
        return this;
    }

    public ContragentPage checkSelectedForDeleteCount(Integer expectedSelected) {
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

    public ContragentPage checkDeleteSelectedNotification() {
        Assertions.assertThat(Notification.selectedDeleted.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }

    public ContragentPage checkHasNoOneContragent() {
        Assertions.assertThat(title.shouldBe(Condition.visible).isDisplayed()).isTrue();
        return this;
    }
}
