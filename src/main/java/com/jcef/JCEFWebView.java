package com.jcef;

import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.editor.colors.EditorColorsListener;
import com.intellij.openapi.editor.colors.EditorColorsManager;
import com.intellij.openapi.editor.colors.EditorColorsScheme;
import com.intellij.openapi.util.Disposer;
import com.intellij.ui.jcef.JBCefBrowser;
import com.intellij.ui.jcef.JBCefClient;
import com.intellij.util.messages.MessageBusConnection;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.handler.CefLoadHandlerAdapter;
import org.cef.network.CefRequest;
import org.intellij.images.editor.impl.jcef.CefLocalRequestHandler;
import org.intellij.images.editor.impl.jcef.CefStreamResourceHandler;
import org.json.JSONObject;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.HashMap;
import java.util.Objects;

public class JCEFWebView {
    private final JBCefBrowser browser;

    public JCEFWebView() {
        this.browser = new JBCefBrowser();
        initializeWebView();
        setInitialWebview();
        registerThemeChangeListener();
    }

    public JComponent getContent() {
        return browser.getComponent();
    }

    protected void initializeWebView() {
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
            public void onLoadStart(CefBrowser browser, CefFrame frame, CefRequest.TransitionType transitionType) {
                super.onLoadStart(browser, frame, transitionType);
                applyThemeToBrowser(browser);
            }
            @Override
            public void onLoadError(CefBrowser browser, CefFrame frame, ErrorCode errorCode, String errorText, String failedUrl) {
                super.onLoadError(browser, frame, errorCode, errorText, failedUrl);
            }
        }, browser.getCefBrowser());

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

    private void applyThemeToBrowser(CefBrowser browser) {
        Color bg = EditorColorsManager.getInstance().getGlobalScheme().getDefaultBackground();
        boolean isDark = (bg.getRed() + bg.getGreen() + bg.getBlue()) / 3 < 128;
        
        String theme = isDark ? "g90" : "white";
        String bgHex = String.format("#%02x%02x%02x", bg.getRed(), bg.getGreen(), bg.getBlue());
        String bgColor = isDark ? "#333" : "#fff";

        String js = String.format(
            "(function(){" +
            "document.documentElement.setAttribute('data-carbon-theme','%s');" +
            "document.body.style.setProperty('--custom-background','%s','important');" +
            "var el=document.getElementById('themeCSSVars');" +
            "if(el)el.textContent=':root{--background-color:%s;}';" +
            "})();",
            theme, bgHex, bgColor
        );
        
        browser.executeJavaScript(js, browser.getURL(), 0);
    }

    protected void registerThemeChangeListener() {
        MessageBusConnection connection = ApplicationManager.getApplication().getMessageBus().connect();
        connection.subscribe(EditorColorsManager.TOPIC, (EditorColorsListener) scheme -> SwingUtilities.invokeLater(() -> applyThemeToBrowser(browser.getCefBrowser())));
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

    protected void sendBrowserEvent(CefBrowser browser, String message) {
        String jsCode = String.format("""
                customEvent.data = '%s';
                window.dispatchEvent(customEvent);
                """, message);
        browser.executeJavaScript(jsCode, browser.getURL(), 0);
    }

}

