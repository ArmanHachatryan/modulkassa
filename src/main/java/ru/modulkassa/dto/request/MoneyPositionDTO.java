package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MoneyPositionDTO {

    private String paymentType;
    private Double sum;
}
