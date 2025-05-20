package api.tests.iShopDocument;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.request.RetailPoint;
import ru.modulkassa.dto.request.atol.DocumentAtolV5;
import ru.modulkassa.dto.response.atol.AfterSendAtolDocument;
import ru.modulkassa.dto.response.atol.AtolReport;
import ru.modulkassa.dto.response.atol.AtolToken;
import ru.modulkassa.dto.response.atol.Payload;
import ru.modulkassa.util.ApiHandlerUtil;
import ru.modulkassa.util.RandomObjectGeneratorUtil;
import ru.modulkassa.util.HelperUtil;

/** Тестирование End point {{url}}/fn/possystem/v5/ */
public class AtolV5Test extends UserAdminBaseAPITest {

    protected RetailPoint retailPoint;

    @Override
    @BeforeEach
    public void setUp() {
        super.setUp();
        retailPoint = RandomObjectGeneratorUtil.getRetailPoint();
        retailPoint.getSettings()
                .setFiscalServiceEnabled(true);

        ApiHandlerUtil.createBlankRetailPoint(user, retailPoint);
    }

    @Test
    @Description("Успешное получение токена")
    public void getTokenTest() {
        AtolToken atolTokenDto = ApiHandlerUtil.getTokenAtolV5(user);

        Assertions.assertThat(atolTokenDto.getError()).isNull();
        Assertions.assertThat(atolTokenDto.getToken()).isNotNull().isNotEmpty();
        Assertions.assertThat(HelperUtil.isAtolTimestamp(atolTokenDto.getTimestamp())).isTrue();
    }

    @Test
    @Description("Успешная отправка чека")
    public void createIShopDocumentTest() {
        AtolToken atolTokenDto = ApiHandlerUtil.getTokenAtolV5(user);
        String slotId = ApiHandlerUtil.bindKKMToRetailPoint(user, admin, retailPoint, KKM.BFR_1_2);
        DocumentAtolV5 document = RandomObjectGeneratorUtil.getAtolV5Document();

        AfterSendAtolDocument response = ApiHandlerUtil
                .createAtolV5Document(atolTokenDto, retailPoint, CheckDocType.SALE.getAtol(), document);

        ApiHandlerUtil.unblockSlotId(admin, slotId);

        Assertions.assertThat(HelperUtil.isGuid(response.getUuid())).isTrue();
        Assertions.assertThat(HelperUtil.isAtolTimestamp(response.getTimestamp())).isTrue();
        Assertions.assertThat(response.getStatus()).isEqualTo(AtolStatus.WAIT.getName());
    }
    @Test
    @Description("Успешная фискализация чека 'Приход' ")
    public void fiscalIShopDocumentSellTest() {
        fiscalIShopDocumentTest(CheckDocType.SALE);
    }

    @Test
    @Description("Успешная фискализация чека 'Возврат прихода' ")
    public void fiscalIShopDocumentSellRefundTest() {
        fiscalIShopDocumentTest(CheckDocType.BUY);
    }

    @Test
    @Description("Успешная фискализация чека 'Расход' ")
    public void fiscalIShopDocumentBuyTest() {
        fiscalIShopDocumentTest(CheckDocType.BUY);
    }

    @Test
    @Description("Успешная фискализация чека 'Возврат расхода' ")
    public void fiscalIShopDocumentBuyRefundTest() {
        fiscalIShopDocumentTest(CheckDocType.BUY_RETURN);
    }

