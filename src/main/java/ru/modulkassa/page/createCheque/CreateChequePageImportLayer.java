package ru.modulkassa.page.createCheque;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import ru.modulkassa.common.constants.FileExtension;

import java.io.File;

import static com.codeborne.selenide.Selenide.$x;

public class CreateChequePageImportLayer {

	private static final SelenideElement csvExampleFile = $x("//a[text()='CSV']");
	private static final SelenideElement xlsExampleFile = $x("//a[text()='XLS']");
	private static final SelenideElement xlsxExampleFile = $x("//a[text()='XLSX']");
	private static final SelenideElement chooseFileButton = $x("//button[text()='Выбрать файл']/input");

	public File downloadExampleFileForImport(FileExtension fileExtension) {
		return switch (fileExtension) {
			case CSV -> csvExampleFile.shouldBe(Condition.interactable).download();
			case XLS -> xlsExampleFile.shouldBe(Condition.interactable).download();
			case XLSX -> xlsxExampleFile.shouldBe(Condition.interactable).download();
		};
	}

	public CreateChequePageImportResultLayer uploadFile(File file) {
		chooseFileButton.uploadFile(file);
		return new CreateChequePageImportResultLayer();
	}
}
