package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

import java.util.ArrayList;

@Data
@Builder
public class DocumentDTO {

    private String docNum;
    private String id;
    private String docType;
    private String checkoutDateTime;
    private String email;
    private boolean printReceipt;
    private String cashierName;
    private String taxMode;
    private CorrectionInfoDTO correctionInfo;
    private ArrayList<InventPositionDTO> inventPositions;
    private ArrayList<MoneyPositionDTO> moneyPositions;
}
