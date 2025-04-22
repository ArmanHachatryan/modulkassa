package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum VatTag {

    TAG_1102(1102),
    TAG_1103(1103),
    TAG_1104(1104),
    TAG_1105(1105),
    TAG_1106(1106),
    TAG_1107(1107),
    TAG_1109(1109),
    TAG_1110(1110),
    TAG_1111(1111),
    TAG_1112(1112);

    private final int value;
}
