package com.jcef;

import com.intellij.openapi.actionSystem.AnActionEvent;
import com.intellij.openapi.fileEditor.FileEditor;
import com.intellij.openapi.fileEditor.FileEditorManager;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.vfs.VirtualFile;

import java.util.Arrays;

public class CommonUtils {

    public static void openEditor(AnActionEvent event, String editorName) {
        Project project = event.getProject();
        if (project != null) {
            String editorTabName = editorName + " " + project.getName();
            VirtualFile virtualFile = new CommonVirtualFile(editorTabName);
            FileEditorManager fileEditorManager = FileEditorManager.getInstance(project);
            FileEditor[] editors = fileEditorManager.openFile(virtualFile, true);
            Arrays.stream(editors).forEach(editor -> {
                if (editor instanceof CommonEditor) {
                    ((CommonEditor) editor).refreshContent(project, event);
                }
            });
        }
    }
}
