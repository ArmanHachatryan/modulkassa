package ui.tests.iShopDocument;

import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.page.CreateChequePage;
import ru.modulkassa.page.IShopPage;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.util.ApiHandlerUtil;
import ru.modulkassa.util.RandomObjectGeneratorUtil;
import ru.modulkassa.util.RandomDataGeneratorUtil;
import ui.base.UserAdminStandartBaseUITest;

public class IShopDocumentUITest extends UserAdminStandartBaseUITest {

    protected String slotId;

    @Override
    @BeforeEach
    @Description("Создание точки продаж и привязка ее к БФР с мгм 1.2")
    public void setUp() {
        super.setUp();
        RetailPoint retailPoint = RandomObjectGeneratorUtil.getRetailPoint();
        retailPoint.getSettings()
                .setFiscalServiceEnabled(true);

        ApiHandlerUtil.createDemoRetailPoint(user, retailPoint);
        slotId = ApiHandlerUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_2);
    }

    @Test
    @Description("Успешная фискализация чека 'Приход' для Интернет-магазина")
    public void iShopCheckSaleTest() throws InterruptedException {
        iShopCheckTest(CheckDocType.SALE);
    }

    @Test
    @Description("Успешная фискализация чека 'Возврат прихода' для Интернет-магазина")
    public void iShopCheckReturnTest() throws InterruptedException {
        iShopCheckTest(CheckDocType.RETURN);
    }

    @Test
    @Description("Успешная фискализация чека 'Расход' для Интернет-магазина")
    public void iShopCheckBuyTest() throws InterruptedException {
        iShopCheckTest(CheckDocType.BUY);
    }

    @Test
    @Description("Успешная фискализация чека 'Возврат расхода' для Интернет-магазина")
    public void iShopCheckBuyReturnTest() throws InterruptedException {
        iShopCheckTest(CheckDocType.BUY_RETURN);
    }

    private void iShopCheckTest(CheckDocType checkDocType) throws InterruptedException {
        CreateChequePage chequePage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickDocumentsNavButton()
                .clickTabCreateCheque()
                .clickCreateChequeButton()
                .chooseCheckType(checkDocType)
                .choosePaymentType(RandomDataGeneratorUtil.generatePaymentType())
                .choosePaymentMethod(RandomDataGeneratorUtil.generatePaymentMethod())
                .inputPhoneNumberOrEmail(RandomDataGeneratorUtil.generateEmail())
                .inputCashierName(RandomDataGeneratorUtil.generateUserFullName())
                .chooseTaxMode(RandomDataGeneratorUtil.generateTaxMode())
                .chooseInventDemo(RandomDataGeneratorUtil.generateIntegerBetween1AND9())
                .clickSaveButton()
                .successCreatingChequeNotificationIsDisplayed();

        ApiHandlerUtil.unblockSlotId(admin, slotId);
        Thread.sleep(5000); // Ожидание переключение статуса в "Выполнен"
        IShopPage iShopPage = chequePage.clickTabIShop();

        int firstRaw = 2;
        Assertions.assertThat(iShopPage.getDocumentStatus(firstRaw)).isEqualTo(State.COMPLETED.getRuStateName());
        Assertions.assertThat(iShopPage.getDocumentType(firstRaw)).isEqualToIgnoringCase(checkDocType.getRuCheckName());

    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция прихода' для Интернет-магазина")
    public void iShopCheckCorrectionSaleCorrectionTest() throws InterruptedException {
        iShopCheckCorrectionTest(CheckDocType.SALE, CheckCorrectionDocType.SALE_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция возврата прихода' для Интернет-магазина")
    public void iShopCheckCorrectionSaleReturnCorrectionTest() throws InterruptedException {
        iShopCheckCorrectionTest(CheckDocType.RETURN, CheckCorrectionDocType.SALE_RETURN_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция расхода' для Интернет-магазина")
    public void iShopCheckCorrectionBuyCorrectionTest() throws InterruptedException {
        iShopCheckCorrectionTest(CheckDocType.BUY, CheckCorrectionDocType.BUY_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция возврата расхода' для Интернет-магазина")
    public void iShopCheckCorrectionBuyReturnCorrectionTest() throws InterruptedException {
        iShopCheckCorrectionTest(CheckDocType.BUY_RETURN, CheckCorrectionDocType.BUY_RETURN_CORRECTION);
    }

    private void iShopCheckCorrectionTest(CheckDocType checkDocType, CheckCorrectionDocType checkCorrectionDocType) throws InterruptedException {
        CreateChequePage chequePage = new SignInPage()
                .logIn(user.getEmail(), user.getPassword())
                .clickCloseButtonOnPopup()
                .clickJoyRideCloseButton()
                .clickDocumentsNavButton()
                .clickTabCreateCheque()
                .clickCreateChequeButton()
                .chooseCheckType(checkDocType)
                .choosePaymentType(RandomDataGeneratorUtil.generatePaymentType())
                .choosePaymentMethod(RandomDataGeneratorUtil.generatePaymentMethod())
                .inputPhoneNumberOrEmail(RandomDataGeneratorUtil.generateEmail())
                .inputCashierName(RandomDataGeneratorUtil.generateUserFullName())
                .chooseTaxMode(RandomDataGeneratorUtil.generateTaxMode())
                .chooseInventDemo(RandomDataGeneratorUtil.generateIntegerBetween1AND9())
                .clickCheckCorrectionCheckbox()
                .chooseReason(RandomDataGeneratorUtil.generateReason())
                .inputDocumentDate(RandomDataGeneratorUtil.generateDocumentDate())
                .inputDocumentNum(RandomDataGeneratorUtil.generateDocumentNum())
                .inputFiscalSign(RandomDataGeneratorUtil.generateFiscalSign())
                .clickSaveButton()
                .successCreatingChequeNotificationIsDisplayed();

        ApiHandlerUtil.unblockSlotId(admin, slotId);
        Thread.sleep(5000); // Ожидание переключение статуса в "Выполнен"
        IShopPage iShopPage = chequePage.clickTabIShop();

        int firstRaw = 2;
        Assertions.assertThat(iShopPage.getDocumentStatus(firstRaw)).isEqualTo(State.COMPLETED.getRuStateName());
        Assertions.assertThat(iShopPage.getDocumentType(firstRaw))
                .isEqualToIgnoringCase(checkCorrectionDocType.getRuCheckName());
    }
}
