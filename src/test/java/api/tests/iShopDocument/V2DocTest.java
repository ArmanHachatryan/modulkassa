package api.tests.iShopDocument;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.apiClient.AssociationApiClient;
import ru.modulkassa.apiClient.IShopDocument;
import ru.modulkassa.apiClient.KkmApiClient;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.apiClient.V2DocApiClient;
import ru.modulkassa.apiDto.assotiation.Association;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentCreateResponse;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentFiscalized;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentStatusReport;
import ru.modulkassa.apiDto.iShopDocument.IShopDocuments;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiFixture.IShopDocumentFixture;
import ru.modulkassa.apiFixture.RetailPointFixture;
import ru.modulkassa.common.constants.DocType;
import ru.modulkassa.common.constants.FnState;
import ru.modulkassa.common.constants.KKM;
import ru.modulkassa.common.constants.Reason;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.common.constants.State;
import ru.modulkassa.util.FakerDataGenerator;
import ru.modulkassa.util.Helper;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.modulkassa.util.Helper.iShopDocumentFiscalInfoAsserts;
import static ru.modulkassa.util.Helper.iShopDocumentPaymentsAsserts;
import static ru.modulkassa.util.Helper.iShopDocumentPositionsAsserts;
import static ru.modulkassa.util.Helper.iShopDocumentRootAsserts;
import static ru.modulkassa.util.Helper.iShopDocumentStatusAsserts;

/**
 * Тестирование End Point {{base_url}}/fn/v2/doc
 */
public class V2DocTest extends UserAdminBaseAPITest {

	protected RetailPoint retailPoint;
	protected Association association;
	protected String kkmSlotIdFn1_2;
	protected static final KKM FFD1_2 = KKM.FFD1_2;

	@Override
	@BeforeEach
	public void setUp() {
		super.setUp();
		retailPoint = RetailPointFixture.getRetailPoint();
		retailPoint.getSettings().setFiscalServiceEnabled(true);
		RetailPointApiClient.createRetailPoint(user, RetailPointType.EMPTY, retailPoint);
		association = AssociationApiClient.createAssociationForRetailPoint(user, retailPoint);
		kkmSlotIdFn1_2 = KkmApiClient.bindKkmToRetailPointAndGetSlotId(user, admin, retailPoint, FFD1_2);
	}

	@Test
	@Description("Проверка ответа от сервера после отправки запроса на создание чека")
	public void createIShopDocumentTest() {
		IShopDocumentRequest iShopDocumentRequest = FakerDataGenerator.generateSomeIShopDocument();
		IShopDocumentCreateResponse response = V2DocApiClient.createIShopDocumentByV2Doc(iShopDocumentRequest, association);

		assertThat(response.getStatus()).isEqualTo(State.QUEUED.name());
		assertThat(response.getFnState()).isEqualTo("ASSOCIATED");
		assertThat(response.getFiscalInfo()).isNull();
		assertThat(response.getFailureInfo()).isNull();
		assertThat(response.getMessage()).isEqualTo("Document queued for printing");
		assertThat(Helper.isValidTimestampFormat(response.getTimeStatusChanged())).isTrue();
	}

	@Test
	@Description("Успешная фискализация чека 'Приход' для Интернет-магазина")
	public void iShopCheckSaleTest() {
		iShopChequeByDocumentId(DocType.SALE, IShopDocumentFixture.getIShopDocumentCheque());
	}

	@Test
	@Description("Успешная фискализация чека 'Расход' для Интернет-магазина")
	public void iShopCheckBuyTest() {
		iShopChequeByDocumentId(DocType.BUY, IShopDocumentFixture.getIShopDocumentCheque());
	}

	@Test
	@Description("Успешная фискализация чека 'Возврат расхода' для Интернет-магазина")
	public void iShopCheckBuyReturnTest() {
		iShopChequeByDocumentId(DocType.BUY_RETURN, IShopDocumentFixture.getIShopDocumentCheque());
	}

	@Test
	@Description("Успешная фискализация чека 'Коррекция расхода' для Интернет-магазина")
	public void iShopCheckBuyCorrectionTest() {
		iShopChequeByDocumentId(DocType.BUY_CORRECTION, IShopDocumentFixture.getIShopDocumentChequeCorrection());
	}

