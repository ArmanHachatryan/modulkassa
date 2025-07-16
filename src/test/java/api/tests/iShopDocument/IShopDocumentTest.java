package api.tests.iShopDocument;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import ru.modulkassa.apiClient.AssociationApiClient;
import ru.modulkassa.apiClient.IShopDocument;
import ru.modulkassa.apiClient.KkmApiClient;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.apiClient.V2DocApiClient;
import ru.modulkassa.common.constants.DocType;
import ru.modulkassa.common.constants.KKM;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.common.constants.State;
import ru.modulkassa.common.constants.VatTag;
import ru.modulkassa.dto.assotiation.Association;
import ru.modulkassa.dto.iShopDocument.IShopDocumentFiscalized;
import ru.modulkassa.dto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.dto.iShopDocument.IShopDocumentStatusReport;
import ru.modulkassa.dto.iShopDocument.IShopDocuments;
import ru.modulkassa.dto.iShopDocument.InventPosition;
import ru.modulkassa.dto.iShopDocument.MoneyPosition;
import ru.modulkassa.dto.retailPoint.RetailPoint;
import ru.modulkassa.fixture.IShopDocumentFixture;
import ru.modulkassa.fixture.RetailPointFixture;
import ru.modulkassa.util.FakerDataGenerator;
import ru.modulkassa.util.Helper;

