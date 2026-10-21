package io.github.marinosagap.aade.mydata.xml;

import java.lang.reflect.Constructor;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Metadata about a model record: its components and its canonical constructor.
 *
 * @param type        the record type
 * @param components  the components, in declaration order
 * @param byName      the components indexed by name
 * @param constructor the canonical constructor, used to rebuild the record
 */
record RecordModel(
        Class<?> type,
        List<ComponentModel> components,
        Map<String, ComponentModel> byName,
        Constructor<?> constructor) {

    RecordModel {
        components = List.copyOf(components);
        byName = Collections.unmodifiableMap(new LinkedHashMap<>(byName));
        if (byName.size() != components.size()) {
            throw new IllegalArgumentException(
                    "Duplicate component names in " + type.getName());
        }
    }
}
