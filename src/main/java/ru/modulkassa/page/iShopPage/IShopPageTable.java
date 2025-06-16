package ru.modulkassa.page.iShopPage;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import lombok.SneakyThrows;
import ru.modulkassa.common.constants.State;
import ru.modulkassa.dtoFront.iShopDocument.DocumentTableRowData;
import ru.modulkassa.page.BasePage;

import java.util.ArrayList;
import java.util.List;

import static com.codeborne.selenide.Condition.text;
import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;

public class IShopPageTable extends BasePage<IShopPageTable> {

	private static final ElementsCollection raws = $$x("//table/tbody/tr");
	private final static String column = "(//table/tbody/tr[%s]/td)[%s]";
	private static final SelenideElement searchField = $x("//input[@placeholder='Введите номер документа']");
	private static final SelenideElement counter = $x("//div[@class='table-caption__counter']");
	private final static int SKIP_SEARCH_FIELD = 1;

	private String getDocumentDate(Integer row) {
		return $x(String.format(column, row + SKIP_SEARCH_FIELD, 1)).shouldBe(Condition.visible).getText();
	}

	private String getDocumentType(Integer row) {
		return $x(String.format(column, row + SKIP_SEARCH_FIELD, 2)).shouldBe(Condition.visible).getText();
	}

	private String getDocumentNumber(Integer row) {
		return $x(String.format(column, row + SKIP_SEARCH_FIELD, 3)).shouldBe(Condition.visible).getText();
	}

	private String getDocumentSum(Integer row) {
		return $x(String.format(column, row + SKIP_SEARCH_FIELD, 4)).shouldBe(Condition.visible).getText();
	}

	private String getDocumentStatus(Integer row) {
		return $x(String.format(column, row + SKIP_SEARCH_FIELD, 5)).shouldBe(Condition.visible).getText();
	}

	public String getDocumentCounter(int expectedCount) {
		return counter.shouldHave(text(String.valueOf(expectedCount))).getText();
	}

	public String getDocumentCounter() {
		return counter.shouldBe(Condition.visible).getText().split(" ")[0];
	}

	@SneakyThrows
	public List<DocumentTableRowData> parseTable() {
		List<DocumentTableRowData> documents = new ArrayList<>();
		int size = Integer.parseInt(getDocumentCounter()) + SKIP_SEARCH_FIELD;
		for (int i = 1; i < size; i++) {
			DocumentTableRowData document = DocumentTableRowData.builder()
					.createdDate(getDocumentDate(i))
					.documentType(getDocumentType(i))
					.documentNumber(getDocumentNumber(i))
					.documentSum(getDocumentSum(i))
					.documentStatus(getDocumentStatus(i))
					.build();

			documents.add(document);
		}

		return documents;
	}

	public DocumentTableRowData waitForStatus(int documentNumber, State state) {
		List<DocumentTableRowData> documents = parseTable();
		DocumentTableRowData document = documents.get(documentNumber);

		for (int i = 0; i < 20; i++) {
			waitFor();
			refreshPage();
			clickCloseButtonOnPopup();

			documents = parseTable();
			document = documents.get(documentNumber);
			if (document.getDocumentStatus().equals(state.getRuStateName())) break;
		}

		return document;
	}

	public IShopPageChequeLayer clickOnDocument(String documentNum) {
		$x(String.format("//td[text()='%s']", documentNum)).shouldBe(Condition.visible).click();
		return new IShopPageChequeLayer();
	}
}
