package ru.modulkassa.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PosUserInfo {

    private String email;
    private String password;
    private String userName;
    private String userCompanyName;
    private String phone;
}
