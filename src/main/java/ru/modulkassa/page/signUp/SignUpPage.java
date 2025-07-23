package ru.modulkassa.page.signUp;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.openqa.selenium.By;
import ru.modulkassa.apiDto.user.User;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.util.JsonParser;

import java.io.File;

import static com.codeborne.selenide.Selenide.$x;
import static org.assertj.core.api.Assertions.assertThat;

public class SignUpPage {
	private static final String textFilePath = "src/main/java/ru/modulkassa/page/signUp/signUpPageText.json";
	private static final String agreement = "agreement";
	private static final String serviceAgreement = "serviceAgreement";
	private static final SelenideElement title = $x("//h1[text()='Регистрация']");
	private static final SelenideElement underTitleText = $x("//p[contains(text(), 'Зарегистрируйтесь')]");
	private static final SelenideElement infoSuccessTextElement = $x("//p[contains(text(), 'отправили письмо')]");
	private static final SelenideElement companyNameField = $x("//div[text()='Название компании']/preceding-sibling::input");
	private static final SelenideElement userNameField = $x("//div[text()='Имя владельца']/preceding-sibling::input");
	private static final SelenideElement userMiddleNameField = $x("//div[text()='Фамилия владельца']/preceding-sibling::input");
	private static final SelenideElement phoneNumberField = $x("//div[text()='Мобильный телефон']/preceding-sibling::input");
	private static final SelenideElement mailField = $x("//div[text()='Электронная почта']/preceding-sibling::input");
	private static final SelenideElement passwordField = $x("//div[text()='Придумайте пароль']/preceding-sibling::input");
	private static final SelenideElement checkboxAgreement = $x("//input[@name='agreement']");
	private static final SelenideElement agreementLink = checkboxAgreement.$(By.xpath("following-sibling::label//a"));
	private static final SelenideElement checkboxServiceAgreement = $x("//input[@name='serviceAgreement']");
	private static final SelenideElement serviceAgreementLink =
			checkboxServiceAgreement.$(By.xpath("following-sibling::label//a"));
	private static final SelenideElement registrationButton = $x("//button[text()='Зарегистрироваться']");
	private static final SelenideElement loginButton = $x("//a[text()='Войти']");

	public SignUpPage titleIsDisplayed() {
		assertThat(title.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	public SignUpPage underTitleTextIsRightAndDisplayed() {
		assertThat(underTitleText.shouldBe(Condition.visible).isDisplayed()).isTrue();
		assertThat(underTitleText.getText()).isEqualTo(JsonParser.pars(textFilePath, "signUp", "title").asText());
		return this;
	}

	public SignUpPage agreementTextRightAndDisplayed() {
		assertThat(checkboxAgreement.isDisplayed()).isTrue();
		assertThat(checkboxAgreement.find(By.xpath("following-sibling::label")).getText())
				.isEqualTo(JsonParser.pars(textFilePath, agreement, "checkboxText").asText());
		assertThat(agreementLink.getText()).isEqualTo(JsonParser.pars(textFilePath, agreement, "link").asText());
		return this;
	}

	public SignUpPageUserPrivacyLayer clickAgreementLink() {
		agreementLink.click();
		return new SignUpPageUserPrivacyLayer();
	}

	public File downloadServiceAgreementFileAfterClickLink() {
		return serviceAgreementLink.shouldBe(Condition.interactable).download();
	}

	public SignUpPage serviceAgreementTextRightAndDisplayed() {
		assertThat(checkboxServiceAgreement.isDisplayed()).isTrue();
		assertThat(checkboxServiceAgreement.find(By.xpath("following-sibling::label")).getText())
				.isEqualTo(JsonParser.pars(textFilePath, serviceAgreement, "checkboxText").asText());

		assertThat(serviceAgreementLink.getText())
				.isEqualTo(JsonParser.pars(textFilePath, serviceAgreement, "link").asText());
		return this;
	}

	public SignUpPage infoSuccessTextIsRightAndDisplayed() {
		String infoSuccessRegistration = JsonParser.pars(textFilePath, "signUp", "successRegistration").asText();
		assertThat(infoSuccessTextElement.shouldHave(Condition.text(infoSuccessRegistration)).isDisplayed()).isTrue();
		return this;
	}

	public SignUpPage inputCompanyName(String companyName) {
		companyNameField.setValue(companyName);
		return this;
	}

	public SignUpPage inputUserName(String userName) {
		userNameField.setValue(userName);
		return this;
	}

	public SignUpPage inputUserLastName(String userMiddleName) {
		userMiddleNameField.setValue(userMiddleName);
		return this;
	}

	public SignUpPage inputPhoneNumber(String phoneNumber) {
		phoneNumberField.setValue(phoneNumber);
		return this;
	}

	public SignUpPage inputMail(String mail) {
		mailField.setValue(mail);
		return this;
	}

	public SignUpPage inputPassword(String password) {
		passwordField.setValue(password);
		return this;
	}

	public SignUpPage clickCheckboxAgreement() {
		checkboxAgreement.find(By.xpath("following-sibling::label/i")).click();
		return this;
	}

	public SignUpPage clickCheckboxServiceAgreement() {
		checkboxServiceAgreement.find(By.xpath("following-sibling::label/i")).click();
		return this;
	}

	public SignUpPage clickRegistrationButton() {
		registrationButton.click();
		return this;
	}

	public SignUpPage fillForm(User user) {
		inputCompanyName(user.getUserCompanyName());
		inputUserName(user.getUserName().split(" ")[0]);
		inputUserLastName(user.getUserName().split(" ")[1]);
		inputPhoneNumber(user.getPhone().replace("+7", ""));
		inputMail(user.getEmail());
		inputPassword(user.getPassword());
		return this;
	}

	public SignInPage clickSignInButton() {
		loginButton.click();
		return new SignInPage();
	}

	public SelenideElement getRegistrationButton() {
		return registrationButton;
	}
}
