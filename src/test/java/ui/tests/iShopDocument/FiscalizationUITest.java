package ui.tests.iShopDocument;

import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.apiClient.KkmApiClient;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiFixture.RetailPointFixture;
import ru.modulkassa.common.constants.DocType;
import ru.modulkassa.common.constants.KKM;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.common.constants.State;
import ru.modulkassa.page.ChequePage;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.page.createCheque.CreateChequePage;
import ru.modulkassa.page.iShop.dto.UIIShopTableRowData;
import ui.base.UserAdminStandartBaseUITest;

import static org.assertj.core.api.Assertions.assertThat;

public class FiscalizationUITest extends UserAdminStandartBaseUITest {

	protected String kkmSlotId;
	protected ChequePage chequePage;

	@Override
	@BeforeEach
	public void setUp() {
		super.setUp();
		RetailPoint retailPoint = RetailPointFixture.getRetailPoint();
		retailPoint.getSettings().setFiscalServiceEnabled(true);
		RetailPointApiClient.createRetailPoint(user, RetailPointType.DEMO, retailPoint);
		kkmSlotId = KkmApiClient.bindKkmToRetailPointAndGetSlotId(user, admin, retailPoint, KKM.FFD1_2);
		chequePage = new SignInPage()
				.openPage()
				.logIn(user.getEmail(), user.getPassword())
				.clickCloseButtonOnPopup()
				.clickCloseButtonOnJoyRide()
				.clickDocumentsNavButton();
	}

	@Test
	@Description("Успешная фискализация чека 'Приход' для Интернет-магазина на ФФД1.2")
	public void iShopCheckSaleTest() {
		iShopCheckTest(DocType.SALE);
	}

	@Test
	@Description("Успешная фискализация чека 'Возврат прихода' для Интернет-магазина на ФФД1.2")
	public void iShopCheckReturnTest() {
		iShopCheckTest(DocType.RETURN);
	}

	@Test
	@Description("Успешная фискализация чека 'Расход' для Интернет-магазина на ФФД1.2")
	public void iShopCheckBuyTest() {
		iShopCheckTest(DocType.BUY);
	}

	@Test
	@Description("Успешная фискализация чека 'Возврат расхода' для Интернет-магазина на ФФД1.2")
	public void iShopCheckBuyReturnTest() {
		iShopCheckTest(DocType.BUY_RETURN);
	}

	private void iShopCheckTest(DocType docType) {
		CreateChequePage createChequePage = chequePage
				.clickTabCreateCheque()
				.clickCreateChequeButton()
				.titleIsDisplayed()
				.fillFormCheque(docType)
				.clickSaveButton()
				.successCreatingChequeNotificationIsDisplayed();

		KkmApiClient.unblockSlotId(admin, kkmSlotId);

		UIIShopTableRowData document = createChequePage
				.clickTabIShop()
				.goToTable()
				.waitForDocumentStatusAndGetHim(0, State.COMPLETED);

		assertThat(document.getDocumentType()).isEqualToIgnoringCase(docType.getRuName());
		assertThat(document.getDocumentStatus()).isEqualTo(State.COMPLETED.getRuStateName());
	}

	@Test
	@Description("Успешная фискализация чека 'Коррекция прихода' для Интернет-магазина на ФФД1.2")
	public void iShopCheckCorrectionSaleCorrectionTest() {
		iShopCheckCorrectionTest(DocType.SALE, DocType.SALE_CORRECTION);
	}

	@Test
	@Description("Успешная фискализация чека 'Коррекция возврата прихода' для Интернет-магазина на ФФД1.2")
	public void iShopCheckCorrectionSaleReturnCorrectionTest() {
		iShopCheckCorrectionTest(DocType.RETURN, DocType.SALE_RETURN_CORRECTION);
	}

	@Test
	@Description("Успешная фискализация чека 'Коррекция расхода' для Интернет-магазина на ФФД1.2")
	public void iShopCheckCorrectionBuyCorrectionTest() {
		iShopCheckCorrectionTest(DocType.BUY, DocType.BUY_CORRECTION);
	}

	@Test
	@Description("Успешная фискализация чека 'Коррекция возврата расхода' для Интернет-магазина на ФФД1.2")
	public void iShopCheckCorrectionBuyReturnCorrectionTest() {
		iShopCheckCorrectionTest(DocType.BUY_RETURN, DocType.BUY_RETURN_CORRECTION);
	}

	private void iShopCheckCorrectionTest(DocType docType, DocType correctionDocType) {
		CreateChequePage createChequePage = chequePage
				.clickTabCreateCheque()
				.clickCreateChequeButton()
				.fillFormCorrection(docType)
				.clickSaveButton()
				.successCreatingChequeNotificationIsDisplayed();

		KkmApiClient.unblockSlotId(admin, kkmSlotId);

		UIIShopTableRowData document = createChequePage
				.clickTabIShop()
				.goToTable()
				.waitForDocumentStatusAndGetHim(0, State.COMPLETED);

		assertThat(document.getDocumentType()).isEqualToIgnoringCase(correctionDocType.getRuName());
		assertThat(document.getDocumentStatus()).isEqualTo(State.COMPLETED.getRuStateName());
	}
}
