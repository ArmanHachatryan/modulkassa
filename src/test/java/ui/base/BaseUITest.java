package ui.base;

import api.base.BaseApiTest;
import com.codeborne.selenide.Configuration;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.logevents.SelenideLogger;
import io.github.bonigarcia.wdm.WebDriverManager;
import io.qameta.allure.Description;
import io.qameta.allure.selenide.AllureSelenide;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.openqa.selenium.chrome.ChromeOptions;

import java.io.File;
import java.util.Map;

abstract public class BaseUITest extends BaseApiTest {

	@BeforeEach
	@Description("Настройка драйвера браузера")
	protected void setUp() {
		super.setUp();
		WebDriverManager.chromedriver().setup();
		ChromeOptions options = new ChromeOptions();
		options.addArguments(
				"--safebrowsing-disable-download-protection",
				"--safebrowsing-disable-extension-blacklist",
				"--disable-infobars",
				"--disable-notifications",
				"--start-maximized",
				"--disable-save-password-bubble",  // Отключает всплывающее окно сохранения пароля
				"--disable-autofill-keyboard-accessory-view[1]",  // Отключает подсказки паролей
				"--allow-running-insecure-content",  // Разрешает "опасный" контент
				"--ignore-certificate-errors"       // Игнорирует SSL-ошибки
		);

		options.setExperimentalOption("prefs", Map.of(
				"credentials_enable_service", false,
				"download.default_directory", new File("target/downloads").getAbsolutePath(),
				"download.prompt_for_download", false,
				"profile.password_manager_enabled", false,  // Отключает менеджер паролей
				"profile.default_content_setting_values.credentials", 2,  // Блокирует запросы на сохранение
				"safebrowsing.enabled", false,      // Полное отключение Safe Browsing
				"profile.default_content_setting_values.automatic_downloads", 1, // Авторазрешение скачиваний
				"profile.content_settings.exceptions.automatic_downloads.*.setting", 1
		));

		Configuration.browserCapabilities = options;
		Configuration.browserSize = null;
		Configuration.timeout = 7000;
		SelenideLogger.addListener("AllureSelenide", new AllureSelenide());
	}

	@AfterEach
	@Description("Закрытие драйвера браузера")
	protected void tearDown() {
		Selenide.closeWebDriver();
	}
}
