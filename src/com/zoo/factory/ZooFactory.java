// ============================================================
// PATTERN: Abstract Factory (provider)
// ============================================================
package com.zoo.factory;

import com.zoo.factory.abstractfactory.DefaultZooFactory;
import com.zoo.factory.abstractfactory.ZooAbstractFactory;

public class ZooFactory {
    private static ZooAbstractFactory factory = DefaultZooFactory.getInstance();

    private ZooFactory() {}

    public static ZooAbstractFactory getInstance() {
        return factory;
    }

    public static void setFactory(ZooAbstractFactory f) {
        factory = f;
    }
}