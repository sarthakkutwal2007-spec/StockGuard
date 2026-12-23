
package com.inventory.model;

// MULTI-STORE MANAGEMENT MODEL

public class Store {

    private final int id;
    private final String name;
    private final String location;

    public Store(int id, String name, String location) {

        this.id = id;
        this.name = name;
        this.location = location;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    @Override
    public String toString() {

        return "Store #" + id +
                " | Name=" + name +
                " | Location=" + location;
    }
}
