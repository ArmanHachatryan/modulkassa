package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum VatTag {

    TAG_1102(1102, "vat20"), //20%
    TAG_1103(1103, "vat10"), //10%
    TAG_1104(1104, "vat0"), //0%
    TAG_1105(1105, "none"), //не облагается
    TAG_1106(1106, "vat120"), //20/120
    TAG_1107(1107, "vat110"), //10/110
    TAG_1109(1109, "vat5"), //5%
    TAG_1110(1110, "vat7"), //7%
    TAG_1111(1111, "vat105"), //5/105
    TAG_1112(1112, "vat107"); //7/107

    private final int value;
    private final String atol;
}
