package api.tests.iShopDocument;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.apiClient.AssociationApiClient;
import ru.modulkassa.apiClient.KkmApiClient;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.apiClient.V2DocApiClient;
import ru.modulkassa.common.constants.DocType;
import ru.modulkassa.common.constants.KKM;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.common.constants.State;
import ru.modulkassa.dto.iShopDocument.Association;
import ru.modulkassa.dto.iShopDocument.IShopDocumentFiscalized;
import ru.modulkassa.dto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.fixture.IShopDocumentFixture;
import ru.modulkassa.fixture.RetailPointFixture;
import ru.modulkassa.util.FakerDataGenerator;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.modulkassa.util.Helper.iShopDocumentPaymentsAsserts;
import static ru.modulkassa.util.Helper.iShopDocumentPositionsAsserts;
import static ru.modulkassa.util.Helper.iShopDocumentRootAsserts;

/**
 * Общие кейсы связанные с документами Интернет-магазина
 */
public class IShopDocumentTest extends UserAdminBaseAPITest {

	protected RetailPoint retailPoint;
	protected Association association;

	@Override
	@BeforeEach
	public void setUp() {
		super.setUp();
		retailPoint = RetailPointFixture.getRetailPoint();
		retailPoint.getSettings().setFiscalServiceEnabled(true);
		RetailPointApiClient.createRetailPoint(user, RetailPointType.EMPTY, retailPoint);
		association = AssociationApiClient.createAssociationForRetailPoint(user, retailPoint);
	}

	@Test
	@Description("Ручная смена статуса у чека Интернет-магазина с QUEUED на FAILED")
	public void changeIShopDocumentStateFailedTest() {
		IShopDocumentRequest document = FakerDataGenerator.generateIShopDocument();

		V2DocApiClient.createIShopDocumentByV2Doc(document, association);
		ru.modulkassa.apiClient.IShopDocument.changeIShopDocumentFiscalState(admin, retailPoint, document, State.FAILED);
		ru.modulkassa.apiClient.IShopDocument.getFirstIShopDocumentAfterWaitStateBe(user, retailPoint, State.FAILED);
	}

	@Test
	@Description("Ручная смена статуса у чека Интернет-магазина с PENDING на FAILED")
	public void changeIShopDocumentStatePendingTest() {
		IShopDocumentRequest document = FakerDataGenerator.generateIShopDocument();

		V2DocApiClient.createIShopDocumentByV2Doc(document, association);
		ru.modulkassa.apiClient.IShopDocument.changeIShopDocumentFiscalState(admin, retailPoint, document, State.PENDING);
		ru.modulkassa.apiClient.IShopDocument.getFirstIShopDocumentAfterWaitStateBe(user, retailPoint, State.PENDING);
		ru.modulkassa.apiClient.IShopDocument.changeIShopDocumentFiscalState(admin, retailPoint, document, State.FAILED);
		ru.modulkassa.apiClient.IShopDocument.getFirstIShopDocumentAfterWaitStateBe(user, retailPoint, State.FAILED);
	}

	@Test
	@Description("Попытка фискализации неподдерживаемого типа чека коррекции SALE_RETURN_CORRECTION на мгм 1.05")
	public void unSupportedCheckCorrectionSaleReturnCorrectionTest() {
		unSupportedCheckCorrectionTypeTest(DocType.SALE_RETURN_CORRECTION);
	}

	@Test
	@Description("Попытка фискализации неподдерживаемого типа чека коррекции BUY_RETURN_CORRECTION на мгм 1.05")
	public void unSupportedCheckCorrectionBuyReturnCorrectionTest() {
		unSupportedCheckCorrectionTypeTest(DocType.BUY_RETURN_CORRECTION);
	}

	private void unSupportedCheckCorrectionTypeTest(DocType docType) {
		String slotId = KkmApiClient.bindKkmToRetailPointAndGetSlotId(user, admin, retailPoint, KKM.FN1_05);
		IShopDocumentRequest iShopDocumentRequest = IShopDocumentFixture.getIShopDocumentChequeCorrection();
		iShopDocumentRequest.setDocType(docType.name());

		V2DocApiClient.createIShopDocumentByV2Doc(iShopDocumentRequest, association);
		KkmApiClient.unblockSlotId(admin, slotId);
		IShopDocumentFiscalized actual = ru.modulkassa.apiClient.IShopDocument
				.getFirstIShopDocumentAfterWaitStateBe(user, retailPoint, State.FAILED);

		String message = "{\"type\":\"Неподдерживаемый тип чека коррекции\"}";
		assertThat(actual.getStatus().getFailureInfo().getType()).isEqualTo("FN_GENERIC_FAILURE");
		assertThat(actual.getStatus().getFailureInfo().getMessage()).isEqualTo(message);
		assertThat(actual.getStatus().getMessage()).isEqualTo(message);
		assertThat(actual.getStatus().getFiscalInfo()).isNull();
		iShopDocumentRootAsserts(actual, iShopDocumentRequest);
		iShopDocumentPositionsAsserts(actual, iShopDocumentRequest);
		iShopDocumentPaymentsAsserts(actual, iShopDocumentRequest);
	}

	@Test
	@Description("При успешной фискализации чека ofdReceipt содержит поле qrDate")
	public void ofdReceiptLinkTest() {
		String slotId = KkmApiClient.bindKkmToRetailPointAndGetSlotId(user, admin, retailPoint, KKM.FN1_05);
		IShopDocumentRequest document = IShopDocumentFixture.getIShopDocumentCheque();

		V2DocApiClient.createIShopDocumentByV2Doc(document, association);
		KkmApiClient.unblockSlotId(admin, slotId);
		IShopDocumentFiscalized response = ru.modulkassa.apiClient.IShopDocument
				.getFirstIShopDocumentAfterWaitStateBe(user, retailPoint, State.COMPLETED);

		String qrDate = response.getStatus().getFiscalInfo().getQr();
		String ofdReceipt = response.getStatus().getFiscalInfo().getOfdReceipt();
		assertThat(ofdReceipt).contains(qrDate);
	}
}
