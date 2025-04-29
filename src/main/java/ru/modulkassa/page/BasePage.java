package ru.modulkassa.page;

import com.codeborne.selenide.SelenideElement;

import static com.codeborne.selenide.Selenide.$x;

abstract public class BasePage {

    private class PrimaryHeader {

            private final static String tab = "//div[@class='header__primary']//span[text()='%s']";
    }

    private final SelenideElement addRetailPointButton = $x("//button[text()='Добавить точку продаж']");

    public RetailPointPage clickAddRetailPointButton() {
        addRetailPointButton.click();
        return new RetailPointPage();
    }

    public StatisticPage clickStatisticNavButton() {
        $x(String.format(PrimaryHeader.tab, "Статистика")).click();
        return new StatisticPage();
    }

    public CounteragentPage clickContragentsNavButton() {
        $x(String.format(PrimaryHeader.tab, "Контрагенты")).click();
        return new CounteragentPage();
    }

    public ChequePage clickDocumentsNavButton() {
        $x(String.format(PrimaryHeader.tab, "Документы")).click();
        return new ChequePage();
    }

    public RetailPointPage clickRetailPointNavButton() {
        $x(String.format(PrimaryHeader.tab, "Точки продаж")).click();
        return new RetailPointPage();
    }

    public DiscountsPage clickDiscountsNavButton() {
        $x(String.format(PrimaryHeader.tab, "Скидки")).click();
        return new DiscountsPage();
    }
}
