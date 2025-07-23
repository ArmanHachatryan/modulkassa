package ru.modulkassa.apiDto.atol;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Payment {

	private Integer type;
	private Double sum;
}
