package api.tests;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.request.IShopDocument;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.dto.response.AssociationInfo;
import ru.modulkassa.dto.response.IShopDocumentFullInfo;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.util.ApiHelperUtil;
import ru.modulkassa.util.AssertUtil;
import ru.modulkassa.util.DTOGeneratorUtil;

import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;
import static ru.modulkassa.util.AssertUtil.iShopDocumentPositionsAsserts;
import static ru.modulkassa.util.AssertUtil.iShopDocumentRootAsserts;

public class IShopDocumentFn1_05Test extends UserAdminBaseAPITest {

    protected RetailPoint retailPoint;
    protected String slotId;
    protected AssociationInfo association;
    protected KKM kkm = KKM.BFR_1_05;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        retailPoint = ApiHelperUtil.createRetailPointDEMOFiscalServiceEnabled(user);
        slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, kkm);
        association = ApiHelperUtil.createAssociationForRetailPoint(user, retailPoint);
    }

    @ParameterizedTest
    @Description("Создание и фискализация чеков Интернет-магазина. БФР с мгм 1.05")
    @EnumSource(CheckDocType.class)
    public void successFiscalIShopCheckV2DocTest(CheckDocType docType) {
        IShopDocument expected = ApiHelperUtil.sendCheckEPV2Doc(docType, association);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);

        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocumentWaitForExpectedState(user, retailPoint, State.COMPLETED);

        Assertions.assertThat(actual.getStatus().getStatus()).isEqualTo(State.COMPLETED.name());
        AssertUtil.iShopDocumentRootAsserts(actual, expected);
        AssertUtil.iShopDocumentPositionsAsserts(actual, expected);
        AssertUtil.iShopDocumentFiscalInfoAsserts(actual, expected, docType.getFiscalName(), kkm);
        AssertUtil.iShopDocumentStatusAsserts(actual, expected);
        AssertUtil.iShopDocumentPaymentsAsserts(actual, expected);
    }

    @ParameterizedTest
    @Description("Создание и фискализация чеков коррекций, которые разрешены на мгм 1.05")
    @EnumSource(value = CheckCorrectionDocType.class,
                names = {"SALE_RETURN_CORRECTION", "BUY_RETURN_CORRECTION"},
                mode = EnumSource.Mode.EXCLUDE)
    public void successFiscalIShopCheckCorrectionV2DocTest(CheckCorrectionDocType docType) {
        IShopDocument expected = ApiHelperUtil.sendCheckCorrectionEPV2Doc(docType, association);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);

        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocumentWaitForExpectedState(user, retailPoint, State.COMPLETED);

        Assertions.assertThat(actual.getStatus().getStatus()).isEqualTo(State.COMPLETED.name());
        AssertUtil.iShopDocumentRootAsserts(actual, expected);
        AssertUtil.iShopDocumentPositionsAsserts(actual, expected);
        AssertUtil.iShopDocumentFiscalInfoAsserts(actual, expected, docType.getFiscalName(), kkm);
        AssertUtil.iShopDocumentStatusAsserts(actual, expected);
        AssertUtil.iShopDocumentPaymentsAsserts(actual, expected);
    }

    @ParameterizedTest
    @Description("Создание и не успешная фискализация чеков коррекций, которые не разрешены на мгм 1.05")
    @EnumSource(value = CheckCorrectionDocType.class,
            names = {"SALE_CORRECTION", "BUY_CORRECTION"},
            mode = EnumSource.Mode.EXCLUDE)
    public void unSupportedCheckCorrectionTypeTest(CheckCorrectionDocType docType) {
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

    @RepeatedTest(5)
    @Description("Время в ссылке ofdReceipt должно быть равным значению из qrDate в чеке ИМ, если оно не null. БФР 1.05")
    public void OfdReceiptValidTimeTest() {
        ApiClientService.sendDocumentEPV2Doc(association, DTOGeneratorUtil.getRandomCheckDTO(), SUCCESS);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);

        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocumentWaitForExpectedState(user, retailPoint, State.COMPLETED);

        Assertions.assertThat(actual.getStatus().getStatus()).isEqualTo(State.COMPLETED.name());
        String qrDate = actual.getStatus().getFiscalInfo().getQr();
        String ofdReceipt = actual.getStatus().getFiscalInfo().getOfdReceipt();
        Assertions.assertThat(ofdReceipt).contains(qrDate);
    }
}
