package com.github.intellitranslate.ui

import com.github.intellitranslate.service.TranslationResult
import com.google.gson.Gson
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.ui.popup.JBPopupFactory
import com.intellij.openapi.util.Disposer
import com.intellij.ui.jcef.JBCefApp
import com.intellij.ui.jcef.JBCefBrowser
import com.intellij.ui.jcef.JBCefBrowserBase
import com.intellij.ui.jcef.JBCefJSQuery
import java.awt.Dimension
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

object TranslationPopup {

    fun show(editor: Editor, sourceText: String, result: TranslationResult) {
        if (!JBCefApp.isSupported()) {
            showFallbackDialog(result)
            return
        }

        val browser = JBCefBrowser()
        val disposable = Disposer.newDisposable("translationPopup")
        Disposer.register(disposable, browser)

        val closeQuery = JBCefJSQuery.create(browser as JBCefBrowserBase)
        val copyQuery = JBCefJSQuery.create(browser as JBCefBrowserBase)

        val htmlContent = buildHtmlContent(sourceText, result, closeQuery, copyQuery)
        browser.loadHTML(htmlContent)
        browser.component.preferredSize = Dimension(420, 300)

        val popup = JBPopupFactory.getInstance()
            .createComponentPopupBuilder(browser.component, null)
            .setTitle("Translation")
            .setResizable(true)
            .setMovable(true)
            .setFocusable(true)
            .setCancelOnClickOutside(true)
            .setCancelOnOtherWindowOpen(false)
            .setCancelCallback {
                Disposer.dispose(disposable)
                true
            }
            .createPopup()

        closeQuery.addHandler {
            ApplicationManager.getApplication().invokeLater {
                popup.cancel()
            }
            null
        }

        copyQuery.addHandler { text ->
            val clipboard = Toolkit.getDefaultToolkit().systemClipboard
            clipboard.setContents(StringSelection(text), null)
            null
        }

        popup.showInBestPositionFor(editor)
    }

    private fun buildHtmlContent(
        sourceText: String,
        result: TranslationResult,
        closeQuery: JBCefJSQuery,
        copyQuery: JBCefJSQuery
    ): String {
        val cssContent = loadResource("/html/style.css")
        val jsContent = loadResource("/html/script.js")

        val translationJson = Gson().toJson(
            mapOf(
                "query" to sourceText,
                "translation" to result.translation,
                "errorCode" to result.errorCode,
                "errorMessage" to result.errorMessage,
                "isSuccess" to result.isSuccess,
                "langPair" to result.l,
                "speakUrl" to result.speakUrl,
                "tSpeakUrl" to result.tSpeakUrl
            )
        )

        val closeFunctionJs = closeQuery.inject("'close'")
        val copyFunctionJs = copyQuery.inject("text")

        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="UTF-8">
            <style>$cssContent</style>
        </head>
        <body>
            <div id="app"></div>
            <script>
                var TRANSLATION_DATA = $translationJson;
                var CLOSE_POPUP = function() { $closeFunctionJs };
                var COPY_TEXT = function(text) { $copyFunctionJs };
            </script>
            <script>$jsContent</script>
        </body>
        </html>
        """.trimIndent()
    }

    private fun loadResource(path: String): String {
        return TranslationPopup::class.java.getResourceAsStream(path)
            ?.bufferedReader()?.readText() ?: ""
    }

    private fun showFallbackDialog(result: TranslationResult) {
        val text = if (result.isSuccess) {
            result.translation.joinToString("\n")
        } else {
            "Translation error: ${result.errorMessage}"
        }
        com.intellij.openapi.ui.Messages.showInfoMessage(text, "Translation")
    }
}
