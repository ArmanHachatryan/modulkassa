package ru.modulkassa.apiDto.atol;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AtolDocument {

	private String timestamp;
	private String external_id;
	private Receipt receipt;
}
