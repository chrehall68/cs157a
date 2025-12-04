package org.example.views.components;

public abstract class AbstractCustomListBoxItem {
    public abstract String getLabel();

    public abstract Runnable getHoverAction();

    public abstract Runnable getClickAction();

    public String toString() {
        return getLabel();
    }
}
