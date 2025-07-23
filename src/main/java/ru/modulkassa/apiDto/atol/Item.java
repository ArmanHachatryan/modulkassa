package ru.modulkassa.apiDto.atol;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class Item {

	private String name;
	private Double price;
	private Double quantity;
	private Integer measure;
	private Double sum;
	private String payment_method;
	private Object payment_object;
	private Vat vat;
}
