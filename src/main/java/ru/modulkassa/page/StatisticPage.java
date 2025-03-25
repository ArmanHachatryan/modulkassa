package ru.modulkassa.page;

import com.codeborne.selenide.SelenideElement;

import java.time.Duration;

import static com.codeborne.selenide.Condition.interactable;
import static com.codeborne.selenide.Selenide.$x;

public class StatisticPage extends BasePage {

    private static class PopupSaveTimeOnLoadOrder {
        private final static SelenideElement iGotItPopupButton =
                $x("//div[@class='popup_overlay']//button");
    }

    public StatisticPage clickIGotItPopupButton() throws InterruptedException {
        PopupSaveTimeOnLoadOrder.iGotItPopupButton.shouldBe(interactable, Duration.ofSeconds(3)).click();
        return new StatisticPage();
    }

}
