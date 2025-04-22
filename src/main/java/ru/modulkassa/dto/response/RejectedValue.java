package ru.modulkassa.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RejectedValue {

    private String reason;
    private String documentDate;
    private String documentNum;
    private String fiscalSign;
}
