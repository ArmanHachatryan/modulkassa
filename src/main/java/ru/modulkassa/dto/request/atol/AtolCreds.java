package ru.modulkassa.dto.request.atol;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AtolCreds {

    private String login;
    private String pass;
}
