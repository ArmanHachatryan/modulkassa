package ru.modulkassa.page;

import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import lombok.SneakyThrows;

import static com.codeborne.selenide.Selenide.$x;

abstract public class BasePage<T extends BasePage<T>> {

	private final SelenideElement joyRideCloseButton = $x("//button[@data-type='close']");
	private final SelenideElement popupCloseButton = $x("//a[@class='popup_close icon-close']");

	public T clickCloseButtonOnPopup() {
		popupCloseButton.click();
		return (T) this;
	}

	public T clickCloseButtonOnJoyRide() {
		joyRideCloseButton.click();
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