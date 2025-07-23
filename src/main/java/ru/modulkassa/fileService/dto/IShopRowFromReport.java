package ru.modulkassa.fileService.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Comparator;

/**
 * Объект для заполнений строк из xls файла отчета на вкладке Интернет-магазин
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IShopRowFromReport {

	private String retailPointName; // точка продаж
	private String docType; // тип операции
	private String date; // дата
	private String time; // время
	private String chequeNumberERP; // номер чека
	private String chequeNumber; // номер чека
	private String productName; // Товар
	private String barcode; // ШК
	private String taxSystem; // СНО
	private String quantity;
	private String price;
	private String sum;
	private String total;
	private String discount;
	private String paymentType;
	private String status;
	private String fiscalizationDate;
	private String fiscalizationTime;

	public IShopRowFromReport(String[] values) {
		this.retailPointName = values[0];
		this.docType = values[1];
		this.date = values[2];
		this.time = values[3];
		this.chequeNumberERP = values[4];
		this.chequeNumber = values[5];
		this.productName = values[6];
		this.barcode = values[7];
		this.taxSystem = values[8];

		this.quantity = values[9];
		this.price = values[10];
		this.sum = values[11];
		this.total = values[12];
		this.discount = values[13];
		this.paymentType = values[14];
		this.status = values[15];
		this.fiscalizationDate = values[16];
		this.fiscalizationTime = values[17];
	}

	private static final String DELIMITER = "-LK-IMPORTED-";

	/**
	 * Компаратор для сортировки по номеру после "-LK-IMPORTED-"
	 */
	public static final Comparator<IShopRowFromReport> BY_IMPORTED_ORDER =
			Comparator.comparingInt(IShopRowFromReport::extractImportedIndex);

	private static int extractImportedIndex(IShopRowFromReport row) {
		String docNum = row.chequeNumber;
		if (docNum == null) return -1;

		int idx = docNum.lastIndexOf(DELIMITER);
		if (idx == -1) return -1;

		String numberPart = docNum.substring(idx + DELIMITER.length());
		try {
			return Integer.parseInt(numberPart.trim());
		} catch (NumberFormatException e) {
			return -1;
		}
	}
}
