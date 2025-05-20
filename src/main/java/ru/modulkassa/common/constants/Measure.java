package ru.modulkassa.common.constants;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum Measure {

    PCS(0),
    KG(11),
    G(10),
    T(12),
    CM(20),
    DM(21),
    M(22),
    CM2(30),
    DM2(31),
    M2(32),
    MLTR(40),
    LTR(41),
    M3(42),
    KWH(50),
    GCAL(51),
    DAYS(70),
    H(71),
    MIN(72),
    SEC(73),
    KBYTE(80),
    MBYTE(81),
    GBYTE(82),
    TBYTE(83),
    OTHER(255);

    private final Integer atol;
}
