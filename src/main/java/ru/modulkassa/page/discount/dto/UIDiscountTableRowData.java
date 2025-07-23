package ru.modulkassa.page.discount.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UIDiscountTableRowData {

	private String code;
	private String name;
	private String size;
}
