package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import ru.modulkassa.page.contragent.ContragentPage;
import ru.modulkassa.page.discount.DiscountPage;
import ru.modulkassa.page.settings.PasswordChangeLayer;

import static com.codeborne.selenide.Selenide.$x;

abstract public class MainNavigation extends BasePage<MainNavigation> {

	private final static String tab = "//div[@class='header__primary']//span[text()='%s']";
	private final static SelenideElement settingsButton = $x("//span[text()='Настройки']");

	public ContragentPage clickContragentsNavButton() {
		$x(String.format(tab, "Контрагенты")).click();
		return new ContragentPage();
	}

	public DiscountPage clickDiscountsNavButton() {
		$x(String.format(tab, "Скидки")).click();
		return new DiscountPage();
	}

	public ChequePage clickDocumentsNavButton() {
		$x(String.format(tab, "Документы")).click();
		return new ChequePage();
	}

	public PasswordChangeLayer clickSettingsButton() {
		settingsButton.shouldBe(Condition.interactable).click();
		return new PasswordChangeLayer();
	}
}
