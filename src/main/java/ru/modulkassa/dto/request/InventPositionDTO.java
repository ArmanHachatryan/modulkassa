package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class InventPositionDTO {

    private String barcode;
    private String name;
    private String measure;
    private Double price;
    private Double quantity;
    private Integer vatTag;
    private String paymentObject;
    private String paymentMethod;
}
