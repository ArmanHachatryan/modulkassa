package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CorrectionInfoDTO {

    public String documentDate;
    public String documentNum;
    public String reason;
    public String fiscalSign;
}
