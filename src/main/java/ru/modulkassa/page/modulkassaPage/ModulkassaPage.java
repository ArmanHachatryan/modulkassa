package ru.modulkassa.page.modulkassaPage;

import com.codeborne.selenide.Selenide;
import ru.modulkassa.page.signUp.SignUpPageUserPrivacyLayer;
import ru.modulkassa.util.JsonParser;

public class ModulkassaPage {

	private static final String textFilePath = "src/main/java/ru/modulkassa/page/modulkassaPage/modulkassaPageText.json";

	public ModulkassaPage() {
		Selenide
				.switchTo()
				.window(JsonParser.pars(textFilePath, "modulkassa", "title").asText());
	}

	public SignUpPageUserPrivacyLayer backToPreviouslyPage() {
		Selenide.switchTo().window(0);
		return new SignUpPageUserPrivacyLayer();
	}
}
