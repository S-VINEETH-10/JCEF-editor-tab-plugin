package com.jcef;

import com.intellij.ui.jcef.JBCefBrowser;
import com.intellij.ui.jcef.JBCefBrowserBase;
import com.intellij.ui.jcef.JBCefJSQuery;
import org.cef.browser.CefBrowser;
import org.cef.browser.CefFrame;
import org.cef.handler.CefLoadHandlerAdapter;

public class CommonLoadHandler extends CefLoadHandlerAdapter {

    private final String eventName;
    protected final JBCefJSQuery handlerManager;

    public CommonLoadHandler(String eventName, JBCefBrowser browser) {
        this.eventName = eventName;
        handlerManager = JBCefJSQuery.create((JBCefBrowserBase) browser);
    }

    @Override
    public void onLoadEnd(CefBrowser browser, CefFrame frame, int httpStatusCode) {
        executeJavaScript(browser, eventName, handlerManager);
    }

    private void executeJavaScript(CefBrowser browser, String eventName, JBCefJSQuery handler) {
        browser.executeJavaScript(
                eventName + " = function(message) {" +
                        handler.inject("message") +
                        "};",
                browser.getURL(), 0
        );
    }
}
