package repository;

import java.util.List;
import java.util.stream.Stream;

public class Page<E> {
    private List<E> elements;
    private int totalElementCount;

    public Page(List<E> elements, int totalElementCount) {
        this.elements = elements;
        this.totalElementCount = totalElementCount;
    }

    public List<E> getElements() {
        return elements;
    }

    public int getTotalElementCount() {
        return totalElementCount;
    }

    public Stream<E> stream() {
        return elements.stream();
    }
}