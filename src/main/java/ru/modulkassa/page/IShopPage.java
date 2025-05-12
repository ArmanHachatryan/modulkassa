package ru.modulkassa.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import ru.modulkassa.util.HelperUtil;

import static com.codeborne.selenide.Selenide.$x;

public class IShopPage extends DocumentPage{

    private static class Table {

        private final static String column = "(//table/tbody/tr[%s]/td)[%s]";
        private final static String row = "//table/tbody/tr[%s]";
    }

    private static class ChequeLayer {

        private final static SelenideElement checkInfo = $x("//div[@class='form_group_list fw-m mb8']");
    }

    public String getDocumentDate(Integer row) {
        return $x(String.format(Table.column, row, 1)).shouldBe(Condition.visible).getText();
    }

    public String getDocumentType(Integer row) {
        return $x(String.format(Table.column, row, 2)).shouldBe(Condition.visible).getText();
    }

    public String getDocumentSum(Integer row) {
        return $x(String.format(Table.column, row, 4)).shouldBe(Condition.visible).getText();
    }

    public String getDocumentStatus(Integer row) {
        return $x(String.format(Table.column, row, 5)).shouldBe(Condition.visible).getText();
    }

    public IShopPage clickRowOnTable(Integer row) {
        $x(String.format(Table.row, row)).shouldBe(Condition.enabled).click();
        return this;
    }

    public String getDocumentTypeFromChequeLayer() {
        return HelperUtil.extractDocumentType(ChequeLayer.checkInfo.shouldBe(Condition.visible).getText());
    }
}
