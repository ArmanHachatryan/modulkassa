package ru.modulkassa.page.discount;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;
import ru.modulkassa.page.discount.dto.UIDiscountTableRowData;

import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;

public class DiscountPageTable {

	private static final String column = "(//table/tbody/tr[%s]/td)[%s]";
	private static final ElementsCollection raws = $$x("//table/tbody/tr");
	private static final SelenideElement massiveCheckBox = $x("(//i)[1]");
	private static final SelenideElement searchField = $x("//input[@placeholder='Введите название скидки']");
	private static final SelenideElement counter = $x("//div[@class='table-caption__counter']");
	private static final SelenideElement deleteSelectedButton = $x("//a[text()='Удалить выделенные']");
	private static final SelenideElement selectedCount = $x("//span[text()='Выбрано скидок:']/following-sibling::span");
	private final static int SKIP_SEARCH_FIELD = 1;


	public String getDiscountCounter(int expectedCount) {
		return counter.shouldHave(text(String.valueOf(expectedCount))).getText();
	}

	public DiscountPageTable clickMassiveCheckBox() {
		massiveCheckBox.shouldBe(Condition.interactable).click();
		return this;
	}

	public DiscountPageTable inputSearchField(String discountName) {
		searchField.click();
		searchField.setValue(discountName);
		return this;
	}

	private String getCode(int row) {
		return $x(String.format(column, row + SKIP_SEARCH_FIELD, 2)).shouldBe(Condition.visible).getText();
	}

	private String getName(int row) {
		return $x(String.format(column, row + SKIP_SEARCH_FIELD, 3)).shouldBe(Condition.visible).getText();
	}

	private String getSize(int row) {
		return $x(String.format(column, row + SKIP_SEARCH_FIELD, 4)).shouldBe(Condition.visible).getText();
	}

	public List<UIDiscountTableRowData> parseTable() {
		List<UIDiscountTableRowData> discounts = new ArrayList<>();
		for (int i = 1; i < raws.size(); i++) {
			UIDiscountTableRowData discount = UIDiscountTableRowData.builder()
					.code(getCode(i))
					.name(getName(i))
					.size(getSize(i))
					.build();

			discounts.add(discount);
		}

		return discounts;
	}

	public DiscountPageEditLayer clickOnDiscount(String discountName) {
		$x(String.format("//td[text()='%s']", discountName)).shouldBe(Condition.visible).click();
		return new DiscountPageEditLayer();
	}

	public DiscountPageDeleteLayer clickDeleteSelectedButton() {
		deleteSelectedButton.shouldBe(Condition.interactable).click();
		return new DiscountPageDeleteLayer();
	}

	public DiscountPageTable checkSelectedForDeleteCount(Integer selected) {
		Assertions.assertThat(selectedCount.shouldBe(Condition.visible).getText())
				.isEqualTo(String.valueOf(selected));
		return this;
	}
}
