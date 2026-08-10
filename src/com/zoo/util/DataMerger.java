package com.zoo.util;

import java.util.*;
import java.util.function.Function;

public class DataMerger {
    public static <T> List<T> merge(List<T> primary, List<T> secondary, Function<T, String> keyExtractor) {
        Map<String, T> map = new LinkedHashMap<>();
        for (T item : primary) map.put(keyExtractor.apply(item), item);
        for (T item : secondary) {
            String key = keyExtractor.apply(item);
            if (!map.containsKey(key)) map.put(key, item);
        }
        return new ArrayList<>(map.values());
    }
}