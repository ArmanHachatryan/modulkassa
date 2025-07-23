package ru.modulkassa.apiDto.atol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AtolTokenCreateResponse {

	private String error;
	private String token;
	private String timestamp;
}
