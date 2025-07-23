package ru.modulkassa.apiDto.atol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AtolDocumentCreateResponse {

	private String uuid;
	private String timestamp;
	private String status;
}
