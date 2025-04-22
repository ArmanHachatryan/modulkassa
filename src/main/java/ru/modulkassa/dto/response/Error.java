package ru.modulkassa.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Error {

    private String objectName;
    private String field;
    private RejectedValue rejectedValue;
    private String defaultMessage;
    private String code;
}
