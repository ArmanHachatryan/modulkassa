package api.tests;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.assertj.core.api.SoftAssertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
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

public class IShopDocumentFn2_0Test extends UserAdminBaseAPITest {

    protected RetailPoint retailPoint;
    protected String slotId;
    protected AssociationInfo association;
    protected KKM kkm = KKM.BFR_2_0;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        retailPoint = ApiHelperUtil.createRetailPointDEMOFiscalServiceEnabled(user);
        slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, kkm);
        association = ApiHelperUtil.createAssociationForRetailPoint(user, retailPoint);
    }

    @ParameterizedTest
    @Description("Создание и фискализация чеков Интернет-магазина. БФР с мгм 1.2")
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
    }

    @ParameterizedTest
    @Description("Создание и фискализация чеков коррекций. БФР с мгм 1.2")
    @EnumSource(CheckCorrectionDocType.class)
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
    }

    @Test
    @Description("Успешное создание чека коррекци, если в теле correctionInfo documentNum:null и reason:'INDEPENDENT'")
    public void checkCorrectionDocNumIsNullReasonINDEPENDENTTest() {
        IShopDocument expected = DTOGeneratorUtil.getRandomCheckCorrectionDTO();
        expected.getCorrectionInfo().setDocumentNum(null);
        expected.getCorrectionInfo().setReason(Reason.INDEPENDENT.name());
        ApiClientService.sendDocumentEPV2Doc(association, expected, SUCCESS);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);
        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocumentWaitForExpectedState(user, retailPoint, State.COMPLETED);

        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(actual.getStatus().getStatus()).isEqualTo(State.COMPLETED.name());
            softly.assertThat(actual.getCorrectionInfoDTO()).isEqualTo(expected.getCorrectionInfo());
        });
    }
}
