package org.example.model.parts;

// since designs can have multiple of the same part
public class PartInfo<T> {
    private T part;
    private int quantity;

    public PartInfo(T part, int quantity) {
        this.part = part;
        this.quantity = quantity;
    }

    public T getPart() {
        return part;
    }

    public int getQuantity() {
        return quantity;
    }
}
