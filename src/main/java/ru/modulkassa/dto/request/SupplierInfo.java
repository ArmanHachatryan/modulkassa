package ru.modulkassa.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SupplierInfo {

    private String name;
    private String inn;
    private ArrayList<String> phones;
}
