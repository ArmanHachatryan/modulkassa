package api.tests.iShopDocument;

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

/** Общие кейсы связанные с документами Интернет-магазина {{base_url}}/fn/v2/doc */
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

    @ParameterizedTest
    @Description("Ручная смена статуса чеков Интернет-магазина")
    @EnumSource(value = State.class,
            names = {"PRINTED"},
            mode = EnumSource.Mode.EXCLUDE)
    public void changeIShopDocumentStateTest(State state) {
        IShopDocument expected = DTOGeneratorUtil.getRandomIShopDocument();
        ApiClientService.sendDocumentEPV2Doc(association, expected, SUCCESS);
        ApiClientService.changeIShopDocumentState(admin, retailPoint, expected.getId(), state, SUCCESS);
        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocumentWaitForExpectedState(user, retailPoint, state);

        Assertions.assertThat(actual.getStatus().getStatus()).isEqualTo(state.name());
    }

    @ParameterizedTest
    @Description("Попытка фискализации неподдерживаемых типов чеков коррекций на мгм 1.05")
    @EnumSource(value = CheckCorrectionDocType.class,
            names = {"SALE_CORRECTION", "BUY_CORRECTION"},
            mode = EnumSource.Mode.EXCLUDE)
    public void unSupportedCheckCorrectionTypeTest(CheckCorrectionDocType docType) {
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

    @RepeatedTest(5)
    @Description("Время в ссылке ofdReceipt должно быть равным значению из qrDate в чеке ИМ, если оно не null")
    public void OfdReceiptHasValidTimeTest() {
        String slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_05);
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
