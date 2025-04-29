package ru.modulkassa.page;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;

public class StatisticPage extends BasePage {

    private class JoyRide {
        private static final SelenideElement closeButton =
                $x("//div[text()='Меню личного кабинета']/preceding-sibling::button");
    }

    public StatisticPage clickJoyRideCloseButton() {
        JoyRide.closeButton.click();
        return this;
    }

    private class PopupSaveTimeOnLoadOrder {
        private static final SelenideElement iGotItButton =
                $x("//div[@class='popup_overlay']//button");
    }

    private class PopupIShopUnderControl {
        private static final SelenideElement closeButton =
                $x("//a[@class='popup_close icon-close']");
    }

    public StatisticPage clickIGotItButtonOnPopupSaveTimeOnLoadOrder() {
        PopupSaveTimeOnLoadOrder.iGotItButton.click();
        return this;
    }

    public StatisticPage clickCloseButtonOnPopupIShopUnderControl() {
        PopupIShopUnderControl.closeButton.click();
        return this;
    }

}
