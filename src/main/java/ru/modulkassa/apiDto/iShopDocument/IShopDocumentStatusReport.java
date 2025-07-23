package ru.modulkassa.apiDto.iShopDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IShopDocumentStatusReport {

	private String status;
	private String fnState;
	private FiscalInfo fiscalInfo;
	private FailureInfo failureInfo;
	private String message;
	private String timeStatusChanged;
}
