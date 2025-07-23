package ru.modulkassa.page;

import ru.modulkassa.page.createCheque.CreateChequePage;
import ru.modulkassa.page.iShop.IShopPage;

import static com.codeborne.selenide.Selenide.$x;

abstract public class DocumentPage extends MainNavigation {

	private static final String tab = "//a[text()='%s']";

	public IShopPage clickTabIShop() {
		$x(String.format(tab, "Интернет-магазин")).click();
		return new IShopPage();
	}

	public CreateChequePage clickTabCreateCheque() {
		$x(String.format(tab, "Создать чек")).click();
		return new CreateChequePage();
	}

	public ReportPage clickTabReport() {
		$x(String.format(tab, "Отчёты")).click();
		return new ReportPage();
	}
}
