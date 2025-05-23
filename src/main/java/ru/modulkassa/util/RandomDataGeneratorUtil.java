package ru.modulkassa.util;

import net.datafaker.Faker;
import ru.modulkassa.common.constants.*;
import ru.modulkassa.dto.request.IShopDocument;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

import static ru.modulkassa.util.RandomObjectGeneratorUtil.getAPIIShopDocumentChequeCorrection;
import static ru.modulkassa.util.RandomObjectGeneratorUtil.getAPIIShopDocumentCheque;

public class RandomDataGeneratorUtil {

    private static final Faker faker_en = new Faker(new Locale("en"));
    private static final Faker faker_ru = new Faker(new Locale("ru"));
    private static final String SPECIAL_CHARS = "!@#$%^&*";

    public static String generatePassword() {
        StringBuilder password = new StringBuilder();
        List<String> stringList = new ArrayList<>();

        Collections.addAll(
                stringList,
                faker_en.regexify("[a-z]"),
                faker_en.regexify("[A-Z]"),
                faker_en.regexify("[0-9]"),
                String.valueOf(SPECIAL_CHARS.charAt(faker_en.random().nextInt(SPECIAL_CHARS.length()))),
                faker_en.regexify("[a-zA-Z0-9" + Pattern.quote(SPECIAL_CHARS) + "]{4,10}")
        );
        Collections.shuffle(stringList);
        stringList.forEach(password::append);
        return password.toString();
    }

    public static String generateEmail() {
        return faker_en.internet().emailAddress();
    }

    public static String generateNumber() {
        String prefix = faker_en.bool().bool() ? "+7" : "8";
        String number = faker_en.number().digits(10);
        return prefix + number;
    }

    public static String generateNumber(String prefix) {
        String number = faker_en.number().digits(10);
        return prefix + number;
    }

    public static String generateUserFullName() {
        return faker_ru.name().fullName();
    }

    public static String generateCompanyName() {
        return faker_en.company().name();
    }

    public static boolean generateBoolean() {
        return faker_en.bool().bool();
    }

    public static <T extends Enum<?>> T generateEnumValue(Class<T> enumClass) {
        List<T> values = List.of(enumClass.getEnumConstants());
        return values.get(faker_en.random().nextInt(values.size()));
    }

    public static CheckDocType generateCheckDocType() {
        return generateEnumValue(CheckDocType.class);
    }

    public static TaxMode generateTaxMode() {
        return generateEnumValue(TaxMode.class);
    }

    public static PaymentType generatePaymentType() {
        return generateEnumValue(PaymentType.class);
    }

    public static PaymentMethod generatePaymentMethod() {
        return generateEnumValue(PaymentMethod.class);
    }

    public static Reason generateReason() {
        return generateEnumValue(Reason.class);
    }
    public static String generatePosition() {
        return generateEnumValue(ContragentRole.class).getRuName();
    }

    // Генерация ИНН Юр. лица
    public static String generateLegalInn() {
        int[] weights = {2, 4, 10, 3, 5, 9, 4, 6, 8};
        String base = faker_ru.number().digits(9);
        int controlDigit = calculateControlDigit(base, weights);
        return base + controlDigit;
    }

    // Генерация ИНН Физ. лица
    public static String generateIndividualInn() {
        String base = faker_ru.number().digits(10);
        int controlDigit1 = calculateControlDigit(base, new int[]{7, 2, 4, 10, 3, 5, 9, 4, 6, 8});
        String baseWithCd1 = base + controlDigit1;
        int controlDigit2 = calculateControlDigit(baseWithCd1, new int[]{3, 7, 2, 4, 10, 3, 5, 9, 4, 6, 8});
        return baseWithCd1 + controlDigit2;
    }

    // Подсчет контрольной цифры для ИНН
    private static int calculateControlDigit(String base, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += (base.charAt(i) - '0') * weights[i];
        }
        return (sum % 11) % 10;
    }

    public static String generateGUID() {
        return UUID.randomUUID().toString();
    }

    public static String generateAddress() {
        String region = generateAddressState();
        String city = faker_ru.address().city();
        String street = faker_ru.address().streetName();
        String buildingNumber = faker_ru.address().buildingNumber();

        return String.format("%s, г %s, ул %s, д %s", region, city, street, buildingNumber);
    }

    public static String generateAddressState() {
        return faker_ru.address().state();
    }

    public static Integer generatePosLinkToken() {
        return Integer.parseInt(faker_ru.regexify("[1-9]{8,8}"));
    }

    public static String generateCurrentIsoTimestamp() {
        return DateTimeFormatter.ISO_INSTANT.format(Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS));
    }

    public static String generateDocumentDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return LocalDate.now().format(formatter);
    }

    public static String generateBarcode() {
        return faker_en.number().digits(10);
    }

    public static String generateDocumentNum() {
        return faker_en.regexify("[1-9]{1,16}");
    }

    public static String generateFiscalSign() {
        return generateDocumentNum();
    }

    public static String generateItemName() {
        return faker_ru.commerce().productName();
    }

    public static Double generatePrice() {
        String priceStr = faker_ru.commerce().price().replace(',', '.');
        return HelperUtil.round(Double.parseDouble(priceStr), 2);
    }

    public static Double generateWholeQuantity() {
        return (double)generateIntegerBetween(1, 10);
    }

    public static Integer generateIntegerBetween1AND9() {
        return generateIntegerBetween(1, 9);
    }

    public static Integer generatePaymentsTypeForAtol() {
        return generateIntegerBetween(0, 9);
    }

    private static Integer generateIntegerBetween(int min, int max) {
        return faker_en.random().nextInt(min, max + 1);
    }

    public static String generateDiscountSize() {
        double result = faker_en.random().nextDouble(0.01, 100.00);
        return String.valueOf(Math.round(result * 100.0) / 100.0);
    }

    public static String generateDiscountName() {
        return faker_ru.darkSouls().covenants() + " " + faker_ru.random().nextInt();
    }

    public static String generateContragentPassword() {
        return faker_en.regexify("[0-9]{4}");
    }

    public static String generateKPP() {
        int region = faker_ru.random().nextInt(99) + 1;
        String regionStr = String.format("%02d", region);
        int inspectorate = faker_ru.random().nextInt(99) + 1;
        String inspStr = String.format("%02d", inspectorate);
        String reason = "001";
        return regionStr + inspStr + "00" + reason;
    }

    public static IShopDocument generateIShopDocument() {
        return RandomDataGeneratorUtil.generateBoolean() ? getAPIIShopDocumentCheque() : getAPIIShopDocumentChequeCorrection();
    }

    /* Дата и время в формате "dd.mm.yyyy hh.mm.ss" */
    public static String generateDateTime() {
        Instant now = Instant.now();
        Instant fiveYearsAgo = now.minusSeconds(5L * 365 * 24 * 60 * 60);
        Instant randomInstant = faker_en.timeAndDate().between(fiveYearsAgo, now);
        LocalDateTime localDateTime = LocalDateTime.ofInstant(randomInstant, ZoneId.systemDefault());
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");
        return localDateTime.format(formatter);
    }

    public static String generateSNOForAtol() {
        return generateEnumValue(TaxMode.class).getAtol();
    }

    public static Integer generateMeasureForAtol() {
        return generateEnumValue(Measure.class).getAtol();
    }

    public static Integer generatePaymentObjectForAtol() {
        return generateEnumValue(PaymentObject.class).getAtol();
    }

    public static String generateVatForAtol() {
        return generateEnumValue(VatTag.class).getAtol();
    }

    public static String generateAgentType() {
        return generateEnumValue(AgentType.class).name().toLowerCase();
    }
}

