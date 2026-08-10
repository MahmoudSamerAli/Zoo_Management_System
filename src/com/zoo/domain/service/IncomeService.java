// ============================================================
// PATTERNS: Singleton, Observer (subject), Abstract Factory (holds factory), Iterator (Enumeration))
// ============================================================
package com.zoo.domain.service;

import com.zoo.domain.model.Income;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.factory.ZooFactory;
import com.zoo.observer.ZooObservable;
import com.zoo.persistence.dataaccess.IncomeDataAccess;
import com.zoo.util.Logger;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class IncomeService extends ZooObservable {
    private static IncomeService instance;
    private ZooAbstractFactory factory;

    private IncomeService() { factory = ZooFactory.getInstance(); }
    public static IncomeService getInstance() { if (instance == null) instance = new IncomeService(); return instance; }
    public ZooAbstractFactory getFactory() { return factory; }
    public void setFactory(ZooAbstractFactory f) { this.factory = f; }

    public List<Income> getAllIncomes() { return IncomeDataAccess.loadAll(); }
    public Enumeration<Income> getIncomeEnumeration() { return Collections.enumeration(IncomeDataAccess.loadAll()); }

    public void addIncome(Income i) {
        List<Income> all = IncomeDataAccess.loadAll();
        all.add(i);
        IncomeDataAccess.saveAll(all);
        notifyObservers(i);
        Logger.getInstance().info("Added income: " + i.getId() + " - " + i.getDescription() + " - $" + i.getAmount());
    }

    public void updateIncome(Income updated) {
        List<Income> all = IncomeDataAccess.loadAll();
        for (int idx = 0; idx < all.size(); idx++) {
            if (all.get(idx).getId().equals(updated.getId())) {
                all.set(idx, updated);
                IncomeDataAccess.saveAll(all);
                notifyObservers(updated);
                Logger.getInstance().info("Updated income: " + updated.getId());
                return;
            }
        }
        throw new IllegalArgumentException("Income not found");
    }

    public void deleteIncome(String id) {
        List<Income> all = IncomeDataAccess.loadAll();
        all.removeIf(i -> i.getId().equals(id));
        IncomeDataAccess.saveAll(all);
        notifyObservers(null);
        Logger.getInstance().info("Deleted income: " + id);
    }
}