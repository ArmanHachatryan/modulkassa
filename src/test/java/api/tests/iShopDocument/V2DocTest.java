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
import ru.modulkassa.dto.response.DocumentNumNullError;
import ru.modulkassa.dto.response.Error;
import ru.modulkassa.dto.response.IShopDocumentFullInfo;
import ru.modulkassa.service.ApiClientService;
import ru.modulkassa.util.ApiHelperUtil;
import ru.modulkassa.util.AssertUtil;
import ru.modulkassa.util.DTOGeneratorUtil;

import static ru.modulkassa.common.constants.HttpStatus.SUCCESS;

/** Тестирование End Point {{base_url}}/fn/v2/doc */
public class V2DocTest extends UserAdminBaseAPITest {

    protected RetailPoint retailPoint;
    protected AssociationInfo association;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        retailPoint = ApiHelperUtil.createDEMORetailPointFiscalServiceEnabled(user);
        association = ApiHelperUtil.createAssociationForRetailPoint(user, retailPoint);
    }

    @Test
    @Description("Успешная фискализация чека 'Приход' для Интернет-магазина")
    public void iShopCheckSaleTest() {
        iShopCheckTest(CheckDocType.SALE);
    }

    @Test
    @Description("Успешная фискализация чека 'Возврат прихода' для Интернет-магазина")
    public void iShopCheckReturnTest() {
        iShopCheckTest(CheckDocType.RETURN);
    }

    @Test
    @Description("Успешная фискализация чека 'Расход' для Интернет-магазина")
    public void iShopCheckBuyTest() {
        iShopCheckTest(CheckDocType.BUY);
    }

    @Test
    @Description("Успешная фискализация чека 'Возврат расхода' для Интернет-магазина")
    public void iShopCheckBuyReturnTest() {
        iShopCheckTest(CheckDocType.BUY_RETURN);
    }

    private void iShopCheckTest(CheckDocType docType) {
        String slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_05);
        IShopDocument expected = ApiHelperUtil.sendIShopDocumentByEndPointV2Doc(docType, association);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);

        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocumentWaitForExpectedState(user, retailPoint, State.COMPLETED);

        Assertions.assertThat(actual.getStatus().getStatus()).isEqualTo(State.COMPLETED.name());
        AssertUtil.iShopDocumentRootAsserts(actual, expected);
        AssertUtil.iShopDocumentPositionsAsserts(actual, expected);
        AssertUtil.iShopDocumentFiscalInfoAsserts(actual, expected, docType.getFiscalName(), KKM.BFR_1_05);
        AssertUtil.iShopDocumentStatusAsserts(actual, expected);
        AssertUtil.iShopDocumentPaymentsAsserts(actual, expected);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция прихода' для Интернет-магазина")
    public void iShopCheckSaleCorrectionTest() {
        iShopCheckCorrectionTest(CheckCorrectionDocType.SALE_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция расхода' для Интернет-магазина")
    public void iShopCheckBuyCorrectionTest() {
        iShopCheckCorrectionTest(CheckCorrectionDocType.BUY_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция возврата прихода' для Интернет-магазина")
    public void iShopCheckSaleReturnCorrectionTest() {
        iShopCheckCorrectionTest(CheckCorrectionDocType.SALE_RETURN_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция возврата расхода' для Интернет-магазина")
    public void iShopCheckBuyReturnCorrectionTest() {
        iShopCheckCorrectionTest(CheckCorrectionDocType.BUY_RETURN_CORRECTION);
    }

    private void iShopCheckCorrectionTest(CheckCorrectionDocType docType) {
        String slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_2);
        IShopDocument expected = ApiHelperUtil.sendIShopDocumentByEndPointV2Doc(docType, association);
        ApiClientService.unblockSlotId(admin, slotId, SUCCESS);
        IShopDocumentFullInfo actual = ApiHelperUtil
                .getFirstIShopDocumentWaitForExpectedState(user, retailPoint, State.COMPLETED);

        Assertions.assertThat(actual.getStatus().getStatus()).isEqualTo(State.COMPLETED.name());
        AssertUtil.iShopDocumentRootAsserts(actual, expected);
        AssertUtil.iShopDocumentPositionsAsserts(actual, expected);
        AssertUtil.iShopDocumentFiscalInfoAsserts(actual, expected, docType.getFiscalName(), KKM.BFR_1_2);
        AssertUtil.iShopDocumentStatusAsserts(actual, expected);
    }

    @Test
    @Description("Успешное создание чека коррекци, если в теле correctionInfo documentNum:null и reason:'INDEPENDENT'")
    public void documentNumCanBeNullIfReasonIndependentTest() {
        String slotId = ApiHelperUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_2);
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

    @Test
    @Description("Нельзя создать чек коррекции, если в теле correctionInfo documentNum:null и reason:'BY_ORDER'")
    public void documentNumCantBeNullIfReasonByOrderTest() {
        IShopDocument expected = DTOGeneratorUtil.getRandomCheckCorrectionDTO();
        expected.getCorrectionInfo().setDocumentNum(null);
        expected.getCorrectionInfo().setReason(Reason.BY_ORDER.name());
        DocumentNumNullError actual = ApiClientService.sendDocumentEPV2Doc(association, expected, HttpStatus.BAD_REQUEST)
                .as(DocumentNumNullError.class);

        Error actualErrors = actual.getErrors().get(0);
        SoftAssertions.assertSoftly(softly -> {
            softly.assertThat(actual.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.getCode());
            softly.assertThat(actualErrors.getField()).isEqualTo("correctionInfo");
            softly.assertThat(actualErrors.getRejectedValue().getReason()).isEqualTo(expected.getCorrectionInfo().getReason());
            softly.assertThat(actualErrors.getRejectedValue().getDocumentNum()).isNull();
            softly.assertThat(actualErrors.getRejectedValue().getDocumentDate()).isNotNull();
            softly.assertThat(actualErrors.getDefaultMessage()).isEqualTo("Field should be present");
            softly.assertThat(actual.getPath()).isEqualTo("/fn/v2/doc");
        });
    }
}
