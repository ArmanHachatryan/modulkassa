package ru.modulkassa.page.createCheque;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;

public class CreateChequePageImportResultLayer {

	private static final SelenideElement successTitle = $x("//div[@class='title' and contains(text(), 'Чеки')]");
	private static final SelenideElement text = $x("//p");
	private static final SelenideElement downloadAnotherFileButton = $x("//button[text()='Загрузить другой файл']");
	private static final SelenideElement closeButton = $x("//h1[text()='Импорт чеков']/preceding-sibling::button");

	public String getTitle() {
		return successTitle.shouldBe(Condition.visible).getText();
	}

	public String getText() {
		return text.shouldBe(Condition.visible).getText();
	}

	public CreateChequePage clickCloseButton() {
		closeButton.shouldBe(Condition.interactable).click();
		return new CreateChequePage();
	}
}
