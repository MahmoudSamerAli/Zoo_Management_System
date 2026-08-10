// ============================================================
// PATTERNS: Singleton, Observer (subject), Abstract Factory (holds factory), Iterator (Enumeration))
// ============================================================
package com.zoo.domain.service;

import com.zoo.domain.model.Visitor;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.factory.ZooFactory;
import com.zoo.observer.ZooObservable;
import com.zoo.persistence.dataaccess.VisitorDataAccess;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class VisitorService extends ZooObservable {
    private static VisitorService instance;
    private ZooAbstractFactory factory;

    private VisitorService() { factory = ZooFactory.getInstance(); }
    public static VisitorService getInstance() { if (instance == null) instance = new VisitorService(); return instance; }
    public ZooAbstractFactory getFactory() { return factory; }
    public void setFactory(ZooAbstractFactory f) { this.factory = f; }

    public List<Visitor> getAllVisitors() { return VisitorDataAccess.loadAll(); }
    public Enumeration<Visitor> getVisitorEnumeration() { return Collections.enumeration(VisitorDataAccess.loadAll()); }

    public void addVisitor(Visitor v) {
        List<Visitor> all = VisitorDataAccess.loadAll();
        if (all.stream().anyMatch(x -> x.getFullName().equalsIgnoreCase(v.getFullName()) && x.getVisitDate().equals(v.getVisitDate())))
            throw new IllegalArgumentException("Visitor already recorded for this date");
        all.add(v);
        VisitorDataAccess.saveAll(all);
        notifyObservers(v);
    }

    public void updateVisitor(Visitor updated) {
        List<Visitor> all = VisitorDataAccess.loadAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(updated.getId())) {
                all.set(i, updated);
                VisitorDataAccess.saveAll(all);
                notifyObservers(updated);
                return;
            }
        }
        throw new IllegalArgumentException("Visitor not found");
    }

    public void deleteVisitor(String id) {
        List<Visitor> all = VisitorDataAccess.loadAll();
        all.removeIf(v -> v.getId().equals(id));
        VisitorDataAccess.saveAll(all);
        notifyObservers(null);
    }
}