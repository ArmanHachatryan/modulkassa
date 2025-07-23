package ru.modulkassa.apiDto.atol;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AtolCredentialRequest {

	private String login;
	private String pass;
}
