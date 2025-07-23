package ru.modulkassa.page.iShop;

import com.codeborne.selenide.SelenideElement;
import ru.modulkassa.page.DocumentPage;

import static com.codeborne.selenide.Selenide.$x;

public class IShopPage extends DocumentPage {

	private static final SelenideElement filterButton = $x("//a[text()='Фильтры']");
	private static final SelenideElement queuedFilterButton = $x("//span[text()='В очереди']/preceding-sibling::i");
	private static final SelenideElement counter = $x("//div[@class='table-caption__counter']");

	public IShopPageTable goToTable() {
		return new IShopPageTable();
	}
}
