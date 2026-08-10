// ============================================================
// PATTERN: Observer (subject)
// ============================================================
package com.zoo.observer;

import java.util.ArrayList;
import java.util.List;

public abstract class ZooObservable {
    private final List<ZooObserver> observers = new ArrayList<>();

    public void addObserver(ZooObserver o) {
        if (!observers.contains(o)) observers.add(o);
    }

    public void removeObserver(ZooObserver o) {
        observers.remove(o);
    }

    protected void notifyObservers(Object arg) {
        for (ZooObserver o : new ArrayList<>(observers)) {
            o.update(this, arg);
        }
    }
}