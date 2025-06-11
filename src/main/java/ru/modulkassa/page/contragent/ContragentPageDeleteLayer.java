package ru.modulkassa.page.contragent;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;

public class ContragentPageDeleteLayer {
	static final SelenideElement acceptButton = $x("//button[text()='Подтвердить']");
	private static final SelenideElement title = $x("//h1[text()='Удалить выбранных контрагентов?']");
	private static final SelenideElement text =
			$x("//p[text()='Контрагенты будут удалены из личного кабинета и станут недоступны на кассе']");

	public ContragentPage clickAcceptDeleteButton() {
		ContragentPageDeleteLayer.acceptButton.shouldBe(Condition.interactable).click();
		return new ContragentPage();
	}
}
