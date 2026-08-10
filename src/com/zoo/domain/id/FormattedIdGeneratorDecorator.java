// ============================================================
// PATTERN: Decorator (concrete decorator)
// ============================================================
package com.zoo.domain.id;

import com.zoo.domain.model.*;
import com.zoo.persistence.dataaccess.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FormattedIdGeneratorDecorator implements IdGenerator {
    private final IdGenerator wrappedGenerator;
    private final Map<String, Integer> counters = new HashMap<>();
    private final Map<String, String> prefixes = new HashMap<>();

    public FormattedIdGeneratorDecorator(IdGenerator wrapped) {
        this.wrappedGenerator = wrapped;
        initPrefixes();
        initializeCounters();
    }

    private void initPrefixes() {
        prefixes.put("Animal",   "A");
        prefixes.put("Employee", "E");
        prefixes.put("Enclosure","EN");
        prefixes.put("Species",  "SP");
        prefixes.put("Visitor",  "V");
        prefixes.put("Income",   "I");
    }

    private void initializeCounters() {
        for (String type : prefixes.keySet()) {
            counters.put(type, findNextNumber(type));
        }
    }

    private int findNextNumber(String entityType) {
        List<?> all = loadEntities(entityType);
        int max = 0;
        String prefix = prefixes.get(entityType);
        for (Object obj : all) {
            String id = getId(obj);
            if (id != null && id.startsWith(prefix) && id.length() > prefix.length()) {
                try {
                    int num = Integer.parseInt(id.substring(prefix.length()));
                    if (num > max) max = num;
                } catch (NumberFormatException ignored) {}
            }
        }
        return max + 1;
    }

    private List<?> loadEntities(String type) {
        switch (type) {
            case "Animal":   return AnimalDataAccess.loadAll();
            case "Employee": return EmployeeDataAccess.loadAll();
            case "Enclosure":return EnclosureDataAccess.loadAll();
            case "Species":  return SpeciesDataAccess.loadAll();
            case "Visitor":  return VisitorDataAccess.loadAll();
            case "Income":   return IncomeDataAccess.loadAll();
            default:         return List.of();
        }
    }

    private String getId(Object obj) {
        if (obj instanceof Animal)   return ((Animal) obj).getId();
        if (obj instanceof Employee) return ((Employee) obj).getId();
        if (obj instanceof Enclosure)return ((Enclosure) obj).getId();
        if (obj instanceof Species)  return ((Species) obj).getId();
        if (obj instanceof Visitor)  return ((Visitor) obj).getId();
        if (obj instanceof Income)   return ((Income) obj).getId();
        return null;
    }

    @Override
    public String generate(String entityType) {
        int next = counters.getOrDefault(entityType, 1);
        String prefix = prefixes.getOrDefault(entityType, "X");
        counters.put(entityType, next + 1);
        return String.format("%s%03d", prefix, next);
    }
}