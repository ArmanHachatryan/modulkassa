package ru.modulkassa.fileService;

import com.opencsv.CSVReader;
import lombok.SneakyThrows;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellType;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import ru.modulkassa.fileService.dto.IShopRowFormDocSuccess;
import ru.modulkassa.fileService.dto.IShopRowFromReport;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

public class FileService {

	public static File findFileInSubdirectoriesWithRetry(String fileName) throws FileNotFoundException, InterruptedException {
		Path downloadsDir = Paths.get("target/downloads");
		int maxAttempts = 3; // Количество попыток
		int delayMillis = 2000; // Задержка между попытками в миллисекундах

		for (int attempt = 1; attempt <= maxAttempts; attempt++) {
			try (Stream<Path> paths = Files.walk(downloadsDir)) {
				Optional<File> foundFile = paths
						.filter(Files::isRegularFile)
						.filter(p -> p.getFileName().toString().startsWith(fileName))
						.findFirst()
						.map(Path::toFile);

				if (foundFile.isPresent()) {
					return foundFile.get();
				}
			} catch (IOException e) {
				if (attempt == maxAttempts) {
					throw new FileNotFoundException("Error searching for file: " + e.getMessage());
				}
			}
			Thread.sleep(delayMillis);
		}

		throw new FileNotFoundException("File '" + fileName + "' not found in subdirectories of " + downloadsDir +
				" after " + maxAttempts + " attempts");
	}

	public static List<IShopRowFromReport> parseXLSFileChequeIShopReport(File file) {
		List<IShopRowFromReport> result = new ArrayList<>();

		try (FileInputStream fis = new FileInputStream(file);
			 HSSFWorkbook workbook = new HSSFWorkbook(fis)) {

			HSSFSheet sheet = workbook.getSheetAt(2); // 3-я страница
			DataFormatter formatter = new DataFormatter();

			for (int i = 3; i <= sheet.getLastRowNum(); i++) {
				Row row = sheet.getRow(i);
				if (row == null) continue;

				String[] rowValues = new String[18]; // По количеству колонок
				for (int j = 0; j < rowValues.length; j++) {
					Cell cell = row.getCell(j, Row.MissingCellPolicy.CREATE_NULL_AS_BLANK);
					rowValues[j] = formatter.formatCellValue(cell).trim();
				}

				result.add(new IShopRowFromReport(rowValues));
			}

		} catch (Exception e) {
			throw new RuntimeException("Error parsing XLS file", e);
		}

		return result;
	}

	public static boolean isFilesIdentical(File file1, File file2) throws IOException {
		byte[] bytes1 = Files.readAllBytes(file1.toPath());
		byte[] bytes2 = Files.readAllBytes(file2.toPath());
		return Arrays.equals(bytes1, bytes2);
	}

	@SneakyThrows
	public static List<IShopRowFormDocSuccess> parseDocSuccessFile(File file) {
		String fileName = file.getName().toLowerCase();

		if (fileName.endsWith(".csv")) {
			return parseCsv(file);
		} else if (fileName.endsWith(".xls") || fileName.endsWith(".xlsx")) {
			return parseExcel(file);
		} else {
			throw new IllegalArgumentException("Unsupported file format: " + fileName);
		}
	}

	private static List<IShopRowFormDocSuccess> parseCsv(File file) throws Exception {
		List<IShopRowFormDocSuccess> result = new ArrayList<>();

		try (CSVReader reader = new CSVReader(new InputStreamReader(new FileInputStream(file), Charset.forName("Windows-1251")))) {
			// Пропускаем заголовок
			reader.skip(1);

			String[] nextLine;
			while ((nextLine = reader.readNext()) != null) {
				// Создаем массив с гарантированной длиной 18
				String[] values = Arrays.copyOf(nextLine, 18);
				// Заполняем null значения пустыми строками
				for (int i = 0; i < values.length; i++) {
					if (values[i] == null) {
						values[i] = "";
					}
				}
				result.add(new IShopRowFormDocSuccess(values));
			}
		}
		return result;
	}

	private static List<IShopRowFormDocSuccess> parseExcel(File file) throws Exception {
		List<IShopRowFormDocSuccess> result = new ArrayList<>();

		try (Workbook workbook = WorkbookFactory.create(file)) {
			Sheet sheet = workbook.getSheetAt(0);

			boolean firstRow = true;

			for (Row row : sheet) {
				if (firstRow) {
					firstRow = false;
					continue;
				}

				// Проверяем, что строка не пустая
				if (isRowEmpty(row)) {
					continue;
				}

				String[] values = new String[18];
				Arrays.fill(values, "");

				for (int i = 0; i < Math.min(18, row.getLastCellNum()); i++) {
					values[i] = getCellStringValue(row.getCell(i));
				}

				result.add(new IShopRowFormDocSuccess(values));
			}
		}
		return result;
	}

	private static boolean isRowEmpty(Row row) {
		if (row == null) {
			return true;
		}
		for (int i = row.getFirstCellNum(); i < row.getLastCellNum(); i++) {
			Cell cell = row.getCell(i);
			if (cell != null && cell.getCellType() != CellType.BLANK) {
				return false;
			}
		}
		return true;
	}

	private static String getCellStringValue(Cell cell) {
		if (cell == null) return "";
		DataFormatter formatter = new DataFormatter();
		return formatter.formatCellValue(cell).trim();
	}
}
