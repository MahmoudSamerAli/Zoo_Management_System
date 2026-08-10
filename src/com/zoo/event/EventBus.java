package com.zoo.event;
import java.util.*;
public class EventBus {
    private static EventBus instance;
    private Map<Class<? extends Event>, List<EventListener>> listeners = new HashMap<>();

    private EventBus() {}
    public static EventBus getInstance() { if (instance == null) instance = new EventBus(); return instance; }

    public void subscribe(Class<? extends Event> eventType, EventListener listener) {
        listeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(listener);
    }

    public void publish(Event event) {
        List<EventListener> list = listeners.get(event.getClass());
        if (list != null) {
            for (EventListener l : new ArrayList<>(list)) l.onEvent(event);
        }
    }
}