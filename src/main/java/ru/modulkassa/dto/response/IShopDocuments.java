package ru.modulkassa.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;
import lombok.Data;

import java.util.ArrayList;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class IShopDocuments {

    private ArrayList<IShopDocumentLittleInfo> data;
    private Integer pos;
    private Integer total_count;
}
