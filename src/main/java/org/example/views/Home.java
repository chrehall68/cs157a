package org.example.views;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.ActionListBox;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;

public class Home extends View {
    public Home(Window window, WindowBasedTextGUI textGUI) {
        super(window, textGUI);
    }

    @Override
    public Component getComponent() {
        ActionListBox actionListBox = new ActionListBox(new TerminalSize(40, 10));
        actionListBox.addItem("View/Edit Your Designs",
                () -> window.setComponent(new UserDesigns(window, textGUI, 1).getComponent()));
        actionListBox.addItem("Browse Public Designs",
                () -> window.setComponent(new PublicDesigns(window, textGUI).getComponent()));
        actionListBox.addItem("Browse Parts",
                () -> window.setComponent(new PartView(window, textGUI, 0).getComponent()));
        // TODO - display specs
        actionListBox.addItem("Socials", () -> MessageDialog.showMessageDialog(textGUI, "TODO", "yes"));
        actionListBox.addItem("Quit", () -> System.exit(0));
        return actionListBox;
    }
}
