package com.zoo.persistence;

public interface DatabaseStrategy {
    void connect() throws Exception;
    void disconnect();
    boolean isAvailable();
}