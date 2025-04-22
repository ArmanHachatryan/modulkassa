package ru.modulkassa.page;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;

public class ChequePage extends DocumentPage{

    private class JoyRide {
        private static final SelenideElement closeButton =
                $x("//div[text()='Меню личного кабинета']/preceding-sibling::button");
    }

    public ChequePage clickJoyRideCloseButton() {
        JoyRide.closeButton.click();
        return this;
    }
}
