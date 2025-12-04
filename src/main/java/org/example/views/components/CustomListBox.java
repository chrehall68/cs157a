
package org.example.views.components;

import com.googlecode.lanterna.TerminalPosition;
import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.AbstractListBox;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.input.MouseAction;
import com.googlecode.lanterna.input.MouseActionType;

public class CustomListBox extends AbstractListBox<AbstractCustomListBoxItem, CustomListBox> {

    /**
     * Default constructor, creates an {@code CustomListBox} with no pre-defined
     * size that will request to be big enough
     * to display all items
     */
    public CustomListBox() {
        this(null);
    }

    /**
     * Creates a new {@code CustomListBox} with a pre-set size. If the items don't
     * fit in within this size, scrollbars
     * will be used to accommodate. Calling {@code new CustomListBox(null)} has the
     * same effect as calling
     * {@code new CustomListBox()}.
     * 
     * @param preferredSize Preferred size of this {@link CustomListBox}
     */
    public CustomListBox(TerminalSize preferredSize) {
        super(preferredSize);
    }

    /**
     * {@inheritDoc}
     *
     * The label of the item in the list box will be the result of calling
     * {@code .toString()} on the runnable, which
     * might not be what you want to have unless you explicitly declare it. Consider
     * using
     * {@code addItem(String label, Runnable action} instead, if you want to just
     * set the label easily without having
     * to override {@code .toString()}.
     *
     * @param object Runnable to execute when the action was selected and fired in
     *               the list
     * @return Itself
     */
    @Override
    public CustomListBox addItem(AbstractCustomListBoxItem object) {
        return super.addItem(object);
    }

    /**
     * Adds a new item to the list, which is displayed in the list using a supplied
     * label.
     * 
     * @param label  Label to use in the list for the new item
     * @param action Runnable to invoke when this action is selected and then
     *               triggered
     * @return Itself
     */
    public CustomListBox addItem(final String label, final Runnable hoverAction, final Runnable clickAction) {
        return addItem(new CustomListBoxItem(label, hoverAction, clickAction));
    }

    @Override
    public TerminalPosition getCursorLocation() {
        return null;
    }

    @Override
    public Result handleKeyStroke(KeyStroke keyStroke) {
        if (isKeyboardActivationStroke(keyStroke)) {
            runSelectedItem();
            return Result.HANDLED;
        } else if (keyStroke.getKeyType() == KeyType.MouseEvent) {
            MouseAction mouseAction = (MouseAction) keyStroke;
            MouseActionType actionType = mouseAction.getActionType();

            if (isMouseMove(keyStroke)
                    || actionType == MouseActionType.CLICK_RELEASE
                    || actionType == MouseActionType.SCROLL_UP
                    || actionType == MouseActionType.SCROLL_DOWN) {
                return super.handleKeyStroke(keyStroke);
            }

            // includes mouse drag
            int existingIndex = getSelectedIndex();
            int newIndex = getIndexByMouseAction(mouseAction);
            if (existingIndex != newIndex || !isFocused() || actionType == MouseActionType.CLICK_DOWN) {
                // the index has changed, or the focus needs to be obtained, or the user is
                // clicking on the current selection to perform the action again
                Result result = super.handleKeyStroke(keyStroke);
                runSelectedItem();
                return result;
            }
            return Result.HANDLED;
        } else {
            Result result = super.handleKeyStroke(keyStroke);
            hoverSelectedItem();
            return result;
        }
    }

    public void runSelectedItem() {
        Object selectedItem = getSelectedItem();
        if (selectedItem != null) {
            ((AbstractCustomListBoxItem) selectedItem).getClickAction().run();
        }
    }

    public void hoverSelectedItem() {
        Object selectedItem = getSelectedItem();
        if (selectedItem != null) {
            ((AbstractCustomListBoxItem) selectedItem).getHoverAction().run();
        }
    }

}