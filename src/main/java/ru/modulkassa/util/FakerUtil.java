package ru.modulkassa.util;

import net.datafaker.Faker;
import ru.modulkassa.common.constants.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.regex.Pattern;

public class FakerUtil {

    private static final Faker faker_en = new Faker(new Locale("en"));
    private static final Faker faker_ru = new Faker(new Locale("ru"));
    private static final String SPECIAL_CHARS = "!@#$%^&*";

    public static String generateRandomPassword() {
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

    public static String generateRandomEmail() {
        return faker_en.internet().emailAddress();
    }

    public static String generatePhoneNumber() {
        String prefix = faker_en.bool().bool() ? "+7" : "8";
        String number = faker_en.number().digits(10);
        return prefix + number;
    }

    public static String generatePhoneNumber(String prefix) {
        String number = faker_en.number().digits(10);
        return prefix + number;
    }

    public static String generateRandomUserFullName() {
        return faker_ru.name().fullName();
    }

    public static String generateRandomCompanyName() {
        return faker_en.company().name();
    }

    public static boolean generateRandomBoolean() {
        return faker_en.bool().bool();
    }

    public static <T extends Enum<?>> T generateRandomEnumValue(Class<T> enumClass) {
        List<T> values = List.of(enumClass.getEnumConstants());
        return values.get(faker_en.random().nextInt(values.size()));
    }

    public static CheckDocType generateCheckDocType() {
        return generateRandomEnumValue(CheckDocType.class);
    }

    public static TaxMode generateTaxMode() {
        return generateRandomEnumValue(TaxMode.class);
    }

    public static PaymentType generatePaymentType() {
        return generateRandomEnumValue(PaymentType.class);
    }

    public static PaymentMethod generatePaymentMethod() {
        return generateRandomEnumValue(PaymentMethod.class);
    }

    public static Reason generateReason() {
        return generateRandomEnumValue(Reason.class);
    }
    public static String generatePosition() {
        return generateRandomEnumValue(ContragentRole.class).getRuName();
    }

    // Генерация ИНН Юр. лица
    public static String generateRandomLegalInn() {
        int[] weights = {2, 4, 10, 3, 5, 9, 4, 6, 8};
        String base = faker_ru.number().digits(9);
        int controlDigit = calculateControlDigit(base, weights);
        return base + controlDigit;
    }

    // Генерация ИНН Физ. лица
    public static String generateRandomIndividualInn() {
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

    public static String generateRandomUUID() {
        return UUID.randomUUID().toString();
    }

    public static String generateRandomAddress() {
        String region = generateRandomAddressState();
        String city = faker_ru.address().city();
        String street = faker_ru.address().streetName();
        String buildingNumber = faker_ru.address().buildingNumber();

        return String.format("%s, г %s, ул %s, д %s", region, city, street, buildingNumber);
    }

    public static String generateRandomAddressState() {
        return faker_ru.address().state();
    }

    public static Integer generateRandomPosLinkToken() {
        return Integer.parseInt(faker_ru.regexify("[1-9]{8,8}"));
    }

    public static String generateCurrentIsoTimestamp() {
        return DateTimeFormatter.ISO_INSTANT.format(Instant.now().truncatedTo(java.time.temporal.ChronoUnit.SECONDS));
    }

    public static String generateDocumentDate() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd.MM.yyyy");
        return LocalDate.now().format(formatter);
    }

    public static String generateRandomBarcode() {
        return faker_en.number().digits(10);
    }

    public static String generateRandomDocumentNum() {
        return faker_en.regexify("[1-9]{1,16}");
    }

    public static String generateRandomFiscalSign() {
        return generateRandomDocumentNum();
    }

    public static String generateRandomItemName() {
        return faker_ru.commerce().productName();
    }

    public static Double generateRandomPrice() {
        return Double.parseDouble(faker_ru.commerce().price().replace(',', '.'));
    }

    public static Double generateWholeNumberBetween1_11() {
        return (double)faker_ru.random().nextInt(1, 11);
    }

    public static Integer generateRandomIntegerBetween1_9() {
        return faker_ru.random().nextInt(1, 9);
    }

    public static String generateStringDiscountSize() {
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
}

