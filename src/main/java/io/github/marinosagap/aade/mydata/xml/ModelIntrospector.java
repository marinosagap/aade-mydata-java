package io.github.marinosagap.aade.mydata.xml;

import io.github.marinosagap.aade.mydata.model.Counterpart;
import io.github.marinosagap.aade.mydata.model.Issuer;
import io.github.marinosagap.aade.mydata.model.Party;
import io.github.marinosagap.aade.mydata.model.request.BookInfo;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Reflective view over the model records and enums.
 *
 * <p>The XML codec never hardcodes the shape of a model record. It asks this
 * introspector for the components of a record, in declaration order, together
 * with the kind of value each component holds, and it asks for the canonical
 * constructor to rebuild the record after a read.</p>
 *
 * <p>Results are cached per type, because the same records are inspected over
 * and over while a document is written or read.</p>
 */
final class ModelIntrospector {

    /** The cached record metadata, keyed by record type. */
    private static final ClassValue<RecordModel> MODELS = new ClassValue<>() {
        @Override
        protected RecordModel computeValue(Class<?> type) {
            return buildModel(type);
        }
    };

    /** The cached enum metadata, keyed by enum type. */
    private static final ClassValue<EnumCodec> ENUM_CODECS = new ClassValue<>() {
        @Override
        protected EnumCodec computeValue(Class<?> type) {
            return EnumCodec.of(type);
        }
    };

    /**
     * XML names that AADE uses instead of the canonical component name.
     *
     * <p>The book API documentation is inconsistent about
     * {@code selfpricing} and {@code selfPricing}; the canonical component is
     * the capitalised form, and the lower-case form is accepted when
     * reading.</p>
     */
    private static final Map<Class<?>, Map<String, String>> XML_ALIASES = Map.of(
            BookInfo.class, Map.of("selfpricing", "selfPricing"));

    private ModelIntrospector() {
    }

    /**
     * Returns the metadata of a model record.
     *
     * @param recordType the record type
     * @return the record metadata
     * @throws NullPointerException     if {@code recordType} is {@code null}
     * @throws IllegalArgumentException if {@code recordType} is not a record or
     *                                  declares a component of an unsupported type
     */
    static RecordModel model(Class<?> recordType) {
        Objects.requireNonNull(recordType, "recordType");
        return MODELS.get(recordType);
    }

    /**
     * Maps an XML element name to the component name of a record.
     *
     * <p>Most element names are the component name. A small alias table covers
     * names that AADE uses inconsistently, such as the book
     * {@code selfpricing} spelling.</p>
     *
     * @param recordType the record type
     * @param xmlName    the XML element name
     * @return the canonical component name
     * @throws NullPointerException if either argument is {@code null}
     */
    static String canonicalComponentName(Class<?> recordType, String xmlName) {
        Objects.requireNonNull(recordType, "recordType");
        Objects.requireNonNull(xmlName, "xmlName");
        Map<String, String> aliases = XML_ALIASES.get(recordType);
        return aliases == null ? xmlName : aliases.getOrDefault(xmlName, xmlName);
    }

    /**
     * Returns the wire code of an enum constant.
     *
     * @param enumValue the enum constant
     * @return the code, an {@link Integer} or a {@link String}
     * @throws NullPointerException     if {@code enumValue} is {@code null}
     * @throws IllegalArgumentException if {@code enumValue} is not an enum constant
     */
    static Object enumCode(Object enumValue) {
        Objects.requireNonNull(enumValue, "enumValue");
        if (!enumValue.getClass().isEnum()) {
            throw new IllegalArgumentException(
                    "Not an enum value: " + enumValue.getClass().getName());
        }
        return ENUM_CODECS.get(enumValue.getClass()).code(enumValue);
    }

    /**
     * Looks up an enum constant by its wire code.
     *
     * @param enumType the enum type
     * @param code     the wire code
     * @return the matching enum constant
     * @throws NullPointerException     if either argument is {@code null}
     * @throws IllegalArgumentException if the code is unknown or malformed
     */
    static Object parseEnum(Class<?> enumType, String code) {
        Objects.requireNonNull(enumType, "enumType");
        Objects.requireNonNull(code, "code");
        return ENUM_CODECS.get(enumType).fromCode(code);
    }

    /**
     * Returns the party implementation to use for a component.
     *
     * <p>Only the counterpart is distinct; every other party component, such
     * as the issuer or the correlated entity, is an {@link Issuer}.</p>
     *
     * @param componentName the component name
     * @return the party implementation
     * @throws NullPointerException if {@code componentName} is {@code null}
     */
    static Class<?> partyImplementation(String componentName) {
        Objects.requireNonNull(componentName, "componentName");
        return switch (componentName) {
            case "counterpart" -> Counterpart.class;
            default -> Issuer.class;
        };
    }