import java.util.List;
import java.util.Objects;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.modulkassa.util.Helper.extractParam;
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
		IShopDocumentRequest document = FakerDataGenerator.generateSomeIShopDocument();
		V2DocApiClient.createIShopDocumentByV2Doc(document, association);
		IShopDocuments iShopDocuments = IShopDocument.getIShopDocuments(user, retailPoint);
		String firstDocumentId = iShopDocuments.getData().get(0).getId();

		IShopDocument.changeIShopDocumentFiscalState(admin, retailPoint, document, State.FAILED);
		String status = IShopDocument.getIShopDocumentById(user, retailPoint, firstDocumentId, State.FAILED)
				.getStatus()
				.getStatus();

		assertThat(status).isEqualTo(State.FAILED.name());
	}

	@Test
	@Description("Ручная смена статуса у чека Интернет-магазина с PENDING на FAILED")
	public void changeIShopDocumentStatePendingTest() {
		IShopDocumentRequest document = FakerDataGenerator.generateSomeIShopDocument();
		V2DocApiClient.createIShopDocumentByV2Doc(document, association);
		IShopDocuments iShopDocuments = IShopDocument.getIShopDocuments(user, retailPoint);
		String firstDocumentId = iShopDocuments.getData().get(0).getId();

		IShopDocument.changeIShopDocumentFiscalState(admin, retailPoint, document, State.PENDING);
		String statusPending = IShopDocument.getIShopDocumentById(user, retailPoint, firstDocumentId, State.PENDING)
				.getStatus().getStatus();

		assertThat(statusPending).isEqualTo(State.PENDING.name());

		IShopDocument.changeIShopDocumentFiscalState(admin, retailPoint, document, State.FAILED);
		String statusFailed = IShopDocument.getIShopDocumentById(user, retailPoint, firstDocumentId, State.FAILED)
				.getStatus().getStatus();

		assertThat(statusFailed).isEqualTo(State.FAILED.name());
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
		String slotId = KkmApiClient.bindKkmToRetailPointAndGetSlotId(user, admin, retailPoint, KKM.FFD1_05);
		IShopDocumentRequest iShopDocumentRequest = IShopDocumentFixture.getIShopDocumentChequeCorrection();
		iShopDocumentRequest.setDocType(docType.name());

		V2DocApiClient.createIShopDocumentByV2Doc(iShopDocumentRequest, association);
		KkmApiClient.unblockSlotId(admin, slotId);
		IShopDocuments iShopDocuments = IShopDocument.getIShopDocuments(user, retailPoint);
		String firstDocumentId = iShopDocuments.getData().get(0).getId();
		IShopDocumentFiscalized actual = IShopDocument.getIShopDocumentById(user, retailPoint, firstDocumentId, State.FAILED);

		assertThat(actual.getStatus().getStatus()).isEqualTo(State.FAILED.name());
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
	@Description("Проверка содержимого ofdReceipt после фискализации чека")
	public void ofdReceiptLinkTest() {
		String slotId = KkmApiClient.bindKkmToRetailPointAndGetSlotId(user, admin, retailPoint, KKM.FFD1_05);
		IShopDocumentRequest document = IShopDocumentFixture.getIShopDocumentCheque();

		V2DocApiClient.createIShopDocumentByV2Doc(document, association);
		KkmApiClient.unblockSlotId(admin, slotId);
		IShopDocuments iShopDocuments = IShopDocument.getIShopDocuments(user, retailPoint);
		String firstDocumentId = iShopDocuments.getData().get(0).getId();
		IShopDocumentFiscalized response = IShopDocument.getIShopDocumentById(user, retailPoint, firstDocumentId, State.COMPLETED);

		assertThat(response.getStatus().getStatus()).isEqualTo(State.COMPLETED.name());
		String qrDate = response.getStatus().getFiscalInfo().getQr();
		String ofdReceipt = response.getStatus().getFiscalInfo().getOfdReceipt();
		assertThat(ofdReceipt)
				.overridingErrorMessage("ofdReceipt не содержит qrDate")
				.contains(qrDate);

		assertThat(Double.parseDouble(Objects.requireNonNull(extractParam(ofdReceipt, "s"))))
				.overridingErrorMessage("Сумма в чеке не равна фактической сумме документа")
				.isEqualTo(response.getDocSum());
	}

	@ParameterizedTest
	@Description("Документ падает в ошибку если рассчитанный НДС меньше 1 копейки")
	@EnumSource(value = VatTag.class, names = {"TAG_1109", "TAG_1111"})
	public void calculatedVatTagCantBeLessThanOneCentTestCase1(VatTag vatTag) {
		calculatedVatTagCantBeLessThanOneCentFail(0.10, 1.0, vatTag);
	}

	@ParameterizedTest
	@Description("Документ падает в ошибку если рассчитанный НДС меньше 1 копейки")
	@EnumSource(value = VatTag.class, names = {"TAG_1110", "TAG_1112"})
	public void calculatedVatTagCantBeLessThanOneCentTestCase2(VatTag vatTag) {
		calculatedVatTagCantBeLessThanOneCentFail(0.07, 1.0, vatTag);
	}

	@ParameterizedTest
	@Description("Документ падает в ошибку если рассчитанный НДС меньше 1 копейки")
	@EnumSource(value = VatTag.class, names = {"TAG_1103", "TAG_1107"})
	public void calculatedVatTagCantBeLessThanOneCentTestCase3(VatTag vatTag) {
		calculatedVatTagCantBeLessThanOneCentFail(0.05, 1.0, vatTag);
	}

	@ParameterizedTest
	@Description("Документ падает в ошибку если рассчитанный НДС меньше 1 копейки")
	@EnumSource(value = VatTag.class, names = {"TAG_1102", "TAG_1106"})
	public void calculatedVatTagCantBeLessThanOneCentTestCase4(VatTag vatTag) {
		calculatedVatTagCantBeLessThanOneCentFail(0.02, 1.0, vatTag);
	}

	@Test
	@Description("Документ падает в ошибку если рассчитанный НДС меньше 1 копейки")
	public void calculatedVatTagCantBeLessThanOneCentTestCase5() {
		calculatedVatTagCantBeLessThanOneCentFail(0.03, 3.0, VatTag.TAG_1109);
	}

	private void calculatedVatTagCantBeLessThanOneCentFail(Double price, Double quantity, VatTag vatTag) {
		String slotId = KkmApiClient.bindKkmToRetailPointAndGetSlotId(user, admin, retailPoint, KKM.FFD1_05);
		IShopDocumentRequest document = IShopDocumentFixture.getIShopDocumentCheque();
		List<InventPosition> inventPositions = IShopDocumentFixture.getInventPositions(1);
		InventPosition firstInventPosition = inventPositions.get(0);
		firstInventPosition.setVatTag(vatTag.getValue())
				.setPrice(price)
				.setQuantity(quantity);

		List<MoneyPosition> moneyPositions = IShopDocumentFixture.getMoneyPositions(inventPositions);
		moneyPositions.get(0).setSum(Helper.round(price * quantity, 2));
		document.setInventPositions(inventPositions).setMoneyPositions(moneyPositions);
		V2DocApiClient.createIShopDocumentByV2Doc(document, association);
		KkmApiClient.unblockSlotId(admin, slotId);
		IShopDocumentStatusReport response = IShopDocument
				.getIShopDocumentStatusByRemoteId(association, document, State.FAILED);

		String message = String.format("Число НДС может принимать значение равное 0/0.01 или более. " +
						"Недопустимое значение НДС для товара %s с ценой %.2f"
				, firstInventPosition.getName(), firstInventPosition.getPrice()).replace(",", ".");

		assertThat(response.getStatus()).isEqualTo(State.FAILED.name());
		assertThat(response.getMessage()).isEqualTo(message);
	}

	@ParameterizedTest
	@Description("Документ не падает в ошибку если рассчитанный НДС меньше 1 копейки, но цена товара равна нулю")
	@EnumSource(value = VatTag.class, names = {"TAG_1102", "TAG_1112"})
	public void calculatedVatTagCantBeLessThanOneCentTestCase6(VatTag vatTag) {
		calculatedVatTagCantBeLessThanOneCentSuccess(0.0, 1.0, vatTag);
	}

	@ParameterizedTest
	@Description("Документ не падает в ошибку, если НДС равен нулю или не облагается")
	@EnumSource(value = VatTag.class, names = {"TAG_1104", "TAG_1105"})
	public void calculatedVatTagCantBeLessThanOneCentTestCase7(VatTag vatTag) {
		calculatedVatTagCantBeLessThanOneCentSuccess(0.01, 1.0, vatTag);
	}

	private void calculatedVatTagCantBeLessThanOneCentSuccess(Double price, Double quantity, VatTag vatTag) {
		String slotId = KkmApiClient.bindKkmToRetailPointAndGetSlotId(user, admin, retailPoint, KKM.FFD1_05);
		IShopDocumentRequest document = IShopDocumentFixture.getIShopDocumentCheque();
		List<InventPosition> inventPositions = IShopDocumentFixture.getInventPositions(1);
		InventPosition firstInventPosition = inventPositions.get(0);
		firstInventPosition.setVatTag(vatTag.getValue())
				.setPrice(price)
				.setQuantity(quantity);

		List<MoneyPosition> moneyPositions = IShopDocumentFixture.getMoneyPositions(inventPositions);
		moneyPositions.get(0).setSum(Helper.round(price * quantity, 2));
		document.setInventPositions(inventPositions).setMoneyPositions(moneyPositions);
		V2DocApiClient.createIShopDocumentByV2Doc(document, association);
		KkmApiClient.unblockSlotId(admin, slotId);
		String statusCompleted = IShopDocument.getIShopDocumentStatusByRemoteId(association, document, State.COMPLETED)
				.getStatus();
		assertThat(statusCompleted).isEqualTo(State.COMPLETED.name());
	}

	@Test
	@Description("Проверка пагинации при чтении сотни документов ИМ по 50 штук")
	public void documentsPaginationTest() {
		int documentCount = 100;
		V2DocApiClient.createIShopDocumentByV2Doc(IShopDocumentFixture.getIShopDocumentCheque(), association, documentCount);
		IShopDocuments iShopDocuments = IShopDocument.getIShopDocuments(user, retailPoint, 0, 50);

		assertThat(iShopDocuments.getData().size())
				.overridingErrorMessage("Size of Data array was %s, but expected %s", iShopDocuments.getData().size(), 50)
				.isEqualTo(50);

		assertThat(iShopDocuments.getTotal_count())
				.overridingErrorMessage("Total count was %s, but expected %s", iShopDocuments.getTotal_count(), documentCount)
				.isEqualTo(documentCount);

		assertThat(iShopDocuments.getPos())
				.overridingErrorMessage("Pos was %s, but expected %s", iShopDocuments.getPos(), 0)
				.isEqualTo(0);

		iShopDocuments = IShopDocument.getIShopDocuments(user, retailPoint, 50, 50);

		assertThat(iShopDocuments.getData().size())
				.overridingErrorMessage("Size of Data array was %s, but expected %s", iShopDocuments.getData().size(), 50)
				.isEqualTo(50);

		assertThat(iShopDocuments.getTotal_count())
				.overridingErrorMessage("Total count was %s, but expected %s", iShopDocuments.getTotal_count(), documentCount)
				.isEqualTo(documentCount);

		assertThat(iShopDocuments.getPos())
				.overridingErrorMessage("Pos was %s, but expected %s", iShopDocuments.getPos(), 50)
				.isEqualTo(50);
	}
}
