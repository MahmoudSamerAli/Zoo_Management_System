// ============================================================
// PATTERNS: Singleton, Observer (subject), Abstract Factory (holds factory), Iterator (Enumeration))
// ============================================================
package com.zoo.domain.service;

import com.zoo.domain.model.Species;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.factory.ZooFactory;
import com.zoo.observer.ZooObservable;
import com.zoo.persistence.dataaccess.SpeciesDataAccess;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class SpeciesService extends ZooObservable {
    private static SpeciesService instance;
    private ZooAbstractFactory factory;

    private SpeciesService() { factory = ZooFactory.getInstance(); }
    public static SpeciesService getInstance() { if (instance == null) instance = new SpeciesService(); return instance; }
    public ZooAbstractFactory getFactory() { return factory; }
    public void setFactory(ZooAbstractFactory f) { this.factory = f; }

    public List<Species> getAllSpecies() { return SpeciesDataAccess.loadAll(); }
    public Enumeration<Species> getSpeciesEnumeration() { return Collections.enumeration(SpeciesDataAccess.loadAll()); }

    public void addSpecies(Species s) {
        List<Species> all = SpeciesDataAccess.loadAll();
        if (all.stream().anyMatch(x -> x.getId().equals(s.getId()) || x.getCommonName().equalsIgnoreCase(s.getCommonName())))
            throw new IllegalArgumentException("Species already exists");
        all.add(s);
        SpeciesDataAccess.saveAll(all);
        notifyObservers(s);
    }

    public void updateSpecies(Species updated) {
        List<Species> all = SpeciesDataAccess.loadAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(updated.getId())) {
                all.set(i, updated);
                SpeciesDataAccess.saveAll(all);
                notifyObservers(updated);
                return;
            }
        }
        throw new IllegalArgumentException("Species not found");
    }

    public void deleteSpecies(String id) {
        List<Species> all = SpeciesDataAccess.loadAll();
        all.removeIf(s -> s.getId().equals(id));
        SpeciesDataAccess.saveAll(all);
        notifyObservers(null);
    }
}