package ru.modulkassa.dto.request.atol;

import lombok.Builder;
import lombok.Data;
import ru.modulkassa.dto.CorrectionInfo;

import java.util.ArrayList;

@Data
@Builder
public class Receipt {

    private CorrectionInfo correction_info;
    private Client client;
    private Company company;
    private ArrayList<Item> items;
    private ArrayList<Payment> payments;
    private Double total;
}
