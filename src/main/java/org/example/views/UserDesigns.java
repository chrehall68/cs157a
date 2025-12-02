package org.example.views;

import java.util.List;

import org.example.dao.DesignDao;
import org.example.model.Design;

import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;

// displays a list of the user's designs
public class UserDesigns extends View {
    private final int userId;

    public UserDesigns(Window window, WindowBasedTextGUI textGUI, int userId) {
        super(window, textGUI);
        this.userId = userId;
    }

    public Component getComponent() {
        try {
            Panel result = new Panel();
            List<Design> designs = new DesignDao().getUserDesigns(userId);
            for (Design design : designs) {
                result.addComponent(new Button(design.nickname(), () -> {
                    try {
                        window.setComponent(
                                new PartView(window, textGUI, new DesignDao().getParts(design.designId()), result)
                                        .getComponent());
                    } catch (Exception e) {
                        MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
                    }
                }));
            }
            result.addComponent(
                    new Button("Back", () -> window.setComponent(new Home(window, textGUI).getComponent())));

            return result;
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage());
            // and redirect back
            window.setComponent(new Home(window, textGUI).getComponent());
        }
        return null;
    }
}
