package com.github.intellitranslate.settings

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage

@State(
    name = "com.github.intellitranslate.settings.TranslateSettings",
    storages = [Storage("IntelligentTranslation.xml")]
)
class TranslateSettings : PersistentStateComponent<TranslateSettings.State> {

    data class State(
        var appKey: String = "",
        var appSecret: String = ""
    )

    private var myState = State()

    val appKey: String get() = myState.appKey
    val appSecret: String get() = myState.appSecret

    override fun getState(): State = myState

    override fun loadState(state: State) {
        myState = state
    }

    companion object {
        val instance: TranslateSettings
            get() = ApplicationManager.getApplication().getService(TranslateSettings::class.java)
    }
}
