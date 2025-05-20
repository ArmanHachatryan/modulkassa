package ru.modulkassa.dto.response.atol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigInteger;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Payload {

    private Double total;
    private String fns_site;
    private String fn_number;
    private Integer shift_number;
    private String receipt_datetime;
    private Integer fiscal_receipt_number;
    private Integer fiscal_document_number;
    private String ecr_registration_number;
    private BigInteger fiscal_document_attribute;
}
