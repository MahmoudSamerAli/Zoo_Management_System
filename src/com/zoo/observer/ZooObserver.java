// ============================================================
// PATTERN: Observer (observer interface)
// ============================================================
package com.zoo.observer;

public interface ZooObserver {
    void update(ZooObservable observable, Object arg);
}