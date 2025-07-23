package ru.modulkassa.apiDto.iShopDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class FailureInfo {

	private String type;
	private String message;
}
