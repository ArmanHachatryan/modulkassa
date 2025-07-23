package ru.modulkassa.apiDto.iShopDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IShopDocumentBadResponse {

	private String timestamp;
	private Integer status;
	private String error;
	private List<Error> errors;
	private String message;
	private String code;
	private String path;
}
