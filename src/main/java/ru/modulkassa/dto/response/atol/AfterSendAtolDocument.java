package ru.modulkassa.dto.response.atol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AfterSendAtolDocument {

    private String uuid;
    private String timestamp;
    private String status;
}
