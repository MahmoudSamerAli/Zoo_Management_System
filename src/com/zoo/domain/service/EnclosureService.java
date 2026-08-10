// ============================================================
// PATTERNS: Singleton, Observer (subject), Abstract Factory (holds factory), Iterator (Enumeration))
// ============================================================
package com.zoo.domain.service;

import com.zoo.domain.model.Enclosure;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.factory.ZooFactory;
import com.zoo.observer.ZooObservable;
import com.zoo.persistence.dataaccess.EnclosureDataAccess;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class EnclosureService extends ZooObservable {
    private static EnclosureService instance;
    private ZooAbstractFactory factory;

    private EnclosureService() { factory = ZooFactory.getInstance(); }
    public static EnclosureService getInstance() { if (instance == null) instance = new EnclosureService(); return instance; }
    public ZooAbstractFactory getFactory() { return factory; }
    public void setFactory(ZooAbstractFactory f) { this.factory = f; }

    public List<Enclosure> getAllEnclosures() { return EnclosureDataAccess.loadAll(); }
    public Enumeration<Enclosure> getEnclosureEnumeration() { return Collections.enumeration(EnclosureDataAccess.loadAll()); }

    public void addEnclosure(Enclosure e) {
        List<Enclosure> all = EnclosureDataAccess.loadAll();
        if (all.stream().anyMatch(x -> x.getId().equals(e.getId()) || x.getName().equalsIgnoreCase(e.getName())))
            throw new IllegalArgumentException("Duplicate enclosure");
        all.add(e);
        EnclosureDataAccess.saveAll(all);
        notifyObservers(e);
    }

    public void updateEnclosure(Enclosure updated) {
        List<Enclosure> all = EnclosureDataAccess.loadAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(updated.getId())) {
                all.set(i, updated);
                EnclosureDataAccess.saveAll(all);
                notifyObservers(updated);
                return;
            }
        }
        throw new IllegalArgumentException("Enclosure not found");
    }

    public void deleteEnclosure(String id) {
        List<Enclosure> all = EnclosureDataAccess.loadAll();
        all.removeIf(e -> e.getId().equals(id));
        EnclosureDataAccess.saveAll(all);
        notifyObservers(null);
    }
}