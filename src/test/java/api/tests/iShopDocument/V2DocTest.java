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
import ru.modulkassa.dto.response.DocumentNumNullError;
import ru.modulkassa.dto.response.Error;
import ru.modulkassa.dto.response.IShopDocumentFiscalled;
import ru.modulkassa.util.ApiHandlerUtil;
import ru.modulkassa.util.RandomObjectGeneratorUtil;

import static ru.modulkassa.util.HelperUtil.*;

/** Тестирование End Point {{base_url}}/fn/v2/doc */
public class V2DocTest extends UserAdminBaseAPITest {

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
        KKM kkm = KKM.BFR_1_05;
        String slotId = ApiHandlerUtil.bindKKMToRetailPoint(user, admin, retailPoint, kkm);
        IShopDocument iShopDocument = RandomObjectGeneratorUtil.getAPIIShopDocumentCheque();
        iShopDocument.setDocType(docType.name());
        ApiHandlerUtil.createIShopDocumentByV2Doc(iShopDocument, association);
        ApiHandlerUtil.unblockSlotId(admin, slotId);

        IShopDocumentFiscalled actual = ApiHandlerUtil
                .getFirstIShopDocumentAfterWaitStateBe(user, retailPoint, State.COMPLETED);

        iShopDocumentRootAsserts(actual, iShopDocument);
        iShopDocumentPositionsAsserts(actual, iShopDocument);
        iShopDocumentFiscalInfoAsserts(actual, iShopDocument, docType.getFiscalName(), kkm);
        iShopDocumentStatusAsserts(actual, iShopDocument);
        iShopDocumentPaymentsAsserts(actual, iShopDocument);
        iShopOfdReceiptAssert(actual);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция прихода' для Интернет-магазина")
    public void iShopCheckSaleCorrectionTest() {
        iShopCheckTest(CheckCorrectionDocType.SALE_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция расхода' для Интернет-магазина")
    public void iShopCheckBuyCorrectionTest() {
        iShopCheckTest(CheckCorrectionDocType.BUY_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция возврата прихода' для Интернет-магазина")
    public void iShopCheckSaleReturnCorrectionTest() {
        iShopCheckTest(CheckCorrectionDocType.SALE_RETURN_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция возврата расхода' для Интернет-магазина")
    public void iShopCheckBuyReturnCorrectionTest() {
        iShopCheckTest(CheckCorrectionDocType.BUY_RETURN_CORRECTION);
    }

    private void iShopCheckTest(CheckCorrectionDocType docType) {
        KKM kkm = KKM.BFR_1_2;
        String slotId = ApiHandlerUtil.bindKKMToRetailPoint(user, admin, retailPoint, kkm);

        IShopDocument iShopDocument = RandomObjectGeneratorUtil.getAPIIShopDocumentChequeCorrection();
        iShopDocument.setDocType(docType.name());
        ApiHandlerUtil.createIShopDocumentByV2Doc(iShopDocument, association);
        ApiHandlerUtil.unblockSlotId(admin, slotId);
        IShopDocumentFiscalled actual = ApiHandlerUtil
                .getFirstIShopDocumentAfterWaitStateBe(user, retailPoint, State.COMPLETED);

        iShopDocumentRootAsserts(actual, iShopDocument);
        iShopDocumentPositionsAsserts(actual, iShopDocument);
        iShopDocumentFiscalInfoAsserts(actual, iShopDocument, docType.getFiscalName(), kkm);
        iShopDocumentStatusAsserts(actual, iShopDocument);
    }

    @Test
    @Description("Успешное создание чека коррекци, если в теле correctionInfo documentNum:null и reason:'INDEPENDENT'")
    public void documentNumCanBeNullIfReasonIndependentTest() {
        String slotId = ApiHandlerUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_2);
        IShopDocument iShopDocument = RandomObjectGeneratorUtil.getAPIIShopDocumentChequeCorrection();
        iShopDocument.getCorrectionInfo().setDocumentNum(null);
        iShopDocument.getCorrectionInfo().setReason(Reason.INDEPENDENT.name());

        ApiHandlerUtil.createIShopDocumentByV2Doc(iShopDocument, association);
        ApiHandlerUtil.unblockSlotId(admin, slotId);
        IShopDocumentFiscalled actual = ApiHandlerUtil
                .getFirstIShopDocumentAfterWaitStateBe(user, retailPoint, State.COMPLETED);

        Assertions.assertThat(actual.getCorrectionInfoDTO()).isEqualTo(iShopDocument.getCorrectionInfo());
    }

    @Test
    @Description("Нельзя создать чек коррекции, если в теле correctionInfo documentNum:null и reason:'BY_ORDER'")
    public void documentNumCantBeNullIfReasonByOrderTest() {
        IShopDocument document = RandomObjectGeneratorUtil.getAPIIShopDocumentChequeCorrection();
        document.getCorrectionInfo().setDocumentNum(null);
        document.getCorrectionInfo().setReason(Reason.BY_ORDER.name());
        DocumentNumNullError response = ApiHandlerUtil.createBadIShopDocument(document, association);

        Error actualErrors = response.getErrors().get(0);

        Assertions.assertThat(response.getStatus()).isEqualTo(HttpStatus.BAD_REQUEST.getCode());
        Assertions.assertThat(actualErrors.getField()).isEqualTo("correctionInfo");
        Assertions.assertThat(actualErrors.getRejectedValue().getReason()).isEqualTo(document.getCorrectionInfo().getReason());
        Assertions.assertThat(actualErrors.getRejectedValue().getDocumentNum()).isNull();
        Assertions.assertThat(actualErrors.getRejectedValue().getDocumentDate()).isNotNull();
        Assertions.assertThat(actualErrors.getDefaultMessage()).isEqualTo("Field should be present");
        Assertions.assertThat(response.getPath()).isEqualTo("/fn/v2/doc");
    }
}
