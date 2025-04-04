package api.tests;

import api.base.UserAdminBaseAPITest;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ru.modulkassa.common.api.*;
import ru.modulkassa.dto.request.IShopDocument;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.dto.response.AssociationInfo;
import ru.modulkassa.dto.response.FiscalInfo;
import ru.modulkassa.dto.response.IShopDocumentFullInfo;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.util.ApiHelperUtil;
import ru.modulkassa.util.HelperUtil;

import static ru.modulkassa.common.api.HttpStatus.SUCCESS;

public class IShopDocumentFn1_05Test extends UserAdminBaseAPITest {

    protected RetailPoint retailPoint;
    protected String slotId;
    protected AssociationInfo association;
    protected KKM kkm = KKM.BFR_1_05;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        retailPoint = ApiHelperUtil.createRetailPointDEMOWithFiscalServiceEnabled(user);
        slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, kkm);
        association = ApiHelperUtil.createAssociationForRetailPoint(user, retailPoint);
    }

    private static void iShopBaseAsserts(IShopDocumentFullInfo actual, IShopDocument expected) {
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(actual.getCreationDateTime()).isEqualTo(expected.getCheckoutDateTime());
            softly.assertThat(actual.getDocType()).isEqualTo(expected.getDocType());
            softly.assertThat(actual.getDocNum()).isEqualTo(expected.getDocNum());
            softly.assertThat(actual.getRemoteId()).isEqualTo(expected.getId());
            softly.assertThat(actual.getDocSum()).isEqualTo(expected.getResultSum());
            softly.assertThat(actual.getTaxMode()).isEqualTo(expected.getTaxMode());

            softly.assertThat(actual.getPositions())
                    .usingElementComparator(HelperUtil.COMPARATOR)
                    .isEqualTo(expected.getInventPositions());
        });
    }

    @ParameterizedTest
    @EnumSource(CheckDocType.class)
    public void successFiscalIShopCheckV2DocTest(CheckDocType docType) {
        IShopDocument expected = ApiHelperUtil.sendCheckEPV2Doc(docType, association);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);

        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocument(user, retailPoint, State.COMPLETED);

        Assertions.assertThat(State.COMPLETED.name()).isEqualTo(actual.getStatus().getStatus());

        SoftAssertions.assertSoftly(softly -> {
            Assertions.assertThat(actual.getStatus().getFiscalInfo().getCheckType()).isEqualTo(docType.getFiscalName());
            softly.assertThat(actual.getStatus().getMessage()).isEqualTo(TextMessage.COMPLETED_WITH_NO_CALLBACK);
            softly.assertThat(HelperUtil.deleteSecondsFromDate(actual.getStatus().getTimeStatusChanged()))
                    .isEqualTo(HelperUtil.deleteSecondsFromDate(expected.getCheckoutDateTime()));

            FiscalInfo actualFiscalInfo = actual.getStatus().getFiscalInfo();
            softly.assertThat(actualFiscalInfo.getKktNumber()).isEqualTo(kkm.getSerialNo());
            softly.assertThat(actualFiscalInfo.getFnNumber()).isEqualTo(kkm.getFn());
            softly.assertThat(actualFiscalInfo.getSum()).isEqualTo(expected.getResultSum());
            softly.assertThat(actualFiscalInfo.getFnDocNumber()).isNotNull();
            softly.assertThat(actualFiscalInfo.getShiftNumber()).isNotNull();
            softly.assertThat(actualFiscalInfo.getCheckNumber()).isNotNull();
            softly.assertThat(actualFiscalInfo.getFnDocNumber()).isNotNull();
            softly.assertThat(HelperUtil.deleteSecondsFromDate(actualFiscalInfo.getDate()))
                    .isEqualTo(HelperUtil.deleteSecondsFromDate(expected.getCheckoutDateTime()));
        });
        iShopBaseAsserts(actual, expected);
    }

    @ParameterizedTest
    @EnumSource(value = CheckCorrectionDocType.class,
                names = {"SALE_RETURN_CORRECTION", "BUY_RETURN_CORRECTION"},
                mode = EnumSource.Mode.EXCLUDE)
    public void successFiscalIShopCheckCorrectionV2DocTest(CheckCorrectionDocType docType) {
        IShopDocument expected = ApiHelperUtil.sendCheckCorrectionEPV2Doc(docType, association);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);

        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocument(user, retailPoint, State.COMPLETED);

        Assertions.assertThat(State.COMPLETED.name()).isEqualTo(actual.getStatus().getStatus());
        SoftAssertions.assertSoftly(softly -> {
            Assertions.assertThat(actual.getStatus().getFiscalInfo().getCheckType()).isEqualTo(docType.getFiscalName());
            softly.assertThat(actual.getStatus().getMessage()).isEqualTo(TextMessage.COMPLETED_WITH_NO_CALLBACK);
            softly.assertThat(HelperUtil.deleteSecondsFromDate(actual.getStatus().getTimeStatusChanged()))
                    .isEqualTo(HelperUtil.deleteSecondsFromDate(expected.getCheckoutDateTime()));

            FiscalInfo actualFiscalInfo = actual.getStatus().getFiscalInfo();
            softly.assertThat(actualFiscalInfo.getKktNumber()).isEqualTo(kkm.getSerialNo());
            softly.assertThat(actualFiscalInfo.getFnNumber()).isEqualTo(kkm.getFn());
            softly.assertThat(actualFiscalInfo.getSum()).isEqualTo(expected.getResultSum());
            softly.assertThat(actualFiscalInfo.getFnDocNumber()).isNotNull();
            softly.assertThat(actualFiscalInfo.getShiftNumber()).isNotNull();
            softly.assertThat(actualFiscalInfo.getCheckNumber()).isNotNull();
            softly.assertThat(actualFiscalInfo.getFnDocNumber()).isNotNull();
            softly.assertThat(HelperUtil.deleteSecondsFromDate(actualFiscalInfo.getDate()))
                    .isEqualTo(HelperUtil.deleteSecondsFromDate(expected.getCheckoutDateTime()));
        });
        iShopBaseAsserts(actual, expected);
    }

    @ParameterizedTest
    @EnumSource(value = CheckCorrectionDocType.class,
            names = {"SALE_CORRECTION", "BUY_CORRECTION"},
            mode = EnumSource.Mode.EXCLUDE)
    public void unSupportedCheckCorrectionTypeTest(CheckCorrectionDocType docType) {
        IShopDocument expected = ApiHelperUtil.sendCheckCorrectionEPV2Doc(docType, association);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);

        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocument(user, retailPoint, State.FAILED);

        Assertions.assertThat(State.FAILED.name()).isEqualTo(actual.getStatus().getStatus());

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(actual.getStatus().getFailureInfo().getType()).isEqualTo(TextMessage.FN_GENERIC_FAILURE);
            softly.assertThat(actual.getStatus().getFailureInfo().getMessage()).isEqualTo(TextMessage.UNSUPPORTED);
            softly.assertThat(actual.getStatus().getMessage()).isEqualTo(TextMessage.UNSUPPORTED);
            softly.assertThat(actual.getStatus().getFiscalInfo()).isNull();
        });
        iShopBaseAsserts(actual, expected);
    }
}
