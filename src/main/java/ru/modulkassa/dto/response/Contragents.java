package ru.modulkassa.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class Contragents {

    private ArrayList<ContragentData> data;
    private Integer pos;
    private Integer total_count;
}
