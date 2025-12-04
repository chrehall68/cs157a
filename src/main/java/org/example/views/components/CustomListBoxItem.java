package org.example.views.components;

public class CustomListBoxItem extends AbstractCustomListBoxItem {
    private String label;
    private Runnable hoverAction;
    private Runnable clickAction;

    public CustomListBoxItem(String label, Runnable hoverAction, Runnable clickAction) {
        this.label = label;
        this.hoverAction = hoverAction;
        this.clickAction = clickAction;
    }

    public Runnable getClickAction() {
        return clickAction;
    }

    public Runnable getHoverAction() {
        return hoverAction;
    }

    public String getLabel() {
        return label;
    }
}
