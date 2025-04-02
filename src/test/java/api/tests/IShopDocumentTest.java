package api.tests;

import api.base.UserAdminBaseAPITest;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ru.modulkassa.common.api.CheckCorrectionDocType;
import ru.modulkassa.common.api.CheckDocType;
import ru.modulkassa.common.api.KKM;
import ru.modulkassa.common.api.State;
import ru.modulkassa.dto.request.IShopDocument;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.dto.response.AssociationInfo;
import ru.modulkassa.dto.response.IShopDocumentFullInfo;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.util.ApiHelperUtil;
import ru.modulkassa.util.HelperUtil;

import static ru.modulkassa.common.api.HttpStatus.SUCCESS;

public class IShopDocumentTest extends UserAdminBaseAPITest {

    protected RetailPoint retailPoint;
    protected String slotId;
    protected AssociationInfo association;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        retailPoint = ApiHelperUtil.createRetailPointDEMOWithFiscalServiceEnabled(user);
        slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_05);
        association = ApiHelperUtil.createAssociationForRetailPoint(user, retailPoint);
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
            softly.assertThat(actual.getCreationDateTime()).isEqualTo(expected.getCheckoutDateTime());
            softly.assertThat(actual.getDocType()).isEqualTo(expected.getDocType());
            softly.assertThat(actual.getDocNum()).isEqualTo(expected.getDocNum());
            softly.assertThat(actual.getRemoteId()).isEqualTo(expected.getId());
            softly.assertThat(actual.getDocSum()).isEqualTo(expected.getResultSum());
            softly.assertThat(actual.getPositions())
                    .usingElementComparator(HelperUtil.COMPARATOR)
                    .isEqualTo(expected.getInventPositions());
        });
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
            softly.assertThat(actual.getCreationDateTime()).isEqualTo(expected.getCheckoutDateTime());
            softly.assertThat(actual.getDocType()).isEqualTo(expected.getDocType());
            softly.assertThat(actual.getDocNum()).isEqualTo(expected.getDocNum());
            softly.assertThat(actual.getRemoteId()).isEqualTo(expected.getId());
            softly.assertThat(actual.getDocSum()).isEqualTo(expected.getResultSum());
            softly.assertThat(actual.getPositions())
                    .usingElementComparator(HelperUtil.COMPARATOR)
                    .isEqualTo(expected.getInventPositions());
        });
    }
}
