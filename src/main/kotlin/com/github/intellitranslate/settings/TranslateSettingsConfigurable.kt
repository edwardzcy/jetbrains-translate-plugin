package com.github.intellitranslate.settings

import com.intellij.openapi.options.Configurable
import com.intellij.openapi.ui.DialogPanel
import com.intellij.ui.dsl.builder.bindText
import com.intellij.ui.dsl.builder.panel
import javax.swing.JComponent

class TranslateSettingsConfigurable : Configurable {

    private var appKeyField: String = ""
    private var appSecretField: String = ""
    private var myPanel: DialogPanel? = null

    override fun getDisplayName(): String = "Intelligent Translation"

    override fun createComponent(): JComponent {
        val settings = TranslateSettings.instance
        appKeyField = settings.appKey
        appSecretField = settings.appSecret

        val panel = panel {
            group("Youdao API Configuration") {
                row("应用ID:") {
                    textField()
                        .bindText(::appKeyField)
                        .comment("有道智云应用ID (AppKey)")
                }
                row("应用密钥:") {
                    passwordField()
                        .bindText(::appSecretField)
                        .comment("有道智云应用密钥 (AppSecret)")
                }
            }
            group("Usage") {
                row {
                    label("Select text in the editor, then press Ctrl+Shift+T or right-click > Translate Selection")
                }
            }
        }
        myPanel = panel
        return panel
    }

    override fun isModified(): Boolean {
        return myPanel?.isModified() ?: false
    }

    override fun apply() {
        myPanel?.apply()
        val settings = TranslateSettings.instance
        settings.loadState(TranslateSettings.State(appKeyField, appSecretField))
    }

    override fun reset() {
        val settings = TranslateSettings.instance
        appKeyField = settings.appKey
        appSecretField = settings.appSecret
        myPanel?.reset()
    }
}
