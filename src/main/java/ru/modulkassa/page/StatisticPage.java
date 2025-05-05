package ru.modulkassa.page;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;

public class StatisticPage extends BasePage {

    private static final SelenideElement popupCloseButton = $x("//a[@class='popup_close icon-close']");
    private class JoyRide {
        private static final SelenideElement closeButton =
                $x("//div[text()='Меню личного кабинета']/preceding-sibling::button");
    }

    public StatisticPage clickJoyRideCloseButton() {
        JoyRide.closeButton.click();
        return this;
    }

    public StatisticPage clickCloseButtonOnPopup() {
        popupCloseButton.click();
        return this;
    }

}
