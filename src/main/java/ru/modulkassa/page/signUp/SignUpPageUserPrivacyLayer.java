package ru.modulkassa.page.signUp;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.SelenideElement;
import com.fasterxml.jackson.databind.JsonNode;
import ru.modulkassa.page.modulkassaPage.ModulkassaPage;
import ru.modulkassa.util.JsonParser;

import java.util.Iterator;

import static com.codeborne.selenide.Selenide.$$x;
import static com.codeborne.selenide.Selenide.$x;
import static org.assertj.core.api.Assertions.assertThat;

public class SignUpPageUserPrivacyLayer {
	private static final String textFilePath = "src/main/java/ru/modulkassa/page/signUp/signUpPageText.json";
	private static final SelenideElement title = $x("//div/h1");
	private static final ElementsCollection p = $$x("//ol/li/p");
	private static final SelenideElement backButton = $x("//button[text()='Назад']");
	private static final ElementsCollection modulkassaLink = $$x("//a[text()='modulkassa.ru']");

	public SignUpPageUserPrivacyLayer titleIsDisplayed() {
		assertThat(title.shouldBe(Condition.visible).isDisplayed()).isTrue();
		String agreementTitleInJson = JsonParser.pars(textFilePath, "agreement", "title").asText();
		assertThat(title.getText()).isEqualTo(agreementTitleInJson);
		return this;
	}

	public SignUpPageUserPrivacyLayer textIsDisplayed() {
		JsonNode paragraphsInJson = JsonParser.pars(textFilePath, "agreement", "p");
		Iterator<JsonNode> iterator = paragraphsInJson.iterator();
		int index = 0;
		while (iterator.hasNext()) {
			String paragraphTextInJson = iterator.next().asText();
			assertThat(p.get(index).getText()).isEqualTo(paragraphTextInJson);
			index++;
		}

		return this;
	}

	public SignUpPage clickBackButton() {
		backButton.click();
		return new SignUpPage();
	}

	public SignUpPageUserPrivacyLayer checkModulkassaLink() {
		for (var element : modulkassaLink) {
			assertThat(element.getAttribute("href")).isEqualTo("https://modulkassa.ru/");
		}
		return this;
	}

	public ModulkassaPage clickModulkassaLink() {
		modulkassaLink.get(0).click();
		return new ModulkassaPage();
	}
}
