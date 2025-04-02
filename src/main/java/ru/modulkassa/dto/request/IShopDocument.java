package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;
import ru.modulkassa.dto.CorrectionInfo;
import ru.modulkassa.dto.InventPosition;
import ru.modulkassa.dto.MoneyPosition;

import java.util.ArrayList;

@Data
@Builder
public class IShopDocument {

    private String docNum;
    private String id;
    private String docType;
    private String checkoutDateTime;
    private String email;
    private Boolean printReceipt;
    private String cashierName;
    private String taxMode;
    private CorrectionInfo correctionInfo;
    private ArrayList<InventPosition> inventPositions;
    private ArrayList<MoneyPosition> moneyPositions;

    public Double getResultSum() {
        return moneyPositions.stream().mapToDouble(MoneyPosition::getSum).sum();
    }
}
