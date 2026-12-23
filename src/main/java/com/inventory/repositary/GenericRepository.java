
package com.inventory.repository;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

// GENERICS: T allows this class to work with different object types.
// COLLECTIONS: LinkedHashMap stores objects using unique IDs.

public class GenericRepository<T> {

    private final Map<Integer, T> data = new LinkedHashMap<>();

    // FUNCTION: Extracts ID from the supplied object.
    private final Function<T, Integer> idExtractor;

    public GenericRepository(Function<T, Integer> idExtractor) {
        this.idExtractor = idExtractor;
    }

    // SAVE OBJECT

    public boolean save(T item) {

        int id = idExtractor.apply(item);

        if (data.containsKey(id)) {
            return false;
        }

        data.put(id, item);

        return true;
    }

    // FIND BY ID

    public Optional<T> findById(int id) {

        return Optional.ofNullable(data.get(id));
    }

    // GET ALL OBJECTS

    public Collection<T> findAll() {
        return data.values();
    }

    // DELETE OBJECT

    public boolean deleteById(int id) {

        return data.remove(id) != null;
    }

    // COUNT OBJECTS

    public int count() {
        return data.size();
    }
}
