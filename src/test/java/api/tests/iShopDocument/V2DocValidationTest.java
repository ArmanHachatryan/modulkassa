package api.tests.iShopDocument;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.InventPosition;
import ru.modulkassa.dto.MoneyPosition;
import ru.modulkassa.dto.request.IShopDocument;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.dto.request.SupplierInfo;
import ru.modulkassa.dto.response.AssociationInfo;
import ru.modulkassa.dto.response.IShopDocumentBadRequest;
import ru.modulkassa.dto.response.Error;
import ru.modulkassa.util.ApiHandlerUtil;
import ru.modulkassa.util.HelperUtil;
import ru.modulkassa.util.RandomDataGeneratorUtil;
import ru.modulkassa.util.RandomObjectGeneratorUtil;

/**
 * Тестирование валидации полей в End Point {{base_url}}/fn/v2/doc
 */
public class V2DocValidationTest extends UserAdminBaseAPITest {

    protected RetailPoint retailPoint;
    protected AssociationInfo association;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        retailPoint = RandomObjectGeneratorUtil.getRetailPoint();
        retailPoint.getSettings().setFiscalServiceEnabled(true);

        ApiHandlerUtil.createBlankRetailPoint(user, retailPoint);
        association = ApiHandlerUtil.createAssociationForRetailPoint(user, retailPoint);
    }

    @Test
    @Description("Нельзя создать чек коррекции, если в теле correctionInfo documentNum:null и reason:'BY_ORDER'")
    public void documentNumCantBeNullIfReasonByOrderTest() {
        IShopDocument document = RandomObjectGeneratorUtil.getAPIIShopDocumentChequeCorrection();
        document.getCorrectionInfo().setDocumentNum(null);
        document.getCorrectionInfo().setReason(Reason.BY_ORDER.name());
        IShopDocumentBadRequest response = ApiHandlerUtil.createBadIShopDocument(document, association);

        Error actualErrors = response.getErrors().get(0);
        HelperUtil.apiV2DocIShopDocumentBadRequestAsserts(response);
        Assertions.assertThat(actualErrors.getField()).isEqualTo("correctionInfo");
        Assertions.assertThat(actualErrors.getRejectedValue().getReason()).isEqualTo(document.getCorrectionInfo().getReason());
        Assertions.assertThat(actualErrors.getRejectedValue().getDocumentNum()).isNull();
        Assertions.assertThat(actualErrors.getRejectedValue().getDocumentDate()).isNotNull();
        Assertions.assertThat(actualErrors.getDefaultMessage()).isEqualTo("Field should be present");
    }

    @Test
    @Description("Нельзя создать чек коррекции, если нет correctionInfo")
    public void chequeCorrectionWithoutCorrectionInfoTest() {
        chequeCorrectionWithoutCorrectionInfoTest(CheckCorrectionDocType.SALE_RETURN_CORRECTION);
        chequeCorrectionWithoutCorrectionInfoTest(CheckCorrectionDocType.SALE_CORRECTION);
        chequeCorrectionWithoutCorrectionInfoTest(CheckCorrectionDocType.BUY_RETURN_CORRECTION);
        chequeCorrectionWithoutCorrectionInfoTest(CheckCorrectionDocType.BUY_CORRECTION);
    }

    private void chequeCorrectionWithoutCorrectionInfoTest(CheckCorrectionDocType checkCorrectionDocType) {
        IShopDocument document = RandomObjectGeneratorUtil.getAPIIShopDocumentChequeCorrection();
        document.setCorrectionInfo(null);
        document.setDocType(checkCorrectionDocType.name());
        IShopDocumentBadRequest response = ApiHandlerUtil.createBadIShopDocument(document, association);

        HelperUtil.apiV2DocIShopDocumentBadRequestAsserts(response);
        Assertions.assertThat(response.getCode()).isEqualTo("CORRECTION_DOC_TYPE_INCORRECT");
        Assertions.assertThat(response.getMessage())
                .isEqualTo("Для документа типа %s обязательно необходимо указать correctionInfo", checkCorrectionDocType);
    }

    @Test
    @Description("Нельзя создать простой чек и указать correctionInfo")
    public void chequeWithCorrectionInfoTest() {
        chequeWithCorrectionInfoTest(CheckDocType.SALE);
        chequeWithCorrectionInfoTest(CheckDocType.BUY);
        chequeWithCorrectionInfoTest(CheckDocType.BUY_RETURN);
        chequeWithCorrectionInfoTest(CheckDocType.RETURN);
    }

    private void chequeWithCorrectionInfoTest(CheckDocType checkDocType) {
        IShopDocument document = RandomObjectGeneratorUtil.getAPIIShopDocumentChequeCorrection();
        document.setDocType(checkDocType.name());
        IShopDocumentBadRequest response = ApiHandlerUtil.createBadIShopDocument(document, association);

        Assertions.assertThat(response.getCode()).isEqualTo("CORRECTION_DOC_TYPE_INCORRECT");
        Assertions.assertThat(response.getMessage())
                .isEqualTo("Некорректный тип документа - чека коррекции %s. Корректные: %s, %s, %s, %s",
                        checkDocType, CheckCorrectionDocType.SALE_CORRECTION,
                        CheckCorrectionDocType.SALE_RETURN_CORRECTION,
                        CheckCorrectionDocType.BUY_CORRECTION,
                        CheckCorrectionDocType.BUY_RETURN_CORRECTION);

        HelperUtil.apiV2DocIShopDocumentBadRequestAsserts(response);
    }

    @Test
    @Description("Нельзя создать чек указав agentInfo, но не указав supplierInfo")
    public void chequeWithAgentInfoButWithoutSupplerInfoTest() {
        IShopDocument document = RandomObjectGeneratorUtil.getAPIIShopDocumentCheque();
        document.getInventPositions().get(0).setAgentInfo(RandomObjectGeneratorUtil.getAgentInfo());
        agentInfoAndSupplerInfoTest(document);
    }

    @Test
    @Description("Нельзя создать чек указав supplierInfo, но не указав agentInfo")
    public void chequeWithoutAgentInfoButWithSupplerInfoTest() {
        IShopDocument document = RandomObjectGeneratorUtil.getAPIIShopDocumentCheque();
        document.getInventPositions().get(0).setSupplierInfo(RandomObjectGeneratorUtil.getSupplierInfo());
        agentInfoAndSupplerInfoTest(document);
    }

    private void agentInfoAndSupplerInfoTest(IShopDocument document) {
        IShopDocumentBadRequest response = ApiHandlerUtil.createBadIShopDocument(document, association);

        HelperUtil.apiV2DocIShopDocumentBadRequestAsserts(response);
        Assertions.assertThat(response.getMessage()).isEqualTo("Validation failed for object='documentDTO'. Error count: 1");

        Error error = response.getErrors().get(0);
        Assertions.assertThat(error.getCode()).isEqualTo("NotNullAgentInfoOrSupplierInfoInnName");
        Assertions.assertThat(error.getDefaultMessage()).isEqualTo("На уровне позиции при наличии "
                + "agentInfo не должны отсутствовать в supplierInfo свойства inn и name. И наоборот "
                + "при наличии в supplierInfo inn или name не должен отсутствовать agentInfo.");
    }

    @Test
    @Description("Нельзя создать чек указав agentInfo, а в supplierInfo занулить name")
    public void chequeWithAgentInfoButSupplerInfoNameIsNullTest() {
        IShopDocument document = RandomObjectGeneratorUtil.getAPIIShopDocumentCheque();
        InventPosition documentInventPosition = document.getInventPositions().get(0);
        SupplierInfo supplierInfo = RandomObjectGeneratorUtil.getSupplierInfo();
        supplierInfo.setName(null);
        documentInventPosition.setAgentInfo(RandomObjectGeneratorUtil.getAgentInfo());
        documentInventPosition.setSupplierInfo(supplierInfo);
        supplerInfoTest(document);
    }

    @Test
    @Description("Нельзя создать чек указав agentInfo, а в supplierInfo занулить inn")
    public void chequeWithAgentInfoButSupplerInfoWithNullInnTest() {
        IShopDocument document = RandomObjectGeneratorUtil.getAPIIShopDocumentCheque();
        InventPosition documentInventPosition = document.getInventPositions().get(0);
        SupplierInfo supplierInfo = RandomObjectGeneratorUtil.getSupplierInfo();
        supplierInfo.setInn(null);
        documentInventPosition.setAgentInfo(RandomObjectGeneratorUtil.getAgentInfo());
        documentInventPosition.setSupplierInfo(supplierInfo);
        supplerInfoTest(document);

    }

    private void supplerInfoTest(IShopDocument document) {
        IShopDocumentBadRequest response = ApiHandlerUtil.createBadIShopDocument(document, association);

        HelperUtil.apiV2DocIShopDocumentBadRequestAsserts(response);
        Error error = response.getErrors().get(0);
        Assertions.assertThat(error.getCode()).isEqualTo("NotNullAgentInfoOrSupplierInfoInnName");
        Assertions.assertThat(error.getDefaultMessage()).isEqualTo("На уровне позиции при наличии agentInfo не должны отсутствовать в supplierInfo свойства inn и name. " + "И наоборот при наличии в supplierInfo inn или name не должен отсутствовать agentInfo.");

        Assertions.assertThat(response.getMessage()).isEqualTo("Validation failed for object='documentDTO'. Error count: 1");
    }

    @Test
    @Description("Нельзя создать чек указав agentInfo, а в supplierInfo указать пустой inn и name")
    public void chequeWithAgentInfoButSupplerInfoWithEmptyInnAndNameTest() {
        IShopDocument document = RandomObjectGeneratorUtil.getAPIIShopDocumentCheque();
        InventPosition documentInventPosition = document.getInventPositions().get(0);
        documentInventPosition.setAgentInfo(RandomObjectGeneratorUtil.getAgentInfo());

        SupplierInfo supplierInfo = RandomObjectGeneratorUtil.getSupplierInfo();
        supplierInfo.setInn("");
        supplierInfo.setName("");
        documentInventPosition.setSupplierInfo(supplierInfo);

        IShopDocumentBadRequest response = ApiHandlerUtil.createBadIShopDocument(document, association);

        HelperUtil.apiV2DocIShopDocumentBadRequestAsserts(response);

        for (var error : response.getErrors()) {
            if (error.getCode().equals("Inn")) {
                Assertions.assertThat(error.getDefaultMessage()).isEqualTo("ИНН должен быть длиной 10 или 12 цифр");
            } else if (error.getCode().equals("Size")) {
                Assertions.assertThat(error.getDefaultMessage()).isEqualTo("Длина должна быть от 1 до 256 символов");
            }
        }

        Assertions.assertThat(response.getMessage()).isEqualTo("Validation failed for object='documentDTO'. Error count: 2");
    }

    @Test
    @Description("Сумма документа должна совпадать с суммой оплат")
    public void amountsNotMatchTest() {
        IShopDocument document = RandomObjectGeneratorUtil.getAPIIShopDocumentCheque();
        MoneyPosition moneyPosition = document.getMoneyPositions().get(0);
        double oldSum = moneyPosition.getSum();
        double newSum = RandomDataGeneratorUtil.generatePrice();
        moneyPosition.setSum(newSum);

        IShopDocumentBadRequest response = ApiHandlerUtil.createBadIShopDocument(document, association);

        HelperUtil.apiV2DocIShopDocumentBadRequestAsserts(response);
        Assertions.assertThat(response.getCode()).isEqualTo("AMOUNTS_NOT_MATCH");
        Assertions.assertThat(response.getMessage()).isEqualTo("Сумма документа %s не совпадает с суммой оплат %s",
                oldSum,
                newSum);
    }
}
