package io.github.marinosagap.aade.mydata.xml;

import java.lang.reflect.RecordComponent;

/**
 * Metadata about a single component of a model record.
 *
 * @param component   the reflective component, used to read and write the value
 * @param rawType     the declared type of the component, {@link java.util.List}
 *                    for a list
 * @param elementType the element type of a list, {@code null} otherwise
 * @param list        whether the component holds a list
 * @param kind        the kind of the value the component holds
 */
record ComponentModel(
        RecordComponent component,
        Class<?> rawType,
        Class<?> elementType,
        boolean list,
        ValueKind kind) {

    /**
     * Returns the name of the component, which is also its XML element name.
     *
     * @return the component name
     */
    String name() {
        return component.getName();
    }
}
