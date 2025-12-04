package org.example.views;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.gui2.ActionListBox;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;

public class Home extends View {
        private long userId;

        public Home(Window window, WindowBasedTextGUI textGUI, long userId) {
                super(window, textGUI);
                this.userId = userId;
        }

        @Override
        public Component getComponent() {
                ActionListBox actionListBox = new ActionListBox(new TerminalSize(40, 10));
                actionListBox.addItem("View/Edit Your Designs",
                                () -> window.setComponent(new UserDesigns(window, textGUI, userId).getComponent()));
                actionListBox.addItem("Browse Public Designs",
                                () -> window.setComponent(new PublicDesigns(window, textGUI, this).getComponent()));
                actionListBox.addItem("New Design",
                                () -> window.setComponent(
                                                new CreateDesign(window, textGUI, userId, this).getComponent()));
                actionListBox.addItem("Browse Parts",
                                () -> window.setComponent(new PartView(window, textGUI, 0, (__, ___) -> {
                                }, this).getComponent()));
                actionListBox.addItem("Manage Vendors/Parts", () -> window
                                .setComponent(new VendorView(window, textGUI, userId, this).getComponent()));
                actionListBox.addItem("Socials",
                                () -> window.setComponent(
                                                new SocialView(window, textGUI, userId, this).getComponent()));
                actionListBox.addItem("Quit", () -> System.exit(0));
                return actionListBox;
        }
}
