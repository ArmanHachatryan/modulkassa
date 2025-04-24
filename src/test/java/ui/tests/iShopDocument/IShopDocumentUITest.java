package ui.tests.iShopDocument;

import io.qameta.allure.Description;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.page.CreateChequePage;
import ru.modulkassa.page.IShopPage;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.util.ApiHelperUtil;
import ru.modulkassa.util.FakerUtil;
import ui.base.UserAdminStandartBaseUITest;

public class IShopDocumentUITest extends UserAdminStandartBaseUITest {

    protected String slotId;

    @Override
    @BeforeEach
    @Description("Создание точки продаж и привязка ее к БФР с мгм 2.0")
    public void setUp() {
        super.setUp();
        RetailPoint retailPoint = ApiHelperUtil.createRetailPointDEMOFiscalServiceEnabled(user);
        slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_2_0);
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
                .clickCloseButtonOnPopupIShopUnderControl()
                .clickDocumentsNavButton()
                .clickJoyRideCloseButton()
                .clickTabCreateCheque()
                .clickCreateChequeButton()
                .chooseCheckType(checkDocType)
                .choosePaymentType(FakerUtil.generatePaymentType())
                .choosePaymentMethod(FakerUtil.generatePaymentMethod())
                .inputPhoneNumberOrEmail(FakerUtil.generateRandomEmail())
                .inputCashierName(FakerUtil.generateRandomUserFullName())
                .chooseTaxMode(FakerUtil.generateTaxMode())
                .chooseInventDemo(FakerUtil.generateRandomIntegerBetween1_9())
                .clickSaveButton();

        ApiClientService.unblockSlotId(admin, slotId, HttpStatus.SUCCESS);
        Boolean notificationIsDisplayed = chequePage.successNotificationIsDisplayed();
        Thread.sleep(5000); // Ожидание переключение статуса в "Выполнен"
        IShopPage iShopPage = chequePage.clickTabIShop();

        Integer firstRaw = 2;
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(notificationIsDisplayed).isTrue();
            softly.assertThat(iShopPage.getDocumentStatus(firstRaw)).isEqualTo(State.COMPLETED.getRuStateName());
            softly.assertThat(iShopPage.getDocumentType(firstRaw)).isEqualToIgnoringCase(checkDocType.getRuCheckName());
        });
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
                .clickCloseButtonOnPopupIShopUnderControl()
                .clickDocumentsNavButton()
                .clickJoyRideCloseButton()
                .clickTabCreateCheque()
                .clickCreateChequeButton()
                .chooseCheckType(checkDocType)
                .choosePaymentType(FakerUtil.generatePaymentType())
                .choosePaymentMethod(FakerUtil.generatePaymentMethod())
                .inputPhoneNumberOrEmail(FakerUtil.generateRandomEmail())
                .inputCashierName(FakerUtil.generateRandomUserFullName())
                .chooseTaxMode(FakerUtil.generateTaxMode())
                .chooseInventDemo(FakerUtil.generateRandomIntegerBetween1_9())
                .clickCheckCorrectionCheckbox()
                .chooseReason(FakerUtil.generateReason())
                .inputDocumentDate(FakerUtil.generateDocumentDate())
                .inputDocumentNum(FakerUtil.generateRandomDocumentNum())
                .inputFiscalSign(FakerUtil.generateRandomFiscalSign())
                .clickSaveButton();

        ApiClientService.unblockSlotId(admin, slotId, HttpStatus.SUCCESS);
        Boolean notificationIsDisplayed = chequePage.successNotificationIsDisplayed();
        Thread.sleep(5000); // Ожидание переключение статуса в "Выполнен"
        IShopPage iShopPage = chequePage.clickTabIShop();

        Integer firstRaw = 2;
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(notificationIsDisplayed).isTrue();
            softly.assertThat(iShopPage.getDocumentStatus(firstRaw)).isEqualTo(State.COMPLETED.getRuStateName());
            softly.assertThat(iShopPage.getDocumentType(firstRaw)).isEqualToIgnoringCase(checkCorrectionDocType.getRuCheckName());
        });
    }
}
