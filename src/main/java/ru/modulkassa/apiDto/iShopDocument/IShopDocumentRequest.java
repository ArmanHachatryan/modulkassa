package ru.modulkassa.apiDto.iShopDocument;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class IShopDocumentRequest {

	private String docNum;
	private String id;
	private String docType;
	private String checkoutDateTime;
	private String email;
	private Boolean printReceipt;
	private String cashierName;
	private String taxMode;
	private CorrectionInfo correctionInfo;
	private List<InventPosition> inventPositions;
	private List<MoneyPosition> moneyPositions;

	public Double getResultSum() {
		return moneyPositions.stream().mapToDouble(MoneyPosition::getSum).sum();
	}
}
