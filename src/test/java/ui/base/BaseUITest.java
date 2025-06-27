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

abstract public class BaseUITest extends BaseApiTest {

	@BeforeEach
	@Description("Настройка драйвера браузера")
	protected void setUp() {
		super.setUp();
		WebDriverManager.chromedriver().setup();
		Configuration.browserSize = "1920x1080";
		Configuration.timeout = 7000;
		SelenideLogger.addListener("AllureSelenide", new AllureSelenide());
//		Configuration.downloadsFolder = "target/downloads";
	}

	@AfterEach
	@Description("Закрытие драйвера браузера")
	protected void tearDown() {
		Selenide.closeWebDriver();
	}
}
