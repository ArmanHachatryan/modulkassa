package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class PosLinkTokenDto {

    private Integer posLinkToken;
}
