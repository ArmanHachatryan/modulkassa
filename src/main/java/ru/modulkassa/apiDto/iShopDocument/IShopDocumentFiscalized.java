package ru.modulkassa.apiDto.iShopDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IShopDocumentFiscalized {

	private String id;
	private String creationDateTime;
	private String docType;
	private String docNum;
	private String remoteId;
	private Double docSum;
	private Status status;
	private List<InventPosition> positions;
	private List<MoneyPosition> payments;
	private String taxMode;
	private String clientName;
	private String clientInn;
	private String agentInfo;
	private String supplierInfo;
	private String additionalUserProperties;
	private String additionalCheckDetails;
	private String clientInfo;
	private CorrectionInfo correctionInfoDTO;
	private String industryRequisite;
	private String operationalRequisite;
	private String physicalAddress;
}
