package ru.modulkassa.page.contragent;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import org.assertj.core.api.Assertions;
import ru.modulkassa.page.MainNavigation;

import static com.codeborne.selenide.Selenide.$x;

public class ContragentPage extends MainNavigation {

	private static final SelenideElement h1 = $x("//h1[text()='Контрагенты']");
	private static final SelenideElement title = $x("//div[text()='Контрагенты не заданы']");
	private static final SelenideElement addButton = $x("//button[text()='Добавить контрагента']");

	public ContragentPage titleIsDisplayed() {
		Assertions.assertThat(h1.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	public ContragentPageTable goToTable() {
		return new ContragentPageTable();
	}

	public ContragentPage noOneContragent() {
		Assertions.assertThat(title.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	public ContragentPageAddLayer clickAddContragentButton() {
		addButton.click();
		return new ContragentPageAddLayer();
	}

	public ContragentPage addContragentNotifyIsDisplayed() {
		Assertions.assertThat(Notification.added.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	public ContragentPage deleteSelectedContragentNotifyIsDisplayed() {
		Assertions.assertThat(Notification.selectedDeleted.shouldBe(Condition.visible).isDisplayed()).isTrue();
		return this;
	}

	private static class Notification {

		private static final SelenideElement selectedDeleted
				= $x("//div[text()='Контрагенты успешно удалены']");
		private static final SelenideElement deleted =
				$x("//div[text()='Контрагент успешно удален']");
		private static final SelenideElement added =
				$x("//div[text()='Контрагент успешно сохранен']");
	}
}
