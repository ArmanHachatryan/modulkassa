package ui.tests.iShopDocument;

import io.qameta.allure.Description;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.common.constants.CheckDocType;
import ru.modulkassa.common.constants.HttpStatus;
import ru.modulkassa.common.constants.KKM;
import ru.modulkassa.common.constants.State;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.page.CreateChequePage;
import ru.modulkassa.page.IShopPage;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.util.ApiHelperUtil;
import ui.base.UserAdminStandartBaseUITest;

public class IShopDocumentTest extends UserAdminStandartBaseUITest {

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
                .setRandomChequeBody()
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
}
