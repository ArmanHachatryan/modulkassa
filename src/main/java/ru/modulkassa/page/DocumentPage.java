package ru.modulkassa.page;

import static com.codeborne.selenide.Selenide.$x;

abstract public class DocumentPage extends BasePage {

    private static final String tab = "//a[text()='%s']";


    public ChequePage clickTabCheque() {
        $x(String.format(tab, "Чеки")).click();
        return new ChequePage();
    }

    public IShopPage clickTabIShop() {
        $x(String.format(tab, "Интернет-магазин")).click();
        return new IShopPage();
    }

    public CreateChequePage clickTabCreateCheque() {
        $x(String.format(tab, "Создать чек")).click();
        return new CreateChequePage();
    }
}
