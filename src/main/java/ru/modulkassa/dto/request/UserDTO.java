package ru.modulkassa.dto.request;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDTO {

    private String captcha;
    private String email;
    private String password;
    private String phone;
    private String userCompanyName;
    private String userName;
}
