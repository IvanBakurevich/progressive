package com.github.ivanbakurevich.progressive.core.util;

import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import org.apache.commons.lang3.reflect.FieldUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Universal utility class for extracting Java constants using reflection.
 */
@UtilityClass
public class ConstantExtractor {

    /**
     * Extracts values of all public static final String fields from the target class.
     *
     * @param targetClass the class from which constants need to be extracted
     * @return an unmodifiable Set containing the extracted string values
     * @throws IllegalStateException if a field cannot be read due to security or access restrictions
     */
    public static Set<String> extractStringConstants(Class<?> targetClass) {
        return FieldUtils.getAllFieldsList(targetClass).stream()
                .filter(ConstantExtractor::isPublicStaticFinalString)
                .map(ConstantExtractor::readValue)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static boolean isPublicStaticFinalString(Field field) {
        int modifiers = field.getModifiers();
        return field.getType() == String.class
                && Modifier.isPublic(modifiers)
                && Modifier.isStatic(modifiers)
                && Modifier.isFinal(modifiers);
    }

    @SneakyThrows
    private static String readValue(Field field) {
        return (String) FieldUtils.readStaticField(field);
    }
}
