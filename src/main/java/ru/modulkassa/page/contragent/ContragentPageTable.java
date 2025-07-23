package ru.modulkassa.page.contragent;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;
import ru.modulkassa.page.BasePage;
import ru.modulkassa.page.contragent.dto.UIContragentTableRowData;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;

public class ContragentPageTable extends BasePage<ContragentPageTable> {

	static final SelenideElement deleteButton = $x("//a[text()='Удалить выделенные']");
	private static final SelenideElement count
			= $x("//span[text()='Выбрано контрагентов:']/following-sibling::span");
	private static final ElementsCollection raws = $$x("//table/tbody/tr");
	private static final String column = "//table/tbody/tr[%s]/td[%s]";
	private static final SelenideElement searchField = $x("//input[@placeholder='Введите наименование']");
	private static final SelenideElement massiveCheckBox = $x("//label[@for='contragent-list-all']");
	private static final SelenideElement toggle = $x("//span[text()='Показывать только кассиров']/..");
	private static final SelenideElement counter = $x("//div[@class='table-caption__counter']");
	private final static int SKIP_SEARCH_FIELD = 1;

	public String getContragentCounter(int expectedCount) {
		return counter.shouldHave(text(String.valueOf(expectedCount))).getText();
	}

	public ContragentPageTable switchToggle() {
		toggle.shouldBe(Condition.interactable).click();
		return this;
	}

	private String getName(int row) {
		return $x(String.format(column, row + SKIP_SEARCH_FIELD, 2)).shouldBe(Condition.visible).getText();
	}

	private String getStatus(int row) {
		return $x(String.format(column, row + SKIP_SEARCH_FIELD, 3)).shouldBe(Condition.visible).getText();
	}

	private List<String> getRole(int row) {
		List<String> roles = new ArrayList<>(
				Arrays.stream($x(String.format(column, row + SKIP_SEARCH_FIELD, 4))
								.shouldBe(Condition.visible)
								.getText()
								.split(","))
						.map(String::trim).toList()
		);

		return roles;
	}

	public ContragentPageTable clickMassiveCheckBox() {
		massiveCheckBox.shouldBe(Condition.interactable).click();
		return this;
	}

	public ContragentPageTable checkSelectedForDeleteCount(int expectedSelected) {
		Assertions.assertThat(count.shouldBe(Condition.visible).getText())
				.isEqualTo(String.valueOf(expectedSelected));
		return this;
	}

	public ContragentPageDeleteLayer clickDeleteSelectedButton() {
		ContragentPageTable.deleteButton.shouldBe(Condition.interactable).click();
		return new ContragentPageDeleteLayer();
	}

	public List<UIContragentTableRowData> parseTable() {
		List<UIContragentTableRowData> contragents = new ArrayList<>();
		for (int i = 1; i < raws.size(); i++) {
			UIContragentTableRowData contragent = UIContragentTableRowData
					.builder()
					.name(getName(i))
					.status(getStatus(i))
					.role(getRole(i))
					.build();

			contragents.add(contragent);
		}

		return contragents;
	}

	public ContragentPageEditLayer clickOnContragent(String contragentName) {
		$x(String.format("//td[text()='%s']", contragentName)).shouldBe(Condition.visible).click();
		return new ContragentPageEditLayer();
	}

	public ContragentPageTable inputSearchField(String contragentName) {
		searchField.click();
		searchField.setValue(contragentName);
		return this;
	}
}
