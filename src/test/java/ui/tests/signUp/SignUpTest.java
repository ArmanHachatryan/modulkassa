package ui.tests.signUp;

import io.qameta.allure.Description;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import ru.modulkassa.apiClient.UserApiClient;
import ru.modulkassa.apiDto.user.User;
import ru.modulkassa.database.MongoDatabaseService;
import ru.modulkassa.database.entity.UserEntity;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.page.settings.ProfileLayer;
import ru.modulkassa.page.signUp.SignUpPage;
import ui.base.BaseUITest;

import java.io.File;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.modulkassa.apiFixture.UserFixture.getUser;
import static ru.modulkassa.fileService.FileService.isFilesIdentical;

public class SignUpTest extends BaseUITest {

	protected User user;
	protected SignUpPage signUpPage;

	@Override
	@BeforeEach
	public void setUp() {
		super.setUp();
		signUpPage = new SignInPage()
				.openPage()
				.clickRegistrationButton();
	}

	@AfterEach
	@Description("Удаление аккаунта пользователя")
	public void deleteUserAfterRegistration(TestInfo testInfo) {
		if (testInfo.getDisplayName().equals("successUserRegistrationTest()")) UserApiClient.deleteUser(user);
	}

	@Test
	@Description("Регистрация аккаунта с последующей авторизацией в Личном кабинете Модулькассы")
	public void successUserRegistrationTest() {
		user = getUser();
		ProfileLayer profileLayer = signUpPage
				.titleIsDisplayed()
				.underTitleTextIsRightAndDisplayed()
				.fillForm(user)
				.clickRegistrationButton()
				.infoSuccessTextIsRightAndDisplayed()
				.clickSignInButton()
				.logIn(user.getEmail(), user.getPassword())
				.clickCloseButtonOnPopup()
				.clickCloseButtonOnJoyRide()
				.clickSettingsButton();

		UserEntity userEntityFromDatabase = MongoDatabaseService.findUserByEmail(user.getEmail());

		assertThat(profileLayer.getUserName()).isEqualTo(user.getUserName());
		assertThat(profileLayer.getPhoneNumber()).isEqualTo(user.getPhone());
		assertThat(profileLayer.getEmail()).isEqualTo(user.getEmail());
		assertThat(userEntityFromDatabase.getUserCompanyName()).isEqualTo(user.getUserCompanyName());
	}

	@Test
	@Description("При клике по ссылке Agreement открывается попап с пользовательским соглашением на обработку данных")
	public void agreementLinkTest() {
		signUpPage
				.agreementTextRightAndDisplayed()
				.clickAgreementLink()
				.titleIsDisplayed()
				.textIsDisplayed()
				.checkModulkassaLink()
				.clickModulkassaLink()
				.backToPreviouslyPage()
				.clickBackButton()
				.titleIsDisplayed();
	}

	@Test
	@Description("При клике по ссылке ServiceAgreement скачивается pdf документ c правилами оказания услуг")
	public void serviceAgreementLinkTest() throws IOException {
		String filePath = "src/test/resources/pdfFiles/Правила_оказания_услуг_ООО_Аванпост_от_28_02_25.pdf";
		File expectedPdf = new File(filePath);

		File actualPdf = signUpPage
				.serviceAgreementTextRightAndDisplayed()
				.downloadServiceAgreementFileAfterClickLink();

		assertThat(isFilesIdentical(actualPdf, expectedPdf))
				.withFailMessage("Файл 'Правила оказания услуг' не идентичен оригинальному")
				.isTrue();
	}
}
