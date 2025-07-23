package ru.modulkassa.page.createCheque;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;
import ru.modulkassa.page.DocumentPage;

import static com.codeborne.selenide.Selenide.$x;

public class CreateChequePage extends DocumentPage {

	private final SelenideElement createChequeButton = $x("//button[text()='Создать чек']");
	private final SelenideElement successNotification = $x("//div[text()='Чек создан']");
	private final SelenideElement importButton = $x("//button[text()='Импортировать']");

	public CreateChequePageAddLayer clickCreateChequeButton() {
		createChequeButton.click();
		return new CreateChequePageAddLayer();
	}

	public CreateChequePage successCreatingChequeNotificationIsDisplayed() {
		Boolean result = successNotification.shouldBe(Condition.visible).isDisplayed();
		Assertions.assertThat(result).isTrue();
		return this;
	}

	public CreateChequePageImportLayer clickImportButton() {
		importButton.shouldBe(Condition.interactable).click();
		return new CreateChequePageImportLayer();
	}
}