    public void fiscalIShopDocumentTest(CheckDocType docType) {
        KKM kkm = KKM.BFR_1_2;
        AtolToken atolTokenDto = ApiHandlerUtil.getTokenAtolV5(user);
        String slotId = ApiHandlerUtil.bindKKMToRetailPoint(user, admin, retailPoint, kkm);
        DocumentAtolV5 document = RandomObjectGeneratorUtil.getAtolV5Document();

        AfterSendAtolDocument response = ApiHandlerUtil
                .createAtolV5Document(atolTokenDto, retailPoint, docType.getAtol(), document);

        ApiHandlerUtil.unblockSlotId(admin, slotId);

        AtolReport report = ApiHandlerUtil
                .getAtolV5DocumentReportByUUID(retailPoint, response, atolTokenDto, AtolStatus.DONE);

        Assertions.assertThat(report.getStatus()).isEqualTo(AtolStatus.DONE.getName());
        Assertions.assertThat(report.getUuid()).isEqualTo(response.getUuid());
        Assertions.assertThat(HelperUtil.isAtolTimestamp(report.getTimestamp())).isTrue();
        Assertions.assertThat(report.getStatus()).isEqualTo(AtolStatus.DONE.getName());

        Payload payload = report.getPayload();
        Assertions.assertThat(payload.getTotal()).isEqualTo(document.getReceipt().getTotal());
        Assertions.assertThat(payload.getFns_site()).isNotNull();
        Assertions.assertThat(payload.getFn_number()).isEqualTo(kkm.getFn());
        Assertions.assertThat(payload.getShift_number()).isNotNull();
        Assertions.assertThat(HelperUtil.isAtolTimestamp(payload.getReceipt_datetime())).isTrue();
        Assertions.assertThat(payload.getFiscal_receipt_number()).isNotNull();
        Assertions.assertThat(payload.getFiscal_document_number()).isNotNull();
        Assertions.assertThat(payload.getEcr_registration_number()).isNotNull();
        Assertions.assertThat(payload.getEcr_registration_number()).isNotNull();
        Assertions.assertThat(report.getGroup_code()).isNotNull();
        Assertions.assertThat(report.getDaemon_code()).isEqualTo("mk-fn-service");
        Assertions.assertThat(report.getDevice_code()).isEqualTo("mk-pos-device");
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция прихода' ")
    public void fiscalIShopDocumentSellCorrectionTest() {
        fiscalIShopDocumentTest(CheckCorrectionDocType.SALE_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция возврата прихода' ")
    public void fiscalIShopDocumentSellRefundCorrectionTest() {
        fiscalIShopDocumentTest(CheckCorrectionDocType.SALE_RETURN_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция расхода'")
    public void fiscalIShopDocumentBuyCorrectionTest() {
        fiscalIShopDocumentTest(CheckCorrectionDocType.BUY_CORRECTION);
    }

    @Test
    @Description("Успешная фискализация чека 'Коррекция расхода возврата'")
    public void fiscalIShopDocumentBuyRefundCorrectionTest() {
        fiscalIShopDocumentTest(CheckCorrectionDocType.BUY_RETURN_CORRECTION);
    }

    public void fiscalIShopDocumentTest(CheckCorrectionDocType docType) {
        KKM kkm = KKM.BFR_1_2;
        AtolToken atolTokenDto = ApiHandlerUtil.getTokenAtolV5(user);
        String slotId = ApiHandlerUtil.bindKKMToRetailPoint(user, admin, retailPoint, kkm);
        DocumentAtolV5 document = RandomObjectGeneratorUtil.getAtolV5CorrectionDocument();

        AfterSendAtolDocument response = ApiHandlerUtil
                .createAtolV5Document(atolTokenDto, retailPoint, docType.getAtol(), document);

        ApiHandlerUtil.unblockSlotId(admin, slotId);

        AtolReport report = ApiHandlerUtil
                .getAtolV5DocumentReportByUUID(retailPoint, response, atolTokenDto, AtolStatus.DONE);

        Assertions.assertThat(report.getStatus()).isEqualTo(AtolStatus.DONE.getName());
        Assertions.assertThat(report.getUuid()).isEqualTo(response.getUuid());
        Assertions.assertThat(HelperUtil.isAtolTimestamp(report.getTimestamp())).isTrue();
        Payload payload = report.getPayload();
        Assertions.assertThat(payload.getTotal()).isEqualTo(document.getReceipt().getTotal());
        Assertions.assertThat(payload.getFns_site()).isNotNull();
        Assertions.assertThat(payload.getFn_number()).isEqualTo(kkm.getFn());
        Assertions.assertThat(payload.getShift_number()).isNotNull();
        Assertions.assertThat(HelperUtil.isAtolTimestamp(payload.getReceipt_datetime())).isTrue();
        Assertions.assertThat(payload.getFiscal_receipt_number()).isNotNull();
        Assertions.assertThat(payload.getFiscal_document_number()).isNotNull();
        Assertions.assertThat(payload.getEcr_registration_number()).isNotNull();
        Assertions.assertThat(payload.getEcr_registration_number()).isNotNull();
        Assertions.assertThat(report.getGroup_code()).isNotNull();
        Assertions.assertThat(report.getDaemon_code()).isEqualTo("mk-fn-service");
        Assertions.assertThat(report.getDevice_code()).isEqualTo("mk-pos-device");
    }
}
