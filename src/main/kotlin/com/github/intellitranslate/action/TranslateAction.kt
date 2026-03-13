package com.github.intellitranslate.action

import com.github.intellitranslate.service.YoudaoTranslateService
import com.github.intellitranslate.ui.TranslationPopup
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.ApplicationManager

class TranslateAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.EDT

    override fun actionPerformed(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val selectedText = editor.selectionModel.selectedText
        if (selectedText.isNullOrBlank()) return

        ApplicationManager.getApplication().executeOnPooledThread {
            val result = YoudaoTranslateService().translate(selectedText)
            ApplicationManager.getApplication().invokeLater {
                TranslationPopup.show(editor, selectedText, result)
            }
        }
    }

    override fun update(e: AnActionEvent) {
        val editor = e.getData(CommonDataKeys.EDITOR)
        e.presentation.isEnabledAndVisible = editor?.selectionModel?.hasSelection() == true
    }
}
