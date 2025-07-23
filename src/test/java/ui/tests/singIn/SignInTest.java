package ui.tests.singIn;

import io.qameta.allure.Description;
import org.junit.jupiter.api.Test;
import ru.modulkassa.page.SignInPage;
import ui.base.BaseUITest;

import java.io.File;
import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static ru.modulkassa.fileService.FileService.isFilesIdentical;

public class SignInTest extends BaseUITest {

	@Test
	@Description("При клике по ссылке ServiceAgreement скачивается pdf документ c правилами оказания услуг")
	public void serviceAgreementLinkTest() throws IOException {
		String filePath = "src/test/resources/pdfFiles/Правила_оказания_услуг_ООО_Аванпост_от_28_02_25.pdf";
		File expectedPdf = new File(filePath);

		File actualPdf = new SignInPage()
				.openPage()
				.downloadServiceAgreementFileAfterClickLink();

		assertThat(isFilesIdentical(actualPdf, expectedPdf))
				.withFailMessage("Файл 'Правила оказания услуг' не идентичен оригинальному")
				.isTrue();
	}
}
