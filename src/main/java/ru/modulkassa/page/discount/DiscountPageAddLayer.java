package ru.modulkassa.page.discount;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;

import static com.codeborne.selenide.Selenide.$x;

public class DiscountPageAddLayer {

	protected static final SelenideElement discountNameField = $x("//div[text()='Наименование']/following-sibling::div/input");
	protected static final SelenideElement discountSizeField = $x("//div[text()='Размер, %']/following-sibling::div/input");
	protected static final SelenideElement saveButton = $x("//button[text()='Сохранить']");
	private static final SelenideElement title = $x("//h1[text()='Создание скидки']");

	public DiscountPageAddLayer titleIsDisplayed() {
		Assertions.assertThat(title.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	public DiscountPageAddLayer inputDiscountName(String discountName) {
		discountNameField.setValue(discountName);
		return this;
	}

	public DiscountPageAddLayer inputDiscountSize(String discountSize) {
		discountSizeField.setValue(discountSize);
		return this;
	}

	public DiscountPage clickSaveButton() {
		saveButton.click();
		return new DiscountPage();
	}
}
