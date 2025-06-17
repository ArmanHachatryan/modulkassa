package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import lombok.SneakyThrows;

import static com.codeborne.selenide.Selenide.$x;

abstract public class BasePage<T extends BasePage<T>> {

	private static final SelenideElement joyRideCloseButton = $x("//button[@data-type='close']");
	private static final SelenideElement popupCloseButton = $x("//a[@class='popup_close icon-close']");

	public T clickCloseButtonOnPopup() {
		popupCloseButton.shouldBe(Condition.interactable).click();
		return (T) this;
	}

	public T clickCloseButtonOnJoyRide() {
		joyRideCloseButton.shouldBe(Condition.interactable).click();
		return (T) this;
	}

	@SneakyThrows
	public T waitFor() {
		Thread.sleep(2000);
		return (T) this;
	}

	@SneakyThrows
	public T waitFor(int milliseconds) {
		Thread.sleep(milliseconds);
		return (T) this;
	}

	@SneakyThrows
	public T refreshPage() {
		Selenide.refresh();
		return (T) this;
	}
}