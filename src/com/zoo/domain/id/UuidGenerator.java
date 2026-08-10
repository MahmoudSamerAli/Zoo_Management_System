// ============================================================
// PATTERN: Decorator (concrete component)
// ============================================================
package com.zoo.domain.id;

import java.util.UUID;

public class UuidGenerator implements IdGenerator {
    @Override
    public String generate(String entityType) {
        return UUID.randomUUID().toString();
    }
}