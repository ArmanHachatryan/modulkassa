package ru.modulkassa.page;

import com.codeborne.selenide.SelenideElement;
import ru.modulkassa.common.ui.NavigationButtonName;

import static com.codeborne.selenide.Selenide.$x;

abstract public class BasePage {

    private static class PrimaryHeader {

            private final static String ul = "//div[@class='header__primary']//span[text()='%s']";
    }

    private final SelenideElement addRetailPointButton = $x("//button[text()='Добавитьe точку продаж']");

    public RetailPointPage clickAddRetailPointButton() {
        addRetailPointButton.click();
        return new RetailPointPage();
    }

    public StatisticPage clickNavigationButton(NavigationButtonName navigationButtonName) {
        $x(String.format(PrimaryHeader.ul, navigationButtonName.getDescription())).click();
        return new StatisticPage();
    }
}
