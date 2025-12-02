package org.example.views;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.example.Db;
import org.example.dao.DesignDao;

import com.googlecode.lanterna.gui2.Button;
import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.Direction;
import com.googlecode.lanterna.gui2.Label;
import com.googlecode.lanterna.gui2.LinearLayout;
import com.googlecode.lanterna.gui2.Panel;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;
import com.googlecode.lanterna.gui2.dialogs.MessageDialog;

public class PublicDesigns extends View {
    private int page;
    private final int numPerPage = 10;

    public PublicDesigns(Window window, WindowBasedTextGUI textGUI, int page) {
        super(window, textGUI);
        this.page = page;
    }

    @Override
    public Component getComponent() {
        // just list all public designs from AnonymizedDesign
        // but page the results
        Panel result = new Panel();
        result.setLayoutManager(new LinearLayout(Direction.VERTICAL));
        result.addComponent(new Label("Public Designs"));

        // TODO - maybe change to be ActionListBox instead
        try {
            // get count
            Connection c = Db.get();
            PreparedStatement s = c.prepareStatement("SELECT COUNT(*) FROM AnonymizedDesign");
            ResultSet countRs = s.executeQuery();
            countRs.next();
            int count = countRs.getInt(1);
            countRs.close();
            s.close();

            s = c.prepareStatement("SELECT * FROM AnonymizedDesign LIMIT 10 OFFSET ?");
            s.setInt(1, page * 10);
            ResultSet rs = s.executeQuery();
            while (rs.next()) {
                int designId = rs.getInt(1);
                result.addComponent(new Button(rs.getString(2), () -> {
                    try {
                        window.setComponent(
                                new PartView(window, textGUI, new DesignDao().getParts(designId), result)
                                        .getComponent());
                    } catch (Exception e) {
                        String errorMessaage = e.getMessage();
                        for (StackTraceElement stackTraceElement : e.getStackTrace()) {
                            errorMessaage += "\n" + stackTraceElement;
                        }
                        MessageDialog.showMessageDialog(textGUI, "Error", errorMessaage);
                    }
                }));
            }
            rs.close();
            s.close();
            c.close();

            // and add "next" and "previous" buttons
            if (page != 0) {
                result.addComponent(new Button("Previous", () -> {
                    window.setComponent(new PublicDesigns(window, textGUI, page - 1).getComponent());
                }));
            }
            if ((page + 1) * numPerPage < count) {
                result.addComponent(new Button("Next", () -> {
                    window.setComponent(new PublicDesigns(window, textGUI, page + 1).getComponent());
                }));
            }
        } catch (Exception e) {
            MessageDialog.showMessageDialog(textGUI, "Error", e.getMessage() + "\n" + e.getStackTrace());
            // and redirect back
            window.setComponent(new Home(window, textGUI).getComponent());
        }

        result.addComponent(new Button("Back", () -> window.setComponent(new Home(window, textGUI).getComponent())));

        return result;
    }
}
