package ru.modulkassa.page.iShop.dto;

import lombok.Builder;
import lombok.Data;

import java.util.Comparator;

@Data
@Builder
public class UIIShopTableRowData {

	private String createdDate;
	private String documentType;
	private String documentNumber;
	private String documentSum;
	private String documentStatus;

	private static final String DELIMITER = "-LK-IMPORTED-";

	/**
	 * Компаратор для сортировки по номеру после "-LK-IMPORTED-"
	 */
	public static final Comparator<UIIShopTableRowData> BY_IMPORTED_ORDER =
			Comparator.comparingInt(UIIShopTableRowData::extractImportedIndex);

	private static int extractImportedIndex(UIIShopTableRowData row) {
		String docNum = row.getDocumentNumber();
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
