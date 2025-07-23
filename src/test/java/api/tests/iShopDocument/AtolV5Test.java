package api.tests.iShopDocument;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.apiClient.AtolV5ApiClient;
import ru.modulkassa.apiClient.KkmApiClient;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.apiDto.atol.AtolDocument;
import ru.modulkassa.apiDto.atol.AtolDocumentCreateResponse;
import ru.modulkassa.apiDto.atol.AtolReport;
import ru.modulkassa.apiDto.atol.AtolTokenCreateResponse;
import ru.modulkassa.apiDto.atol.Payload;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiFixture.AtolDocumentFixture;
import ru.modulkassa.apiFixture.RetailPointFixture;
import ru.modulkassa.common.constants.AtolStatus;
import ru.modulkassa.common.constants.DocType;
import ru.modulkassa.common.constants.KKM;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.util.FakerDataGenerator;
import ru.modulkassa.util.Helper;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Тестирование End point {{url}}/fn/possystem/v5/
 */
public class AtolV5Test extends UserAdminBaseAPITest {

	protected RetailPoint retailPoint;
	protected static final KKM FFD1_2 = KKM.FFD1_2;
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
	@Description("Проверка ответа после успешной отправки кредов для получение токена")
	public void getTokenTest() {
		assertThat(atolTokenCreateResponse.getError()).isNull();
		assertThat(atolTokenCreateResponse.getToken()).isNotNull().isNotEmpty();
		assertThat(Helper.isAtolTimestamp(atolTokenCreateResponse.getTimestamp())).isTrue();
	}

	@Test
	@Description("Проверка ответа после успешной отправки чека на сервер")
	public void createIShopDocumentTest() {
		AtolDocument document = AtolDocumentFixture.getAtolChequeDocument();
		String docType = FakerDataGenerator.generateChequeDocType().getAtolName();

		AtolDocumentCreateResponse response = AtolV5ApiClient.createAtolV5Document(atolTokenCreateResponse, retailPoint, docType, document);

		assertThat(Helper.isGuid(response.getUuid())).isTrue();
		assertThat(Helper.isAtolTimestamp(response.getTimestamp())).isTrue();
		assertThat(response.getStatus()).isEqualTo(AtolStatus.WAIT.getName());
	}

	@Test
	@Description("Успешная фискализация чека 'sell' ")
	public void fiscalIShopDocumentSellTest() {
		fiscalIShopDocument(DocType.SALE, AtolDocumentFixture.getAtolChequeDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'sell_refund' ")
	public void fiscalIShopDocumentSellRefundTest() {
		fiscalIShopDocument(DocType.RETURN, AtolDocumentFixture.getAtolChequeDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'buy' ")
	public void fiscalIShopDocumentBuyTest() {
		fiscalIShopDocument(DocType.BUY, AtolDocumentFixture.getAtolChequeDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'buy_refund' ")
	public void fiscalIShopDocumentBuyRefundTest() {
		fiscalIShopDocument(DocType.BUY_RETURN, AtolDocumentFixture.getAtolChequeDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'sell_correction'")
	public void fiscalIShopDocumentSellCorrectionTest() {
		fiscalIShopDocument(DocType.SALE_CORRECTION, AtolDocumentFixture.getAtolChequeCorrectionDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'sell_refund_correction'")
	public void fiscalIShopDocumentSellRefundCorrectionTest() {
		fiscalIShopDocument(DocType.SALE_RETURN_CORRECTION, AtolDocumentFixture.getAtolChequeCorrectionDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'buy_correction'")
	public void fiscalIShopDocumentBuyCorrectionTest() {
		fiscalIShopDocument(DocType.BUY_CORRECTION, AtolDocumentFixture.getAtolChequeCorrectionDocument());
	}

	@Test
	@Description("Успешная фискализация чека 'buy_refund_correction'")
	public void fiscalIShopDocumentBuyRefundCorrectionTest() {
		fiscalIShopDocument(DocType.BUY_RETURN_CORRECTION, AtolDocumentFixture.getAtolChequeCorrectionDocument());
	}

	public void fiscalIShopDocument(DocType docType, AtolDocument document) {
		String slotId = KkmApiClient.bindKkmToRetailPointAndGetSlotId(user, admin, retailPoint, FFD1_2);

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
		assertThat(payload.getFn_number()).isEqualTo(FFD1_2.getFn());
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
