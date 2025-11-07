package com.jcef;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorState;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.util.Disposer;
import com.intellij.openapi.util.Key;
import com.intellij.openapi.vfs.VirtualFile;
import org.jetbrains.annotations.Nls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeListener;


public class CommonEditor implements FileEditor {

    private final JComponent component;
    private final VirtualFile file;

    public CommonEditor(Project project, VirtualFile file) {
        this.file = file;
        component = new JPanel(new BorderLayout(), false);
    }

    public void refreshContent(Project project, AnActionEvent event) {
        try {
            component.removeAll();
            if (file.getName().equals("JCEF" + " " + project.getName())) {
                JCEFWebView webView = new JCEFWebView(project);
                component.add(webView.getContent(), BorderLayout.CENTER);
            }
            component.revalidate();
            component.repaint();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    component,
                    "Error loading JCEF browser: " + e.getMessage(),
                    "Browser Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    @Override
    public @NotNull JComponent getComponent() {
        return component;
    }

    @Override
    public @Nullable JComponent getPreferredFocusedComponent() {
        return component;
    }

    @Override
    public @Nls(capitalization = Nls.Capitalization.Title) @NotNull String getName() {
        return "JCEF Browser";
    }

    @Override
    public void setState(@NotNull FileEditorState state) {
    }

    @Override
    public VirtualFile getFile() {
        return file;
    }

    @Override
    public boolean isModified() {
        return false;
    }

    @Override
    public boolean isValid() {
        return file.isValid();
    }

    @Override
    public void addPropertyChangeListener(@NotNull PropertyChangeListener listener) {
    }

    @Override
    public void removePropertyChangeListener(@NotNull PropertyChangeListener listener) {
    }

    @Override
    public void dispose() {
        Disposer.dispose(this);
    }

    @Override
    public <T> @Nullable T getUserData(@NotNull Key<T> key) {
        return null;
    }

    @Override
    public <T> void putUserData(@NotNull Key<T> key, @Nullable T value) {
    }
}
