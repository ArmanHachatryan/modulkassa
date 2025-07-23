package ru.modulkassa.apiDto.iShopDocument;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class RejectedValue {

	private String reason;
	private String documentDate;
	private String documentNum;
	private String fiscalSign;
	private String name;
	private Double price;
	private Double quantity;
	private Integer vatTag;
	private String barcode;
	private Double discSum;
	private String paymentObject;
	private String paymentMethod;
	private AgentInfo agentInfo;
	private String measure;
	private SupplierInfo supplierInfo;
}
