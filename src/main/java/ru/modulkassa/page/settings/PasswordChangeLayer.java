package ru.modulkassa.page.settings;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;

public class PasswordChangeLayer extends SettingsLayer {

	private static final SelenideElement userData = $x("//div[text()='Пользователь']/following-sibling::div");

	public String getUserData() {
		return userData.shouldBe(Condition.visible).getText();
	}
}
