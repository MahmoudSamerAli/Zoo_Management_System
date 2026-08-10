// ============================================================
// PATTERNS: Singleton, Observer (subject), Abstract Factory (holds factory), Iterator (Enumeration))
// ============================================================
package com.zoo.domain.service;

import com.zoo.domain.model.Employee;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;
import com.zoo.factory.ZooFactory;
import com.zoo.observer.ZooObservable;
import com.zoo.persistence.dataaccess.EmployeeDataAccess;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;

public class EmployeeService extends ZooObservable {
    private static EmployeeService instance;
    private ZooAbstractFactory factory;

    private EmployeeService() { this.factory = ZooFactory.getInstance(); }
    public static EmployeeService getInstance() { if (instance == null) instance = new EmployeeService(); return instance; }
    public ZooAbstractFactory getFactory() { return factory; }
    public void setFactory(ZooAbstractFactory f) { this.factory = f; }

    public List<Employee> getAllEmployees() { return EmployeeDataAccess.loadAll(); }
    public Enumeration<Employee> getEmployeeEnumeration() { return Collections.enumeration(EmployeeDataAccess.loadAll()); }

    public void addEmployee(Employee e) {
        List<Employee> all = EmployeeDataAccess.loadAll();
        if (all.stream().anyMatch(x -> x.getId().equals(e.getId()))) throw new IllegalArgumentException("Duplicate employee");
        all.add(e);
        EmployeeDataAccess.saveAll(all);
        notifyObservers(e);
    }

    public void updateEmployee(Employee updated) {
        List<Employee> all = EmployeeDataAccess.loadAll();
        for (int i = 0; i < all.size(); i++) {
            if (all.get(i).getId().equals(updated.getId())) {
                all.set(i, updated);
                EmployeeDataAccess.saveAll(all);
                notifyObservers(updated);
                return;
            }
        }
        throw new IllegalArgumentException("Employee not found");
    }

    public void deleteEmployee(String id) {
        List<Employee> all = EmployeeDataAccess.loadAll();
        all.removeIf(e -> e.getId().equals(id));
        EmployeeDataAccess.saveAll(all);
        notifyObservers(null);
    }
}