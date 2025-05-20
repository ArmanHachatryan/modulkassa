package ru.modulkassa.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ru.modulkassa.dto.InventPosition;
import ru.modulkassa.dto.MoneyPosition;
import ru.modulkassa.dto.CorrectionInfo;

import java.util.ArrayList;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IShopDocumentFiscalled {

    private String id;
    private String creationDateTime;
    private String docType;
    private String docNum;
    private String remoteId;
    private Double docSum;
    private Status status;
    private ArrayList<InventPosition> positions;
    private ArrayList<MoneyPosition> payments;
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
