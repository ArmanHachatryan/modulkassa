package ru.modulkassa.page.discount;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;
import ru.modulkassa.page.MainNavigation;

import static com.codeborne.selenide.Selenide.$x;

public class DiscountPage extends MainNavigation {

	private static final SelenideElement h1 = $x("//h1[text()='Скидки']");
	private static final SelenideElement title = $x("//div[text()='Скидки не созданы']");
	private static final SelenideElement text = $x("//div[text()='Скидка применяется ко всему чеку на кассе']");
	private static final SelenideElement addDiscountButton = $x("//button[text()='Добавить скидку']");

	public DiscountPageAddLayer clickAddDiscountButton() {
		addDiscountButton.shouldBe(Condition.interactable).click();
		return new DiscountPageAddLayer();
	}

	public DiscountPage noOneDiscountIsDisplayed() {
		Boolean result = h1.shouldBe(Condition.visible).isDisplayed()
				& title.shouldBe(Condition.visible).isDisplayed()
				& text.shouldBe(Condition.visible).isDisplayed();
		Assertions.assertThat(result).isTrue();
		return this;
	}

	public DiscountPageTable goToTable() {
		return new DiscountPageTable();
	}

	public DiscountPage addNotifyIsDisplayed() {
		Assertions.assertThat(Notification.add.should(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	public DiscountPage deleteNotifyIsDisplayed() {
		Assertions.assertThat(Notification.delete.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	public DiscountPage editNotifyIsDisplayed() {
		Assertions.assertThat(Notification.edit.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	public DiscountPage deleteSelectedNotifyIsDisplayed() {
		Assertions.assertThat(Notification.deleteSelected.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	private static class Notification {

		private static final SelenideElement delete = $x("//div[text()='Скидка успешно удалена']");
		private static final SelenideElement add = $x("//div[text()='Данные сохранены']");
		private static final SelenideElement edit = $x("//div[text()='Данные обновлены']");
		private static final SelenideElement deleteSelected = $x("//div[text()='Скидки успешно удалены']");
	}
}
