package ui.tests.iShopDocument;

import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiFixture.RetailPointFixture;
import ru.modulkassa.common.constants.FileExtension;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.fileService.FileService;
import ru.modulkassa.fileService.dto.IShopRowFormDocSuccess;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.page.createCheque.CreateChequePageImportLayer;
import ru.modulkassa.page.createCheque.CreateChequePageImportResultLayer;
import ru.modulkassa.page.iShop.dto.UIIShopTableRowData;
import ui.base.UserAdminStandartBaseUITest;

import java.io.File;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ImportUITest extends UserAdminStandartBaseUITest {

	private CreateChequePageImportLayer createChequePageImportLayer;

	@Override
	@BeforeEach
	public void setUp() {
		super.setUp();
		RetailPoint retailPoint = RetailPointFixture.getRetailPoint();
		retailPoint.getSettings().setFiscalServiceEnabled(true);
		RetailPointApiClient.createRetailPoint(user, RetailPointType.DEMO, retailPoint);
		createChequePageImportLayer = new SignInPage()
				.openPage()
				.logIn(user.getEmail(), user.getPassword())
				.clickCloseButtonOnPopup()
				.clickCloseButtonOnJoyRide()
				.clickDocumentsNavButton()
				.clickTabCreateCheque()
				.clickImportButton();
	}

	@Test
	@Description("Импорт файла doc_success.csv с документами ИМ со всеми типами")
	public void importExampleCSVFileWithIShopDocumentTest() {
		importExampleFileWithIShopDocument(FileExtension.CSV);
	}

	@Test
	@Description("Импорт файла doc_success.xls с документами ИМ со всеми типами")
	public void importExampleXLSFileWithIShopDocumentTest() {
		importExampleFileWithIShopDocument(FileExtension.XLS);
	}

	@Test
	@Description("Импорт файла doc_success.xlsx с документами ИМ со всеми типами")
	public void importExampleXLSXFileWithIShopDocumentTest() {
		importExampleFileWithIShopDocument(FileExtension.XLSX);
	}

	private void importExampleFileWithIShopDocument(FileExtension fileExtension) {
		File file = createChequePageImportLayer.downloadExampleFileForImport(fileExtension);
		CreateChequePageImportResultLayer createChequePageImportResultLayer = createChequePageImportLayer.uploadFile(file);
		String actualTitle = createChequePageImportResultLayer.getTitle();
		String actualTextUnderTitle = createChequePageImportResultLayer.getText();
		assertThat(actualTitle).isEqualTo("Чеки загружены");
		assertThat(actualTextUnderTitle).isEqualTo("Загруженные чеки можно посмотреть в разделе Документы - Интернет-магазин");

		List<IShopRowFormDocSuccess> doc_success = FileService.parseDocSuccessFile(file);
		List<UIIShopTableRowData> table = createChequePageImportResultLayer
				.clickCloseButton()
				.clickTabIShop()
				.goToTable()
				.parseTable();

		table.sort(UIIShopTableRowData.BY_IMPORTED_ORDER);

		assertThat(doc_success.size()).isEqualTo(table.size());
		for (int i = 0; i < doc_success.size(); i++) {
			var expectedCheque = doc_success.get(i);
			var actualCheque = table.get(i);
			assertThat(actualCheque.getDocumentType().toLowerCase()).isEqualTo(expectedCheque.getDocType().toLowerCase());
		}
	}
}
