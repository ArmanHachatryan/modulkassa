package api.tests.iShopDocument;

import api.base.UserAdminBaseAPITest;
import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.apiClient.AssociationApiClient;
import ru.modulkassa.apiClient.IShopDocument;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.apiDto.assotiation.Association;
import ru.modulkassa.apiDto.iShopDocument.Error;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentBadResponse;
import ru.modulkassa.apiDto.iShopDocument.IShopDocumentRequest;
import ru.modulkassa.apiDto.iShopDocument.InventPosition;
import ru.modulkassa.apiDto.iShopDocument.MoneyPosition;
import ru.modulkassa.apiDto.iShopDocument.SupplierInfo;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiFixture.AtolDocumentFixture;
import ru.modulkassa.apiFixture.IShopDocumentFixture;
import ru.modulkassa.apiFixture.RetailPointFixture;
import ru.modulkassa.common.constants.DocType;
import ru.modulkassa.common.constants.Reason;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.util.FakerDataGenerator;
import ru.modulkassa.util.Helper;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Тестирование валидации полей в End Point {{base_url}}/fn/v2/doc
 */
public class V2DocValidationTest extends UserAdminBaseAPITest {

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
	@Description("Нельзя создать чек коррекции, если в теле correctionInfo documentNum:null и reason:'BY_ORDER'")
	public void documentNumCantBeNullIfReasonByOrderTest() {
		IShopDocumentRequest document = IShopDocumentFixture.getIShopDocumentChequeCorrection();
		document.getCorrectionInfo().setDocumentNum(null);
		document.getCorrectionInfo().setReason(Reason.BY_ORDER.name());

		IShopDocumentBadResponse response = IShopDocument.createBadIShopDocument(document, association);

		Error actualErrors = response.getErrors().get(0);
		Helper.apiV2DocIShopDocumentBadRequestAsserts(response);
		assertThat(actualErrors.getField()).isEqualTo("correctionInfo");
		assertThat(actualErrors.getRejectedValue().getReason()).isEqualTo(document.getCorrectionInfo().getReason());
		assertThat(actualErrors.getRejectedValue().getDocumentNum()).isNull();
		assertThat(actualErrors.getRejectedValue().getDocumentDate()).isNotNull();
		assertThat(actualErrors.getDefaultMessage()).isEqualTo("Field should be present");
	}

	@Test
	@Description("Нельзя создать чек коррекции, если нет correctionInfo")
	public void chequeCorrectionWithoutCorrectionInfoTest() {
		chequeCorrectionWithoutCorrectionInfoTest(DocType.SALE_RETURN_CORRECTION);
		chequeCorrectionWithoutCorrectionInfoTest(DocType.SALE_CORRECTION);
		chequeCorrectionWithoutCorrectionInfoTest(DocType.BUY_RETURN_CORRECTION);
		chequeCorrectionWithoutCorrectionInfoTest(DocType.BUY_CORRECTION);
	}

	private void chequeCorrectionWithoutCorrectionInfoTest(DocType docType) {
		IShopDocumentRequest document = IShopDocumentFixture.getIShopDocumentCheque();
		document.setDocType(docType.name());

		IShopDocumentBadResponse response = IShopDocument.createBadIShopDocument(document, association);

		Helper.apiV2DocIShopDocumentBadRequestAsserts(response);
		assertThat(response.getCode()).isEqualTo("CORRECTION_DOC_TYPE_INCORRECT");
		assertThat(response.getMessage())
				.isEqualTo("Для документа типа %s обязательно необходимо указать correctionInfo",
						docType);
	}

	@Test
	@Description("Нельзя создать простой чек и указать в теле данные для correctionInfo")
	public void baseChequeCannotBeWithCorrectionInfoTest() {
		baseChequeCannotBeWithCorrectionInfoTest(DocType.SALE);
		baseChequeCannotBeWithCorrectionInfoTest(DocType.BUY);
		baseChequeCannotBeWithCorrectionInfoTest(DocType.BUY_RETURN);
		baseChequeCannotBeWithCorrectionInfoTest(DocType.RETURN);
	}

	private void baseChequeCannotBeWithCorrectionInfoTest(DocType docType) {
		IShopDocumentRequest document = IShopDocumentFixture.getIShopDocumentChequeCorrection();
		document.setDocType(docType.name());

		IShopDocumentBadResponse response = IShopDocument.createBadIShopDocument(document, association);

		Helper.apiV2DocIShopDocumentBadRequestAsserts(response);
		assertThat(response.getCode()).isEqualTo("CORRECTION_DOC_TYPE_INCORRECT");
		assertThat(response.getMessage())
				.isEqualTo("Некорректный тип документа - чека коррекции %s. Корректные: %s, %s, %s, %s",
						docType, DocType.SALE_CORRECTION, DocType.SALE_RETURN_CORRECTION,
						DocType.BUY_CORRECTION, DocType.BUY_RETURN_CORRECTION);
	}

	@Test
	@Description("Нельзя создать чек указав agentInfo, но не указав supplierInfo")
	public void chequeCannotBeWithAgentInfoButWithoutSupplerInfoTest() {
		IShopDocumentRequest document = FakerDataGenerator.generateSomeIShopDocument();
		document.getInventPositions().get(0).setAgentInfo(AtolDocumentFixture.getAgentInfo());
		agentInfoAndSupplerInfoTest(document);
	}

