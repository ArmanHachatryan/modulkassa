package ru.modulkassa.dto.request.atol;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DocumentAtolV5 {

    private String timestamp;
    private String external_id;
    private Receipt receipt;
}
