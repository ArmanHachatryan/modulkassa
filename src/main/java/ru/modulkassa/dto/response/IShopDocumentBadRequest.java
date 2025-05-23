package ru.modulkassa.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IShopDocumentBadRequest {

    private String timestamp;
    private Integer status;
    private String error;
    private ArrayList<Error> errors;
    private String message;
    private String code;
    private String path;
}
