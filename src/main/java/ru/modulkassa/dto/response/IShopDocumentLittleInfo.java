package ru.modulkassa.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IShopDocumentLittleInfo {

    private String id;
    private String checkoutDateTime;
    private String docType;
    private String docNum;
    private Double docSum;
    private String currentState;
    private String timeStatusChanged;
}
