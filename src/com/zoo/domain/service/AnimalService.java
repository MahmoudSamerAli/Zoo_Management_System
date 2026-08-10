// ============================================================
// PATTERNS: Singleton, Observer (subject), Abstract Factory (holds factory), Iterator (Enumeration))
// ============================================================
package com.zoo.domain.service;

import com.zoo.domain.model.Animal;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.factory.ZooFactory;
import com.zoo.observer.ZooObservable;
import com.zoo.persistence.dataaccess.AnimalDataAccess;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class AnimalService extends ZooObservable {
    // SINGLETON PATTERN
    private static AnimalService instance;
    // ABSTRACT FACTORY PATTERN
    private ZooAbstractFactory factory;

    private AnimalService() {
        this.factory = ZooFactory.getInstance();
    }

    public static AnimalService getInstance() {
        if (instance == null) instance = new AnimalService();
        return instance;
    }

    public ZooAbstractFactory getFactory() { return factory; }
    public void setFactory(ZooAbstractFactory f) { this.factory = f; }

    public List<Animal> getAllAnimals() { return AnimalDataAccess.loadAll(); }

    // ITERATOR PATTERN: returns Enumeration
    public Enumeration<Animal> getAnimalEnumeration() {
        return Collections.enumeration(AnimalDataAccess.loadAll());
    }

    public void addAnimal(Animal a) {
        List<Animal> all = AnimalDataAccess.loadAll();
        if (all.stream().anyMatch(x -> x.getId().equals(a.getId()))) throw new IllegalArgumentException("Duplicate animal");
        all.add(a);
        AnimalDataAccess.saveAll(all);
        // OBSERVER PATTERN: notify
        notifyObservers(a);
    }

    public void updateAnimal(Animal updated) {
        List<Animal> all = AnimalDataAccess.loadAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(updated.getId())) {
                all.set(i, updated);
                AnimalDataAccess.saveAll(all);
                notifyObservers(updated);
                return;
            }
        }
        throw new IllegalArgumentException("Animal not found");
    }

    public void deleteAnimal(String id) {
        List<Animal> all = AnimalDataAccess.loadAll();
        all.removeIf(a -> a.getId().equals(id));
        AnimalDataAccess.saveAll(all);
        notifyObservers(null);
    }
}