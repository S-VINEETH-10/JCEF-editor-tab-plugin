package com.jcef;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.fileChooser.FileChooser;
import com.intellij.openapi.fileChooser.FileChooserDescriptor;
import com.intellij.openapi.project.Project;
import com.intellij.openapi.ui.Messages;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.jcef.JBCefBrowser;
import com.intellij.ui.jcef.JBCefClient;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.handler.CefLoadHandler;
import org.cef.handler.CefLoadHandlerAdapter;
import org.intellij.images.editor.impl.jcef.CefLocalRequestHandler;
import org.intellij.images.editor.impl.jcef.CefStreamResourceHandler;
import org.json.JSONObject;

import javax.swing.*;
import java.net.URL;
import java.util.HashMap;
import java.util.Objects;

import static com.intellij.openapi.fileChooser.FileChooserDescriptorFactory.singleFile;

public class JCEFWebView {
    private final JBCefBrowser browser;

    private Project rootProject;

    public JCEFWebView(Project project) {
        this.browser = new JBCefBrowser();
        JBCefClient client = browser.getJBCefClient();
        initializeWebView(project);
        setInitialWebview();
        CefLoadHandler handleUploadClick = new HandleUploadClick("handleUploadClick");
        ApplicationManager.getApplication().invokeLater(() -> client.addLoadHandler(handleUploadClick, browser.getCefBrowser()));
    }

    public JComponent getContent() {
        return browser.getComponent();
    }

    protected void initializeWebView(Project project) {
        rootProject = project;
        CefLocalRequestHandler requestHandler = new CefLocalRequestHandler("http", "localhost");
        JBCefClient client = browser.getJBCefClient();
        client.addRequestHandler(requestHandler, browser.getCefBrowser());
        String relativePath = "web/build_jcef/";
        String htmlFile = "index.html";
        String url = "http://localhost/" + htmlFile;

        String resourcePath = relativePath + htmlFile;
        URL resource = getClass().getClassLoader().getResource(resourcePath);
        if (resource == null) {
            return;
        }

        addResource(requestHandler, "/" + htmlFile, "text/html", relativePath + htmlFile);
        addResource(requestHandler, "/assets/index.js", "text/javascript", relativePath + "assets/index.js");
        addResource(requestHandler, "/assets/index.css", "text/css", relativePath + "assets/index.css");
        browser.loadURL(url);

        client.addLoadHandler(new CefLoadHandlerAdapter() {
            @Override
            public void onLoadEnd(CefBrowser browser, CefFrame frame, int httpStatusCode) {
                super.onLoadEnd(browser, frame, httpStatusCode);
                browser.executeJavaScript("const customEvent = new Event('message');", browser.getURL(), 0);
            }
        }, browser.getCefBrowser());
    }

    private void addResource(CefLocalRequestHandler requestHandler, String path, String mimeType, String resourcePath) {
        requestHandler.addResource(path, () ->
                new CefStreamResourceHandler(
                        Objects.requireNonNull(getClass().getClassLoader().getResourceAsStream(resourcePath)),
                        mimeType,
                        Disposer.newDisposable(),
                        new HashMap<>()
                )
        );
    }

    protected void setInitialWebview() {
        browser.getJBCefClient().addLoadHandler(new CefLoadHandlerAdapter() {
            @Override
            public void onLoadEnd(CefBrowser browser, CefFrame frame, int httpStatusCode) {
                super.onLoadEnd(browser, frame, httpStatusCode);
                sendDisplayHomePage();
            }
        }, browser.getCefBrowser());
    }

    protected void sendDisplayHomePage() {
        JSONObject message = new JSONObject();
        message.put("type", "import");
        message.put("projectname", "JCEF");
        sendBrowserEvent(browser.getCefBrowser(), message.toString());
    }

    private class HandleUploadClick extends CommonLoadHandler {

        public HandleUploadClick(String eventName) {
            super(eventName, browser);
            handlerManager.addHandler((message) -> {
                Listener listener = new Listener() {
                    @Override
                    public void done(Object output) {
                        ApplicationManager.getApplication().invokeLater(() -> {
                            FileChooserDescriptor descriptor = singleFile()
                                    .withTitle("Select File");
                            FileChooser.chooseFiles(descriptor, rootProject, null, selectedFile -> {
                                selectedFile.getFirst().getPath();
                                ApplicationManager.getApplication().invokeLater(() -> Messages.showMessageDialog(rootProject, "Invalid file", "File Selector", Messages.getErrorIcon()));
                            });
                            sendDisplayHomePage();
                        });
                    }
                };
                sendDisplayLoader();
                getListener(listener);
                return null;
            });
        }
    }

    private void sendDisplayLoader() {
        JSONObject message = new JSONObject();
        message.put("type", "import_next");
        message.put("projectname", "File Selecting...");
        sendBrowserEvent(browser.getCefBrowser(), message.toString());
    }

    protected void sendBrowserEvent(CefBrowser browser, String message) {
        String jsCode = String.format("""
                customEvent.data = '%s';
                window.dispatchEvent(customEvent);
                """, message);
        browser.executeJavaScript(jsCode, browser.getURL(), 0);
    }

    protected void getListener(Listener listener) {
        listener.done(null);
    }
}

