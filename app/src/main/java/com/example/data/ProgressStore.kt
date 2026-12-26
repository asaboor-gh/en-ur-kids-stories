package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.qaidaDataStore: DataStore<Preferences> by preferencesDataStore(name = "urdu_qaida_progress")

data class QaidaProgress(
    val readStories: Set<String> = emptySet(),
    val taggedVocabIds: Set<String> = emptySet(),
    val quizStars: Int = 0,
    val soundEnabled: Boolean = true,
    val showAerab: Boolean = true
) {
    val totalStars: Int
        get() = readStories.size + quizStars
}

class ProgressStore(private val context: Context) {

    private object Keys {
        val READ_STORIES = stringSetPreferencesKey("read_stories")
        val TAGGED_VOCAB_IDS = stringSetPreferencesKey("tagged_vocab_ids")
        val QUIZ_STARS = intPreferencesKey("quiz_stars")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val SHOW_AERAB = booleanPreferencesKey("show_aerab")
    }

    val progressFlow: Flow<QaidaProgress> = context.qaidaDataStore.data.map { prefs ->
        QaidaProgress(
            readStories = prefs[Keys.READ_STORIES] ?: emptySet(),
            taggedVocabIds = prefs[Keys.TAGGED_VOCAB_IDS] ?: emptySet(),
            quizStars = prefs[Keys.QUIZ_STARS] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            showAerab = prefs[Keys.SHOW_AERAB] ?: true
        )
    }

    suspend fun markStoryRead(storyId: String) {
        context.qaidaDataStore.edit { prefs ->
            val current = prefs[Keys.READ_STORIES] ?: emptySet()
            prefs[Keys.READ_STORIES] = current + storyId
        }
    }

    suspend fun toggleTaggedVocab(vocabKey: String): Boolean {
        var nowTagged = false
        context.qaidaDataStore.edit { prefs ->
            val current = prefs[Keys.TAGGED_VOCAB_IDS] ?: emptySet()
            if (vocabKey in current) {
                prefs[Keys.TAGGED_VOCAB_IDS] = current - vocabKey
                nowTagged = false
            } else {
                prefs[Keys.TAGGED_VOCAB_IDS] = current + vocabKey
                nowTagged = true
            }
        }
        return nowTagged
    }

    suspend fun addQuizStar(count: Int = 1) {
        context.qaidaDataStore.edit { prefs ->
            val current = prefs[Keys.QUIZ_STARS] ?: 0
            prefs[Keys.QUIZ_STARS] = current + count
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.qaidaDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setShowAerab(enabled: Boolean) {
        context.qaidaDataStore.edit { prefs ->
            prefs[Keys.SHOW_AERAB] = enabled
        }
    }
}
