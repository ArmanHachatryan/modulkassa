package api.tests.iShopDocument;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.request.IShopDocument;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.dto.response.AssociationInfo;
import ru.modulkassa.dto.response.IShopDocumentFiscalled;
import ru.modulkassa.util.ApiHandlerUtil;
import ru.modulkassa.util.RandomObjectGeneratorUtil;
import ru.modulkassa.util.RandomDataGeneratorUtil;

import static ru.modulkassa.util.HelperUtil.*;

/** Общие кейсы связанные с документами Интернет-магазина */
public class IShopDocumentTest extends UserAdminBaseAPITest {

    protected RetailPoint retailPoint;
    protected AssociationInfo association;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        retailPoint = RandomObjectGeneratorUtil.getRetailPoint();
        retailPoint.getSettings()
                .setFiscalServiceEnabled(true);

        ApiHandlerUtil.createBlankRetailPoint(user, retailPoint);
        association = ApiHandlerUtil.createAssociationForRetailPoint(user, retailPoint);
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
        IShopDocument iShopDocument = RandomDataGeneratorUtil.generateIShopDocument();
        ApiHandlerUtil.createIShopDocumentByV2Doc(iShopDocument, association);
        ApiHandlerUtil.changeIShopDocumentFiscalState(admin, retailPoint, iShopDocument, state);
        ApiHandlerUtil.getFirstIShopDocumentAfterWaitStateBe(user, retailPoint, state);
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
        String slotId = ApiHandlerUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_05);
        IShopDocument iShopDocument = RandomObjectGeneratorUtil.getAPIIShopDocumentChequeCorrection();
        iShopDocument.setDocType(docType.name());
        ApiHandlerUtil.createIShopDocumentByV2Doc(iShopDocument, association);
        ApiHandlerUtil.unblockSlotId(admin, slotId);

        IShopDocumentFiscalled actual = ApiHandlerUtil
                .getFirstIShopDocumentAfterWaitStateBe(user, retailPoint, State.FAILED);

        String message = "{\"type\":\"Неподдерживаемый тип чека коррекции\"}";
        Assertions.assertThat(actual.getStatus().getFailureInfo().getType()).isEqualTo("FN_GENERIC_FAILURE");
        Assertions.assertThat(actual.getStatus().getFailureInfo().getMessage()).isEqualTo(message);
        Assertions.assertThat(actual.getStatus().getMessage()).isEqualTo(message);
        Assertions.assertThat(actual.getStatus().getFiscalInfo()).isNull();
        iShopDocumentRootAsserts(actual, iShopDocument);
        iShopDocumentPositionsAsserts(actual, iShopDocument);
        iShopDocumentPaymentsAsserts(actual, iShopDocument);
    }
}
