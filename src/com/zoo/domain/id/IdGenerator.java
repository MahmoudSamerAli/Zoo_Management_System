// ============================================================
// PATTERN: Decorator (component interface)
// ============================================================
package com.zoo.domain.id;

public interface IdGenerator {
    String generate(String entityType);
}