package ru.modulkassa.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AfterSendIShopDocument {

    private String status;
    private String fnState;
    private String fiscalInfo;
    private String failureInfo;
    private String message;
    private String timeStatusChanged;
}
