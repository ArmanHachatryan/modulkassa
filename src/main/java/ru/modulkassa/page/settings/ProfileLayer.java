package ru.modulkassa.page.settings;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;

public class ProfileLayer extends SettingsLayer {

	private static final SelenideElement user = $x("//div[text()='Руководитель']/following-sibling::div");
	private static final SelenideElement phoneNumber = $x("//div[text()='Телефон']/following-sibling::div");
	private static final SelenideElement email = $x("//div[text()='E-mail']/following-sibling::div");

	public String getUserName() {
		return user.shouldBe(Condition.visible).getText();
	}

	public String getPhoneNumber() {
		return phoneNumber.shouldBe(Condition.visible).getText();
	}

	public String getEmail() {
		return email.shouldBe(Condition.visible).getText();
	}
}
