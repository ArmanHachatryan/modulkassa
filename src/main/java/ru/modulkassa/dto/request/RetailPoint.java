package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;


@Data
@Builder
public class RetailPoint {

    private Settings settings;
    private String name;
    private String address;
    private String phone;
    private String inn;
    private String id;
}
