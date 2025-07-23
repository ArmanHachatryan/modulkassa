package ru.modulkassa.apiDto.kkm;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PosUser {

	private String email;
	private String password;
	private String userName;
	private String userCompanyName;
	private String phone;
}