    private static RecordModel buildModel(Class<?> recordType) {
        if (!recordType.isRecord()) {
            throw new IllegalArgumentException(
                    "Not a record type: " + recordType.getName());
        }
        RecordComponent[] recordComponents = recordType.getRecordComponents();
        List<ComponentModel> components = new ArrayList<>(recordComponents.length);
        Map<String, ComponentModel> byName = new LinkedHashMap<>();
        Class<?>[] parameterTypes = new Class<?>[recordComponents.length];
        for (int index = 0; index < recordComponents.length; index++) {
            RecordComponent component = recordComponents[index];
            Class<?> rawType = component.getType();
            parameterTypes[index] = rawType;
            boolean list = List.class.equals(rawType);
            Class<?> elementType = list ? elementTypeOf(component) : null;
            ValueKind kind = kindOf(list ? elementType : rawType);
            ComponentModel componentModel =
                    new ComponentModel(component, rawType, elementType, list, kind);
            components.add(componentModel);
            byName.put(componentModel.name(), componentModel);
        }
        Constructor<?> constructor;
        try {
            constructor = recordType.getDeclaredConstructor(parameterTypes);
        } catch (NoSuchMethodException e) {
            throw new IllegalArgumentException(
                    "No canonical constructor for " + recordType.getName(), e);
        }
        return new RecordModel(recordType, components, byName, constructor);
    }

    private static Class<?> elementTypeOf(RecordComponent component) {
        Type genericType = component.getGenericType();
        if (genericType instanceof ParameterizedType parameterizedType) {
            Type[] arguments = parameterizedType.getActualTypeArguments();
            if (arguments.length == 1 && arguments[0] instanceof Class<?> elementType) {
                return elementType;
            }
        }
        throw new IllegalArgumentException(
                "Cannot resolve the element type of " + component.getName());
    }

    private static ValueKind kindOf(Class<?> type) {
        if (String.class.equals(type)) {
            return ValueKind.STRING;
        }
        if (BigDecimal.class.equals(type)) {
            return ValueKind.BIG_DECIMAL;
        }
        if (Integer.class.equals(type)) {
            return ValueKind.INTEGER;
        }
        if (Long.class.equals(type)) {
            return ValueKind.LONG;
        }
        if (Boolean.class.equals(type)) {
            return ValueKind.BOOLEAN;
        }
        if (LocalDate.class.equals(type)) {
            return ValueKind.LOCAL_DATE;
        }
        if (LocalTime.class.equals(type)) {
            return ValueKind.LOCAL_TIME;
        }
        if (LocalDateTime.class.equals(type)) {
            return ValueKind.LOCAL_DATE_TIME;
        }
        if (type.isEnum()) {
            return ValueKind.ENUM;
        }
        if (Party.class.isAssignableFrom(type)) {
            return ValueKind.PARTY;
        }
        if (type.isRecord()) {
            return ValueKind.RECORD;
        }
        throw new IllegalArgumentException(
                "Unsupported component type: " + type.getName());
    }

    /**
     * The reflective bridge between an enum and its wire code.
     *
     * @param enumType      the enum type
     * @param codeMethod    the {@code code()} method
     * @param fromCodeMethod the matching {@code fromCode(...)} method
     * @param parameterType the parameter type of {@code fromCode(...)}
     */
    private record EnumCodec(
            Class<?> enumType,
            Method codeMethod,
            Method fromCodeMethod,
            Class<?> parameterType) {

        static EnumCodec of(Class<?> enumType) {
            if (!enumType.isEnum()) {
                throw new IllegalArgumentException(
                        "Not an enum type: " + enumType.getName());
            }
            Method codeMethod = findCodeMethod(enumType);
            Method fromCodeMethod = findFromCodeMethod(enumType, codeMethod.getReturnType());
            return new EnumCodec(enumType, codeMethod, fromCodeMethod,
                    fromCodeMethod.getParameterTypes()[0]);
        }

        Object code(Object enumValue) {
            try {
                return codeMethod.invoke(enumValue);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(
                        "Cannot read the code of " + enumType.getName(), e);
            } catch (InvocationTargetException e) {
                throw new IllegalStateException(
                        "Cannot read the code of " + enumType.getName(), e.getCause());
            }
        }

        Object fromCode(String code) {
            Object argument = coerce(code);
            try {
                return fromCodeMethod.invoke(null, argument);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(
                        "Cannot parse a " + enumType.getName() + " code", e);
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                if (cause instanceof IllegalArgumentException) {
                    throw new IllegalArgumentException(
                            "Unknown " + enumType.getSimpleName() + " code: " + code, cause);
                }
                throw new IllegalStateException(
                        "Cannot parse a " + enumType.getName() + " code", cause);
            }
        }

        private Object coerce(String code) {
            if (int.class.equals(parameterType) || Integer.class.equals(parameterType)) {
                return Integer.valueOf(code);
            }
            if (String.class.equals(parameterType)) {
                return code;
            }
            throw new IllegalArgumentException(
                    "Unsupported enum code type: " + parameterType.getName());
        }

        private static Method findCodeMethod(Class<?> enumType) {
            for (Method method : enumType.getDeclaredMethods()) {
                if ("code".equals(method.getName())
                        && method.getParameterCount() == 0
                        && method.getReturnType() != void.class) {
                    return method;
                }
            }
            throw new IllegalArgumentException(
                    "No code() method on " + enumType.getName());
        }

        private static Method findFromCodeMethod(Class<?> enumType, Class<?> codeType) {
            for (Method method : enumType.getDeclaredMethods()) {
                if (!"fromCode".equals(method.getName())
                        || method.getParameterCount() != 1
                        || !Modifier.isStatic(method.getModifiers())) {
                    continue;
                }
                Class<?> parameterType = method.getParameterTypes()[0];
                if (parameterType.equals(codeType)
                        || (int.class.equals(codeType) && Integer.class.equals(parameterType))
                        || (Integer.class.equals(codeType) && int.class.equals(parameterType))) {
                    return method;
                }
            }
            throw new IllegalArgumentException(
                    "No fromCode(...) method on " + enumType.getName());
        }
    }
}
