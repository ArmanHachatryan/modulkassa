package ru.modulkassa.dtoFront.discount;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscountTableRowData {

	private String code;
	private String name;
	private String size;
}
