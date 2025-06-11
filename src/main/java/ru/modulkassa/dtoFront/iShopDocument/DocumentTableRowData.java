package ru.modulkassa.dtoFront.iShopDocument;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentTableRowData {

	private String createdDate;
	private String documentType;
	private String documentNumber;
	private String documentSum;
	private String documentStatus;
}
