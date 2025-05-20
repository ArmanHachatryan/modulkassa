package ru.modulkassa.dto.response.atol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AtolToken {

    private String error;
    private String token;
    private String timestamp;
}