	@Test
	@Description("Нельзя создать чек указав supplierInfo, но не указав agentInfo")
	public void chequeCannotBeWithoutAgentInfoButWithSupplerInfoTest() {
		IShopDocumentRequest document = FakerDataGenerator.generateSomeIShopDocument();
		document.getInventPositions().get(0).setSupplierInfo(AtolDocumentFixture.getSupplierInfo());
		agentInfoAndSupplerInfoTest(document);
	}

	private void agentInfoAndSupplerInfoTest(IShopDocumentRequest document) {
		IShopDocumentBadResponse response = IShopDocument.createBadIShopDocument(document, association);

		Helper.apiV2DocIShopDocumentBadRequestAsserts(response);
		assertThat(response.getMessage())
				.isEqualTo("Validation failed for object='documentDTO'. Error count: 1");

		Error error = response.getErrors().get(0);
		assertThat(error.getCode()).isEqualTo("NotNullAgentInfoOrSupplierInfoInnName");
		assertThat(error.getDefaultMessage()).isEqualTo("На уровне позиции при наличии "
				+ "agentInfo не должны отсутствовать в supplierInfo свойства inn и name. И наоборот "
				+ "при наличии в supplierInfo inn или name не должен отсутствовать agentInfo.");
	}

	@Test
	@Description("Нельзя создать чек указав agentInfo, а в supplierInfo занулить name")
	public void chequeCannotBeWithAgentInfoButSupplerInfoNameIsNullTest() {
		IShopDocumentRequest document = FakerDataGenerator.generateSomeIShopDocument();
		InventPosition documentInventPosition = document.getInventPositions().get(0);
		SupplierInfo supplierInfo = AtolDocumentFixture
				.getSupplierInfo()
				.setInn(null);

		documentInventPosition.setAgentInfo(AtolDocumentFixture.getAgentInfo());
		documentInventPosition.setSupplierInfo(supplierInfo);
		supplerInfoTest(document);
	}

	@Test
	@Description("Нельзя создать чек указав agentInfo, а в supplierInfo занулить inn")
	public void chequeCannotBeWithAgentInfoButSupplerInfoWithNullInnTest() {
		IShopDocumentRequest document = FakerDataGenerator.generateSomeIShopDocument();
		InventPosition documentInventPosition = document.getInventPositions().get(0);
		SupplierInfo supplierInfo = AtolDocumentFixture
				.getSupplierInfo()
				.setInn(null);

		documentInventPosition.setAgentInfo(AtolDocumentFixture.getAgentInfo());
		documentInventPosition.setSupplierInfo(supplierInfo);
		supplerInfoTest(document);
	}

	private void supplerInfoTest(IShopDocumentRequest document) {
		IShopDocumentBadResponse response = IShopDocument.createBadIShopDocument(document, association);

		Helper.apiV2DocIShopDocumentBadRequestAsserts(response);
		Error error = response.getErrors().get(0);
		assertThat(error.getCode()).isEqualTo("NotNullAgentInfoOrSupplierInfoInnName");
		assertThat(error.getDefaultMessage())
				.isEqualTo("На уровне позиции при наличии agentInfo не должны отсутствовать в supplierInfo свойства inn и name. "
						+ "И наоборот при наличии в supplierInfo inn или name не должен отсутствовать agentInfo.");

		assertThat(response.getMessage()).isEqualTo("Validation failed for object='documentDTO'. Error count: 1");
	}

	@Test
	@Description("Нельзя создать чек указав agentInfo, а в supplierInfo указать пустой inn и name")
	public void chequeCannotBeWithAgentInfoButSupplerInfoWithEmptyInnAndNameTest() {
		IShopDocumentRequest document = FakerDataGenerator.generateSomeIShopDocument();
		InventPosition documentInventPosition = document.getInventPositions().get(0);
		documentInventPosition.setAgentInfo(AtolDocumentFixture.getAgentInfo());
		SupplierInfo supplierInfo = AtolDocumentFixture
				.getSupplierInfo()
				.setInn("")
				.setName("");

		documentInventPosition.setSupplierInfo(supplierInfo);
		IShopDocumentBadResponse response = IShopDocument.createBadIShopDocument(document, association);

		Helper.apiV2DocIShopDocumentBadRequestAsserts(response);
		for (var error : response.getErrors()) {
			if (error.getCode().equals("Inn")) {
				assertThat(error.getDefaultMessage()).isEqualTo("ИНН должен быть длиной 10 или 12 цифр");
			} else if (error.getCode().equals("Size")) {
				assertThat(error.getDefaultMessage()).isEqualTo("Длина должна быть от 1 до 256 символов");
			}
		}
		assertThat(response.getMessage()).isEqualTo("Validation failed for object='documentDTO'. Error count: 2");
	}

	@Test
	@Description("Указанная сумму документа цена * количество не совпадает с рассчитанной суммой оплат")
	public void amountsNotMatchTest() {
		IShopDocumentRequest document = FakerDataGenerator.generateSomeIShopDocument();
		MoneyPosition moneyPosition = document.getMoneyPositions().get(0);
		double oldSum = moneyPosition.getSum();
		double newSum = FakerDataGenerator.generatePrice();
		moneyPosition.setSum(newSum);

		IShopDocumentBadResponse response = IShopDocument.createBadIShopDocument(document, association);

		String message = String.format("Сумма документа %.2f не совпадает с суммой оплат %.2f", oldSum, newSum)
				.replace(",", ".");

		Helper.apiV2DocIShopDocumentBadRequestAsserts(response);
		assertThat(response.getCode()).isEqualTo("AMOUNTS_NOT_MATCH");
		assertThat(response.getMessage()).isEqualTo(message);
	}
}
