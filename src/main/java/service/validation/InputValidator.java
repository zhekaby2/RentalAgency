package service.validation;

import exception.ValidationException;

import java.math.BigDecimal;
import java.util.regex.Pattern;

/**
 * Проверка введённых данных регулярными выражениями и границами.
 * Все методы возвращают очищенное значение (без пробелов по краям) или бросают ValidationException.
 * Состояния у класса нет, поэтому методы статические.
 */
public final class InputValidator {
    // Имя или ФИО: начинается с буквы (любой язык), дальше буквы, пробел, точка, апостроф, дефис. Всего 2-100 символов
    private static final Pattern PERSON_NAME_PATTERN = Pattern.compile("^\\p{L}[\\p{L} .'-]{1,99}$");

    // Телефон: необязательный плюс, цифра, затем цифры, пробелы, скобки, дефисы, в конце цифра
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\+?\\d[\\d ()-]{5,18}\\d$");
    private static final int MIN_PHONE_DIGITS = 7;
    private static final int MAX_PHONE_DIGITS = 15;

    // Адрес: начинается с буквы или цифры, дальше буквы, цифры, пробел и знаки . , / ( ) № -. Всего 4-200 символов
    private static final Pattern ADDRESS_PATTERN = Pattern.compile("^[\\p{L}\\p{N}][\\p{L}\\p{N} .,/()№-]{3,199}$");

    // Логин: латиница, цифры, подчёркивание, точка, дефис. 3-30 символов
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[A-Za-z0-9_.-]{3,30}$");

    private static final int MIN_PASSWORD_LENGTH = 8;
    private static final int MAX_PASSWORD_LENGTH = 100;
    private static final int MAX_MONEY_SCALE = 2;

    private InputValidator() {}

    public static String requirePersonName(String value, String fieldLabel) {
        String trimmed = requireNotBlank(value, fieldLabel);
        if (!PERSON_NAME_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Поле «" + fieldLabel + "» заполнено неверно: допустимы буквы, пробел, точка, апостроф и дефис (2-100 символов)");
        }
        return trimmed;
    }

    public static String requirePhone(String value) {
        String trimmed = requireNotBlank(value, "Телефон");
        int digits = trimmed.replaceAll("\\D", "").length();
        if (!PHONE_PATTERN.matcher(trimmed).matches() || digits < MIN_PHONE_DIGITS || digits > MAX_PHONE_DIGITS) {
            throw new ValidationException("Телефон указан неверно. Пример: +375 29 123-45-67 (от " + MIN_PHONE_DIGITS + " до " + MAX_PHONE_DIGITS + " цифр)");
        }
        return trimmed;
    }

    public static String requireAddress(String value) {
        String trimmed = requireNotBlank(value, "Адрес");
        if (!ADDRESS_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Адрес заполнен неверно: допустимы буквы, цифры, пробел и знаки . , / ( ) № - (4-200 символов)");
        }
        return trimmed;
    }

    public static String requireUsername(String value) {
        String trimmed = requireNotBlank(value, "Логин");
        if (!USERNAME_PATTERN.matcher(trimmed).matches()) {
            throw new ValidationException("Логин заполнен неверно: допустимы латиница, цифры, символы _ . - (3-30 символов)");
        }
        return trimmed;
    }

    // Пароль не обрезается: пробелы по краям могут быть его частью
    public static String requirePassword(String value) {
        if (value == null || value.isEmpty()) {
            throw new ValidationException("Поле «Пароль» не заполнено");
        }
        if (value.length() < MIN_PASSWORD_LENGTH || value.length() > MAX_PASSWORD_LENGTH) {
            throw new ValidationException("Пароль должен быть от " + MIN_PASSWORD_LENGTH + " до " + MAX_PASSWORD_LENGTH + " символов");
        }
        return value;
    }

    // Денежная сумма: задана, больше нуля, не больше максимума, не больше двух знаков после запятой
    public static BigDecimal requirePositiveMoney(BigDecimal value, BigDecimal max, String fieldLabel) {
        if (value == null) {
            throw new ValidationException("Поле «" + fieldLabel + "» не заполнено");
        }
        if (value.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException(fieldLabel + " должна быть положительной");
        }
        if (value.compareTo(max) > 0) {
            throw new ValidationException(fieldLabel + " не должна превышать " + max.toPlainString());
        }
        if (value.stripTrailingZeros().scale() > MAX_MONEY_SCALE) {
            throw new ValidationException(fieldLabel + ": не более " + MAX_MONEY_SCALE + " знаков после запятой");
        }
        return value;
    }

    private static String requireNotBlank(String value, String fieldLabel) {
        if (value == null || value.isBlank()) {
            throw new ValidationException("Поле «" + fieldLabel + "» не заполнено");
        }
        return value.trim();
    }
}
