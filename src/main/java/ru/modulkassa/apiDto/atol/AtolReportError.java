package ru.modulkassa.apiDto.atol;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AtolReportError {
	private Integer code;
	private String error_id;
	private String text;
	private String type;
}
