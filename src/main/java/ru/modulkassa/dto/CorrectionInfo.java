package ru.modulkassa.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CorrectionInfo {

    public String documentDate;
    public String documentNum;
    public String reason;
    public String fiscalSign;
}
