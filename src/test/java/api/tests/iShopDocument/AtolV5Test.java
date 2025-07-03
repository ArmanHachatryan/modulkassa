package api.tests.iShopDocument;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.apiClient.AtolV5ApiClient;
import ru.modulkassa.apiClient.KkmApiClient;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.common.constants.AtolStatus;
import ru.modulkassa.common.constants.DocType;
import ru.modulkassa.common.constants.KKM;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.dto.atol.AtolDocument;
import ru.modulkassa.dto.atol.AtolDocumentCreateResponse;
import ru.modulkassa.dto.atol.AtolReport;
import ru.modulkassa.dto.atol.AtolTokenCreateResponse;
import ru.modulkassa.dto.atol.Payload;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.fixture.AtolDocumentFixture;
import ru.modulkassa.fixture.RetailPointFixture;
import ru.modulkassa.util.FakerDataGenerator;
import ru.modulkassa.util.Helper;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Тестирование End point {{url}}/fn/possystem/v5/
 */
public class AtolV5Test extends UserAdminBaseAPITest {

	protected RetailPoint retailPoint;
	protected KKM fn1_2 = KKM.FN1_2;
	private AtolTokenCreateResponse atolTokenCreateResponse;

	@Override
	@BeforeEach
	public void setUp() {
		super.setUp();
		retailPoint = RetailPointFixture.getRetailPoint();
		retailPoint.getSettings().setFiscalServiceEnabled(true);
		RetailPointApiClient.createRetailPoint(user, RetailPointType.EMPTY, retailPoint);
		atolTokenCreateResponse = AtolV5ApiClient.getTokenAtolV5(user);
	}

	@Test
	@Description("Успешное получение токена")
	public void getTokenTest() {
		assertThat(atolTokenCreateResponse.getError()).isNull();
		assertThat(atolTokenCreateResponse.getToken()).isNotNull().isNotEmpty();
		assertThat(Helper.isAtolTimestamp(atolTokenCreateResponse.getTimestamp())).isTrue();
	}

	@Test
	@Description("Успешная отправка чека")
	public void createIShopDocumentTest() {
		AtolDocument document = AtolDocumentFixture.getAtolChequeDocument();
		String docType = FakerDataGenerator.generateChequeDocType().getAtolName();

		AtolDocumentCreateResponse response = AtolV5ApiClient.createAtolV5Document(atolTokenCreateResponse, retailPoint, docType, document);

		assertThat(Helper.isGuid(response.getUuid())).isTrue();
		assertThat(Helper.isAtolTimestamp(response.getTimestamp())).isTrue();
		assertThat(response.getStatus()).isEqualTo(AtolStatus.WAIT.getName());
	}

	@Test
	@Description("Успешная фискализация чека 'Приход' ")
	public void fiscalIShopDocumentSellTest() {
		fiscalIShopDocumentTest(DocType.SALE, AtolDocumentFixture.getAtolChequeDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'Возврат прихода' ")
	public void fiscalIShopDocumentSellRefundTest() {
		fiscalIShopDocumentTest(DocType.RETURN, AtolDocumentFixture.getAtolChequeDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'Расход' ")
	public void fiscalIShopDocumentBuyTest() {
		fiscalIShopDocumentTest(DocType.BUY, AtolDocumentFixture.getAtolChequeDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'Возврат расхода' ")
	public void fiscalIShopDocumentBuyRefundTest() {
		fiscalIShopDocumentTest(DocType.BUY_RETURN, AtolDocumentFixture.getAtolChequeDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'sell_correction'")
	public void fiscalIShopDocumentSellCorrectionTest() {
		fiscalIShopDocumentTest(DocType.SALE_CORRECTION, AtolDocumentFixture.getAtolChequeCorrectionDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'sell_refund_correction'")
	public void fiscalIShopDocumentSellRefundCorrectionTest() {
		fiscalIShopDocumentTest(DocType.SALE_RETURN_CORRECTION, AtolDocumentFixture.getAtolChequeCorrectionDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'buy_correction'")
	public void fiscalIShopDocumentBuyCorrectionTest() {
		fiscalIShopDocumentTest(DocType.BUY_CORRECTION, AtolDocumentFixture.getAtolChequeCorrectionDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'buy_refund_correction'")
	public void fiscalIShopDocumentBuyRefundCorrectionTest() {
		fiscalIShopDocumentTest(DocType.BUY_RETURN_CORRECTION, AtolDocumentFixture.getAtolChequeCorrectionDocument());
	}

	public void fiscalIShopDocumentTest(DocType docType, AtolDocument document) {
		String slotId = KkmApiClient.bindKkmToRetailPointAndGetSlotId(user, admin, retailPoint, fn1_2);

		AtolDocumentCreateResponse response = AtolV5ApiClient
				.createAtolV5Document(atolTokenCreateResponse, retailPoint, docType.getAtolName(), document);

		KkmApiClient.unblockSlotId(admin, slotId);
		AtolReport report = AtolV5ApiClient
				.getAtolV5DocumentReportByUUID(retailPoint, response, atolTokenCreateResponse, AtolStatus.DONE);

		Payload payload = report.getPayload();
		assertThat(report.getStatus()).isEqualTo(AtolStatus.DONE.getName());
		assertThat(report.getUuid()).isEqualTo(response.getUuid());
		assertThat(Helper.isAtolTimestamp(report.getTimestamp())).isTrue();
		assertThat(report.getStatus()).isEqualTo(AtolStatus.DONE.getName());
		assertThat(payload.getTotal()).isEqualTo(document.getReceipt().getTotal());
		assertThat(payload.getFns_site()).isNotNull();
		assertThat(payload.getFn_number()).isEqualTo(fn1_2.getFn());
		assertThat(payload.getShift_number()).isNotNull();
		assertThat(Helper.isAtolTimestamp(payload.getReceipt_datetime())).isTrue();
		assertThat(payload.getFiscal_receipt_number()).isNotNull();
		assertThat(payload.getFiscal_document_number()).isNotNull();
		assertThat(payload.getEcr_registration_number()).isNotNull();
		assertThat(payload.getEcr_registration_number()).isNotNull();
		assertThat(report.getGroup_code()).isNotNull();
		assertThat(report.getDaemon_code()).isEqualTo("mk-fn-service");
		assertThat(report.getDevice_code()).isEqualTo("mk-pos-device");
	}
}
