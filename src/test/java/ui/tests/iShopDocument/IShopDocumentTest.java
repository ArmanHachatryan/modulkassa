package ui.tests.iShopDocument;

import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.page.CreateChequePage;
import ru.modulkassa.page.IShopPage;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.util.ApiHelperUtil;
import ui.base.UserAdminStandartBaseUITest;
import io.qameta.allure.Description;

public class IShopDocumentTest extends UserAdminStandartBaseUITest {

    protected String slotId;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        RetailPoint retailPoint = ApiHelperUtil.createRetailPointDEMOFiscalServiceEnabled(user);
        slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_2_0);
    }

    @ParameterizedTest
    @Description("Успешная фискализация чеков Интернет-магазина на мгм 1.05")
    @EnumSource(CheckDocType.class)
    public void iShopCheckTest(CheckDocType checkDocType) throws InterruptedException {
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
