package lms.service;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public class Repository<T> {

    private final Map<String, T> data = new LinkedHashMap<>();
    private final Function<T, String> idOf;

    public Repository(Function<T, String> idOf) {
        if (idOf == null) {
            throw new IllegalArgumentException("ID function cannot be null");
        }
        this.idOf = idOf;
    }

    public void add(T object) {
        if (object == null) {
            throw new IllegalArgumentException("Cannot add a null object");
        }

        String id = idOf.apply(object);

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Object ID cannot be empty");
        }

        if (data.containsKey(id)) {
            throw new IllegalArgumentException(
                    "An object with ID '" + id + "' already exists"
            );
        }

        data.put(id, object);
    }

    public Optional<T> findById(String id) {
        return Optional.ofNullable(data.get(id));
    }

    public boolean exists(String id) {
        return data.containsKey(id);
    }

    public List<T> findAll() {
        return new ArrayList<>(data.values());
    }

    public List<T> search(Predicate<T> condition) {
        if (condition == null) {
            throw new IllegalArgumentException(
                    "Search condition cannot be null"
            );
        }

        return data.values().stream()
                .filter(condition)
                .collect(
                        ArrayList::new,
                        ArrayList::add,
                        ArrayList::addAll
                );
    }

    public int size() {
        return data.size();
    }
}