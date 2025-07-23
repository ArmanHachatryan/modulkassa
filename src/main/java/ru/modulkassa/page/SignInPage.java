package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import ru.modulkassa.page.signUp.SignUpPage;

import java.io.File;

import static com.codeborne.selenide.Selenide.$x;
import static ru.modulkassa.common.Environment.BASE_URL;

public class SignInPage extends BasePage<SignInPage> {
	private static final SelenideElement emailField = $x("//input[@name='email']");
	private static final SelenideElement passwordField = $x("//input[@name='password']");
	private static final SelenideElement submitButton = $x("//button[@type='submit']");
	private static final SelenideElement registrationButton = $x("//a[text()='Зарегистрироваться']");
	private static final String signInPageUrl = BASE_URL + "/signin";
	private static final SelenideElement serviceAgreementLink = $x("//a[text()='Правилами оказания услуг']");

	public SignInPage openPage() {
		Selenide.open(signInPageUrl);
		return this;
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

	public SignUpPage clickRegistrationButton() {
		registrationButton.shouldBe(Condition.interactable).click();
		return new SignUpPage();
	}

	public File downloadServiceAgreementFileAfterClickLink() {
		return serviceAgreementLink.shouldBe().download();
	}
}
