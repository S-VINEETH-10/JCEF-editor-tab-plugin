package com.jcef;

import com.intellij.openapi.util.NlsSafe;
import com.intellij.openapi.vfs.VirtualFile;
import com.intellij.openapi.vfs.VirtualFileListener;
import com.intellij.openapi.vfs.VirtualFileSystem;
import com.intellij.util.LocalTimeCounter;
import org.jetbrains.annotations.NonNls;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.InputStream;
import java.io.OutputStream;

public class CommonVirtualFile extends VirtualFile {

    private final @NlsSafe String fileName;

    public CommonVirtualFile(String fileName) {
        this.fileName = fileName;
    }

    @Override
    public @NotNull @NlsSafe String getName() {
        return this.fileName;
    }

    private static final class CommonVirtualFileSystem extends VirtualFileSystem {

        @Override
        public @NonNls @NotNull String getProtocol() {
            return "";
        }

        @Override
        public @Nullable VirtualFile findFileByPath(@NotNull @NonNls String path) {
            return null;
        }

        @Override
        public void refresh(boolean asynchronous) {

        }

        @Override
        public @Nullable VirtualFile refreshAndFindFileByPath(@NotNull String path) {
            return null;
        }

        @Override
        public void addVirtualFileListener(@NotNull VirtualFileListener listener) {

        }

        @Override
        public void removeVirtualFileListener(@NotNull VirtualFileListener listener) {

        }

        @Override
        protected void deleteFile(Object requestor, @NotNull VirtualFile vFile) {

        }

        @Override
        protected void moveFile(Object requestor, @NotNull VirtualFile vFile, @NotNull VirtualFile newParent) {

        }

        @Override
        protected void renameFile(Object requestor, @NotNull VirtualFile vFile, @NotNull String newName) {

        }

        @Override
        protected @NotNull VirtualFile createChildFile(Object requestor, @NotNull VirtualFile vDir, @NotNull String fileName) {
            return null;
        }

        @Override
        protected @NotNull VirtualFile createChildDirectory(Object requestor, @NotNull VirtualFile vDir, @NotNull String dirName) {
            return null;
        }

        @Override
        protected @NotNull VirtualFile copyFile(Object requestor, @NotNull VirtualFile virtualFile, @NotNull VirtualFile newParent, @NotNull String copyName) {
            return null;
        }

        @Override
        public boolean isReadOnly() {
            return false;
        }
    }

    private static final CommonVirtualFileSystem virtualFileSystem = new CommonVirtualFileSystem();

    @Override
    public @NotNull VirtualFileSystem getFileSystem() {
        return virtualFileSystem;
    }

    @Override
    public @NonNls @NotNull String getPath() {
        return this.fileName;
    }

    @Override
    public boolean isWritable() {
        return false;
    }

    @Override
    public boolean isDirectory() {
        return false;
    }

    @Override
    public boolean isValid() {
        return true;
    }

    @Override
    public VirtualFile getParent() {
        return null;
    }

    @Override
    public VirtualFile[] getChildren() {
        return new VirtualFile[0];
    }

    @Override
    public @NotNull OutputStream getOutputStream(Object requestor, long newModificationStamp, long newTimeStamp) {
        return null;
    }

    @Override
    public byte @NotNull [] contentsToByteArray() {
        return new byte[0];
    }

    @Override
    public long getTimeStamp() {
        return 0;
    }

    @Override
    public long getLength() {
        return 0;
    }

    @Override
    public void refresh(boolean asynchronous, boolean recursive, @Nullable Runnable postRunnable) {

    }

    @Override
    public @NotNull InputStream getInputStream() {
        return null;
    }

    @Override
    public long getModificationStamp() {
        return LocalTimeCounter.currentTime();
    }


}
