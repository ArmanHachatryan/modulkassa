package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;

public class ReportPage extends BasePage<ReportPage> {

	private static final SelenideElement title = $x("//h2");
	private static final SelenideElement beginDate = $x("//input[@name='beginDate']");
	private static final SelenideElement endDate = $x("//input[@name='endDate']");
	private static final SelenideElement generateReport = $x("//button[text()='Сформировать']");

	public ReportPage inputBeginDate(String date) {
		beginDate.shouldBe(Condition.interactable).setValue(date);
		title.click();
		return this;
	}

	public ReportPage inputEndDate(String date) {
		endDate.shouldBe(Condition.interactable).setValue(date);
		title.click();
		return this;
	}

	public ReportPage clickGenerateReport() {
		generateReport.click();
		return this;
	}
}
