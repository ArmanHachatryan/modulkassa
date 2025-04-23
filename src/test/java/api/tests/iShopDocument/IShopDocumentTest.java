package api.tests.iShopDocument;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.request.IShopDocument;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.dto.response.AssociationInfo;
import ru.modulkassa.dto.response.IShopDocumentFullInfo;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.util.ApiHelperUtil;
import ru.modulkassa.util.AssertUtil;
import ru.modulkassa.util.DTOGeneratorUtil;
import ru.modulkassa.util.FakerUtil;

import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;
import static ru.modulkassa.util.AssertUtil.iShopDocumentPositionsAsserts;
import static ru.modulkassa.util.AssertUtil.iShopDocumentRootAsserts;

/** Общие кейсы связанные с документами Интернет-магазина */
public class IShopDocumentTest extends UserAdminBaseAPITest {

    protected RetailPoint retailPoint;
    protected AssociationInfo association;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        retailPoint = ApiHelperUtil.createRetailPointDEMOFiscalServiceEnabled(user);
        association = ApiHelperUtil.createAssociationForRetailPoint(user, retailPoint);
    }

    @Test
    @Description("Ручная смена статуса у чека Интернет-магазина с QUEUE на COMPLETED")
    public void changeIShopDocumentStateCompletedTest() {
        changeIShopDocumentStateTest(State.COMPLETED);
    }

    @Test
    @Description("Ручная смена статуса у чека Интернет-магазина с QUEUED на FAILED")
    public void changeIShopDocumentStateFailedTest() {
        changeIShopDocumentStateTest(State.FAILED);
    }

    @Test
    @Description("Ручная смена статуса у чека Интернет-магазина с QUEUED на PENDING")
    public void changeIShopDocumentStatePendingTest() {
        changeIShopDocumentStateTest(State.PENDING);
    }

    private void changeIShopDocumentStateTest(State state) {
        IShopDocument expected = DTOGeneratorUtil.getRandomIShopDocument();
        ApiClientService.sendDocumentEPV2Doc(association, expected, SUCCESS);
        ApiClientService.changeIShopDocumentState(admin, retailPoint, expected.getId(), state, SUCCESS);
        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocumentWaitForExpectedState(user, retailPoint, state);

        Assertions.assertThat(actual.getStatus().getStatus()).isEqualTo(state.name());
    }

    @Test
    @Description("Попытка фискализации неподдерживаемого типа чека коррекции SALE_RETURN_CORRECTION на мгм 1.05")
    public void unSupportedCheckCorrectionSaleReturnCorrectionTest() {
        unSupportedCheckCorrectionTypeTest(CheckCorrectionDocType.SALE_RETURN_CORRECTION);
    }

    @Test
    @Description("Попытка фискализации неподдерживаемого типа чека коррекции BUY_RETURN_CORRECTION на мгм 1.05")
    public void unSupportedCheckCorrectionBuyReturnCorrectionTest() {
        unSupportedCheckCorrectionTypeTest(CheckCorrectionDocType.BUY_RETURN_CORRECTION);
    }

    private void unSupportedCheckCorrectionTypeTest(CheckCorrectionDocType docType) {
        String slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_05);
        IShopDocument expected = ApiHelperUtil.sendCheckCorrectionEPV2Doc(docType, association);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);

        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocumentWaitForExpectedState(user, retailPoint, State.FAILED);

        Assertions.assertThat(actual.getStatus().getStatus()).isEqualTo(State.FAILED.name());

        String message = "{\"type\":\"Неподдерживаемый тип чека коррекции\"}";

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(actual.getStatus().getFailureInfo().getType()).isEqualTo("FN_GENERIC_FAILURE");
            softly.assertThat(actual.getStatus().getFailureInfo().getMessage()).isEqualTo(message);
            softly.assertThat(actual.getStatus().getMessage()).isEqualTo(message);
            softly.assertThat(actual.getStatus().getFiscalInfo()).isNull();
        });
        iShopDocumentRootAsserts(actual, expected);
        iShopDocumentPositionsAsserts(actual, expected);
        AssertUtil.iShopDocumentPaymentsAsserts(actual, expected);
    }

    @Test
    @Description("Время в ссылке ofdReceipt должно быть равным значению из qrDate в чеке ИМ, если оно не null")
    public void OfdReceiptHasValidTime5TimesTest() {
        for (int i = 0; i < 5; i++) {
            OfdReceiptHasValidTimeTest();
        }
    }

    private void OfdReceiptHasValidTimeTest() {
        String slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_05);
        ApiClientService.sendDocumentEPV2Doc(association, DTOGeneratorUtil.getRandomCheckDTO(), SUCCESS);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);

        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocumentWaitForExpectedState(user, retailPoint, State.COMPLETED);

        Assertions.assertThat(actual.getStatus().getStatus()).isEqualTo(State.COMPLETED.name());
        String qrDate = actual.getStatus().getFiscalInfo().getQr();
        String ofdReceipt = actual.getStatus().getFiscalInfo().getOfdReceipt();
        Assertions.assertThat(ofdReceipt)
                .contains(qrDate);
    }
}
