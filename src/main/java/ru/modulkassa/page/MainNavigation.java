package ru.modulkassa.page;

import ru.modulkassa.page.contragent.ContragentPage;
import ru.modulkassa.page.discount.DiscountPage;

import static com.codeborne.selenide.Selenide.$x;

public class MainNavigation extends BasePage<MainNavigation> {

	private final static String tab = "//div[@class='header__primary']//span[text()='%s']";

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
}
