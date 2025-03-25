package ru.modulkassa.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AssociateDTO {

    private String password;
    private String userName;
    private String name;
    private String address;
}
