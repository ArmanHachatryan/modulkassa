package ru.modulkassa.apiDto.iShopDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class InventPosition {

	private String barcode;
	private String name;
	private String measure;
	private Double price;
	private Double quantity;
	private Integer vatTag;
	private String paymentObject;
	private String paymentMethod;
	private Double discSum;
	private AgentInfo agentInfo;
	private SupplierInfo supplierInfo;
}
