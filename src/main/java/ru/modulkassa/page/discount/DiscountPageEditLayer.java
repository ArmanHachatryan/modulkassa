package ru.modulkassa.page.discount;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;

import static com.codeborne.selenide.Selenide.$x;

public class DiscountPageEditLayer extends DiscountPageAddLayer {

	private static final SelenideElement title = $x("//h1[text()='Редактирование скидки']");
	private static final SelenideElement deleteButton = $x("//a[text()='Удалить']");

	@Override
	public DiscountPageAddLayer titleIsDisplayed() {
		Assertions.assertThat(title.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	public DiscountPageDeleteLayer clickDeleteDiscountButton() {
		deleteButton.click();
		return new DiscountPageDeleteLayer();
	}
}
