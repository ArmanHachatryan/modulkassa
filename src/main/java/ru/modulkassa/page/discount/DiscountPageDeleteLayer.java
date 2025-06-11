package ru.modulkassa.page.discount;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;

import static com.codeborne.selenide.Selenide.$x;

public class DiscountPageDeleteLayer {

	private static final SelenideElement acceptButton = $x("//button[text()='Подтвердить']");
	private static final SelenideElement deleteText =
			$x("//p[text()='Скидка будет удалена из личного кабинета и станет недоступна на кассе']");
	private static final SelenideElement deleteTitle = $x("//h1[text()='Удалить скидку?']");

	public DiscountPage clickAcceptDeleteButton() {
		acceptButton.shouldBe(Condition.interactable).click();
		return new DiscountPage();
	}

	public DiscountPageDeleteLayer deleteWarningIsDisplayed() {
		Assertions.assertThat(deleteTitle.shouldBe(Condition.visible).isDisplayed()).isTrue();
		Assertions.assertThat(deleteText.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}
}
