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
public class IShopDocuments {

	private List<IShopDocumentData> data;
	private Integer pos;
	private Integer total_count;
}
