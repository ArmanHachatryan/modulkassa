package ru.modulkassa.dto.request.atol;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Item {

    private String name;
    private Double price;
    private Double quantity;
    private Integer measure;
    private Double sum;
    private String payment_method;
    private Integer payment_object;
    private Vat vat;
}
