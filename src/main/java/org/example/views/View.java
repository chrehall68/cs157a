package org.example.views;

import com.googlecode.lanterna.gui2.Component;
import com.googlecode.lanterna.gui2.TextGUI;
import com.googlecode.lanterna.gui2.Window;
import com.googlecode.lanterna.gui2.WindowBasedTextGUI;

// all views will implement View
// technically, it isn't needed, but it's nice to have this standardized
public abstract class View {
    protected  Window window;
    protected  WindowBasedTextGUI textGUI;
    public View(Window window, WindowBasedTextGUI textGUI){
        this.window = window;
        this.textGUI = textGUI;
    }

    public abstract Component getComponent();
}
