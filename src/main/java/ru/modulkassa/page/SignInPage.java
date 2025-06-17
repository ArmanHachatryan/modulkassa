package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;
import static com.codeborne.selenide.Selenide.open;
import static ru.modulkassa.common.Environment.BASE_URL;

public class SignInPage extends BasePage<SignInPage> {

	private static final SelenideElement emailField = $x("//input[@name='email']");
	private static final SelenideElement passwordField = $x("//input[@name='password']");
	private static final SelenideElement submitButton = $x("//button[@type='submit']");
	private static final String signInPageUrl = BASE_URL + "/signin";

	public SignInPage() {
		open(signInPageUrl);
	}

	public SignInPage setEmail(String email) {
		emailField.shouldBe(Condition.editable).setValue(email);
		return this;
	}

	public SignInPage setPassword(String password) {
		passwordField.shouldBe(Condition.editable).setValue(password);
		return this;
	}

	public SignInPage clickSubmitButton() {
		submitButton.click();
		return this;
	}

	public StatisticPage logIn(String email, String password) {
		setEmail(email);
		setPassword(password);
		clickSubmitButton();
		return new StatisticPage();
	}
}
