package ui.tests.signUp;

import com.codeborne.selenide.SelenideElement;
import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;
import ru.modulkassa.dto.user.User;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.page.signUp.SignUpPage;
import ui.base.BaseUITest;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.modulkassa.fixture.UserFixture.getUser;

public class SignUpValidationTest extends BaseUITest {

	@Test
	@Description("При регистрации обязательно оба чек-бокса Agreement и ServiceAgreement должны быть включены")
	public void checkBoxIsNecessarilyShouldBeMarkedTest() {
		User user = getUser();
		SignUpPage signUpPage = new SignInPage()
				.openPage()
				.clickRegistrationButton()
				.fillForm(user)
				.clickCheckboxAgreement();

		SelenideElement registrationButton = signUpPage.getRegistrationButton();
		assertThat(registrationButton.isEnabled())
				.withFailMessage("Кнопка регистрации была активна")
				.isFalse();

		registrationButton = signUpPage
				.clickCheckboxAgreement()
				.clickCheckboxServiceAgreement()
				.getRegistrationButton();

		assertThat(registrationButton.isEnabled())
				.withFailMessage("Кнопка регистрации была активна")
				.isFalse();
	}
}