	@Description("Получение отчета через /fn/v1/retail-point/:retailPointId/docs/:documentId")
	private void iShopChequeByDocumentId(DocType docType, IShopDocumentRequest document) {
		document.setDocType(docType.name());
		V2DocApiClient.createIShopDocumentByV2Doc(document, association);
		KkmApiClient.unblockSlotId(admin, kkmSlotIdFn1_2);
		IShopDocuments iShopDocuments = IShopDocument.getIShopDocuments(user, retailPoint);
		String firstDocumentId = iShopDocuments.getData().get(0).getId();
		IShopDocumentFiscalized actual = IShopDocument.getIShopDocumentById(user, retailPoint, firstDocumentId, State.COMPLETED);

		assertThat(actual.getStatus().getStatus()).isEqualTo(State.COMPLETED.name());
		iShopDocumentRootAsserts(actual, document);
		iShopDocumentPositionsAsserts(actual, document);
		iShopDocumentFiscalInfoAsserts(actual.getStatus().getFiscalInfo(), document, docType.getKkmName(), FFD1_2);
		iShopDocumentStatusAsserts(actual, document);
		iShopDocumentPaymentsAsserts(actual, document);
	}

	@Test
	@Description("Успешная фискализация чека 'Возврат прихода' для Интернет-магазина")
	public void iShopChequeReturnTest() {
		iShopChequeByRemoteId(DocType.RETURN, IShopDocumentFixture.getIShopDocumentCheque());
	}

	@Test
	@Description("Успешная фискализация чека 'Коррекция прихода' для Интернет-магазина")
	public void iShopChequeSaleCorrectionTest() {
		iShopChequeByRemoteId(DocType.SALE_CORRECTION, IShopDocumentFixture.getIShopDocumentChequeCorrection());
	}

	@Test
	@Description("Успешная фискализация чека 'Коррекция возврата прихода' для Интернет-магазина")
	public void iShopChequeSaleReturnCorrectionTest() {
		iShopChequeByRemoteId(DocType.SALE_RETURN_CORRECTION, IShopDocumentFixture.getIShopDocumentChequeCorrection());
	}

	@Test
	@Description("Успешная фискализация чека 'Коррекция возврата расхода' для Интернет-магазина")
	public void iShopChequeBuyReturnCorrectionTest() {
		iShopChequeByRemoteId(DocType.BUY_RETURN_CORRECTION, IShopDocumentFixture.getIShopDocumentChequeCorrection());
	}

	@Description("Получение отчета через /fn/v1/doc/:remoteId/status")
	private void iShopChequeByRemoteId(DocType docType, IShopDocumentRequest document) {
		document.setDocType(docType.name());
		V2DocApiClient.createIShopDocumentByV2Doc(document, association);
		KkmApiClient.unblockSlotId(admin, kkmSlotIdFn1_2);
		IShopDocumentStatusReport actual = IShopDocument.getIShopDocumentStatusByRemoteId(association, document, State.COMPLETED);

		assertThat(actual.getStatus()).isEqualTo(State.COMPLETED.name());
		iShopDocumentFiscalInfoAsserts(actual.getFiscalInfo(), document, docType.getKkmName(), FFD1_2);
		assertThat(actual.getFnState()).isEqualTo(FnState.ASSOCIATED.name());
	}

	@Test
	@Description("Успешное создание чека коррекци, если в теле correctionInfo documentNum:null и reason:'INDEPENDENT'")
	public void documentNumCanBeNullIfReasonIndependentTest() {
		IShopDocumentRequest document = IShopDocumentFixture.getIShopDocumentChequeCorrection();
		document.getCorrectionInfo()
				.setDocumentNum(null)
				.setReason(Reason.INDEPENDENT.name());

		V2DocApiClient.createIShopDocumentByV2Doc(document, association);
		IShopDocuments iShopDocuments = IShopDocument.getIShopDocuments(user, retailPoint);
		String firstDocumentId = iShopDocuments.getData().get(0).getId();
		IShopDocumentFiscalized actual = IShopDocument.getIShopDocumentById(user, retailPoint, firstDocumentId, State.COMPLETED);

		assertThat(actual.getStatus().getStatus()).isEqualTo(State.COMPLETED.name());
		assertThat(actual.getCorrectionInfoDTO()).isEqualTo(document.getCorrectionInfo());
	}
}
