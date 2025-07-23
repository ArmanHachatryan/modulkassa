package ui.tests.iShopDocument;

import io.qameta.allure.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.modulkassa.apiClient.IShopDocument;
import ru.modulkassa.apiClient.KkmApiClient;
import ru.modulkassa.apiClient.RetailPointApiClient;
import ru.modulkassa.apiDto.retailPoint.RetailPoint;
import ru.modulkassa.apiFixture.RetailPointFixture;
import ru.modulkassa.common.constants.FileExtension;
import ru.modulkassa.common.constants.KKM;
import ru.modulkassa.common.constants.RetailPointType;
import ru.modulkassa.fileService.FileService;
import ru.modulkassa.fileService.dto.IShopRowFormDocSuccess;
import ru.modulkassa.fileService.dto.IShopRowFromReport;
import ru.modulkassa.page.SignInPage;
import ru.modulkassa.page.createCheque.CreateChequePage;
import ru.modulkassa.page.createCheque.CreateChequePageImportLayer;
import ru.modulkassa.util.FakerDataGenerator;
import ru.modulkassa.util.Helper;
import ui.base.UserAdminStandartBaseUITest;

import java.io.File;
import java.io.IOException;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

public class ReportUITest extends UserAdminStandartBaseUITest {

	private static final Logger logger = LoggerFactory.getLogger(ReportUITest.class);
	private CreateChequePageImportLayer createChequePageImportLayer;
	private String kkmSlotId;
	private RetailPoint retailPoint;


	@Override
	@BeforeEach
	public void setUp() {
		super.setUp();
		retailPoint = RetailPointFixture.getRetailPoint();
		retailPoint.getSettings().setFiscalServiceEnabled(true);
		RetailPointApiClient.createRetailPoint(user, RetailPointType.DEMO, retailPoint);
		kkmSlotId = KkmApiClient.bindKkmToRetailPointAndGetSlotId(user, admin, retailPoint, KKM.FFD1_2);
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
	@Description("Получение отчета после импорта файла со всеми типами документов ИМ (8 штук) с фискализацией на ФФД1.2")
	public void getReportAfterImportFile() throws IOException, InterruptedException {
		FileExtension fileExtension = FakerDataGenerator.getRandomFileExtension();
		logger.info(fileExtension.toString());
		File file = createChequePageImportLayer.downloadExampleFileForImport(fileExtension);
		CreateChequePage createChequePage = createChequePageImportLayer
				.uploadFile(file)
				.clickCloseButton();

		KkmApiClient.unblockSlotId(admin, kkmSlotId);

		int actualCount = IShopDocument.getIShopDocumentsAfterAllDocumentsNotBeQueued(user, retailPoint);
		assertThat(actualCount)
				.withFailMessage("Количество документов в очереди ожидалось 0, но было " + actualCount)
				.isEqualTo(0);

		createChequePage
				.clickTabReport()
				.inputBeginDate(FakerDataGenerator.generateCurrentDate())
				.inputEndDate(FakerDataGenerator.generateCurrentDate())
				.clickGenerateReport();

		File targetFile = FileService.findFileInSubdirectoriesWithRetry(retailPoint.getName());
		List<IShopRowFromReport> retail_point_Name_date_xls = FileService.parseXLSFileChequeIShopReport(targetFile);
		retail_point_Name_date_xls.sort(IShopRowFromReport.BY_IMPORTED_ORDER);
		List<IShopRowFormDocSuccess> doc_success = FileService.parseDocSuccessFile(file);

		System.out.println(doc_success);
		System.out.println(retail_point_Name_date_xls);
		assertThat(doc_success.size()).isEqualTo(retail_point_Name_date_xls.size());
		for (int i = 0; i < doc_success.size(); i++) {
			var expectedCheque = doc_success.get(i);
			var actualCheque = retail_point_Name_date_xls.get(i);
			assertThat(actualCheque.getDocType().toLowerCase()).isEqualTo(expectedCheque.getDocType().toLowerCase());
			assertThat(actualCheque.getProductName()).isEqualTo(expectedCheque.getProductName());
			assertThat(actualCheque.getTaxSystem()).isEqualTo(expectedCheque.getTaxSystem());
			assertThat(Helper.formatSmart(actualCheque.getSum().replace(',', '.'))).isEqualTo(expectedCheque.getSum().replace(',', '.'));
		}
	}
}
