
package com.anirudh.sdk_application

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization

enum class MovieSlateEditField(val dialogTitle: String) {
    COMPANY("Edit Company"),
    CLEANROOM_NAME("Edit Cleanroom Name"),
    INTERVENTION_NAME("Edit Intervention Name"),
    ISOLATOR_GRADE("Edit Isolator Grade"),
    CLEANROOM_GRADE("Edit Cleanroom Grade"),
    OPERATOR_COUNT("Edit Number of Operators"),
    TEST_PERSONNEL_COUNT("Edit Test Personnel"),
    TEST_NUMBER("Edit Test Number"),
    NOTES("Edit Notes"),
    INTERVENTION_ID("Edit Intervention ID"),
    PROTOCOL_NUMBER("Edit Protocol No.")
}

@Stable
class MovieSlateEditorState(context: Context) {

    private val preferences: SharedPreferences =
        context.getSharedPreferences("movieslate_state", Context.MODE_PRIVATE)


    var company by mutableStateOf(preferences.getString("company", "Gufic Bioscience Pvt.Ltd") ?: "Gufic Bioscience Pvt.Ltd")
        private set

    var cleanroomName by mutableStateOf(preferences.getString("cleanroomName", "Vial Filling Line - I") ?: "Vial Filling Line - I")
        private set

    var interventionName by mutableStateOf(preferences.getString("interventionName", "Neutral Buoyancy Test") ?: "Neutral Buoyancy Test")
        private set

    var isolatorGrade by mutableStateOf(preferences.getString("isolatorGrade", "A") ?: "A")
        private set

    var cleanroomGrade by mutableStateOf(preferences.getString("cleanroomGrade", "C") ?: "C")
        private set

    var operatorCount by mutableStateOf(preferences.getString("operatorCount", "1") ?: "1")
        private set

    var testPersonnelCount by mutableStateOf(preferences.getString("testPersonnelCount", "5") ?: "5")
        private set

    var staticDynamic by mutableStateOf(preferences.getString("staticDynamic", "Static") ?: "Static")
        private set

    var testNumber by mutableStateOf(preferences.getString("testNumber", "2") ?: "2")
        private set

    // One combined editable Notes field.
    var notes by mutableStateOf(
        preferences.getString("notes", "No retest required\nLot No. GB-2026-1022")
            ?: "No retest required\nLot No. GB-2026-1022"
    )
        private set

    var interventionId by mutableStateOf(preferences.getString("interventionId", "Tap to edit") ?: "Tap to edit")
        private set

    var protocolNumber by mutableStateOf(preferences.getString("protocolNumber", "Tap to edit") ?: "Tap to edit")
        private set

    var activeField by mutableStateOf<MovieSlateEditField?>(null)
        private set

    var draft by mutableStateOf("")

    fun beginEdit(field: MovieSlateEditField) {
        activeField = field

        draft = when (field) {
            MovieSlateEditField.COMPANY ->
                company

            MovieSlateEditField.CLEANROOM_NAME ->
                cleanroomName

            MovieSlateEditField.INTERVENTION_NAME ->
                interventionName

            MovieSlateEditField.ISOLATOR_GRADE ->
                isolatorGrade

            MovieSlateEditField.CLEANROOM_GRADE ->
                cleanroomGrade

            MovieSlateEditField.OPERATOR_COUNT ->
                operatorCount

            MovieSlateEditField.TEST_PERSONNEL_COUNT ->
                testPersonnelCount

            MovieSlateEditField.TEST_NUMBER ->
                testNumber

            MovieSlateEditField.NOTES ->
                notes

            MovieSlateEditField.INTERVENTION_ID ->
                if (interventionId == "Tap to edit") {
                    ""
                } else {
                    interventionId
                }

            MovieSlateEditField.PROTOCOL_NUMBER ->
                if (protocolNumber == "Tap to edit") {
                    ""
                } else {
                    protocolNumber
                }
        }
    }

    fun updateDraft(value: String) {
        draft = value
    }

    // Avoids the JVM setter-name clash.
    fun updateStaticDynamic(value: String) {
        staticDynamic = value
        preferences.edit().putString("staticDynamic", value).apply()
    }

    private fun persistFields() {
        preferences.edit()
            .putString("company", company)
            .putString("cleanroomName", cleanroomName)
            .putString("interventionName", interventionName)
            .putString("isolatorGrade", isolatorGrade)
            .putString("cleanroomGrade", cleanroomGrade)
            .putString("operatorCount", operatorCount)
            .putString("testPersonnelCount", testPersonnelCount)
            .putString("staticDynamic", staticDynamic)
            .putString("testNumber", testNumber)
            .putString("notes", notes)
            .putString("interventionId", interventionId)
            .putString("protocolNumber", protocolNumber)
            .apply()
    }

    fun save() {
        val value = draft.trim()

        when (activeField) {
            MovieSlateEditField.COMPANY ->
                company = value.ifEmpty { company }

            MovieSlateEditField.CLEANROOM_NAME ->
                cleanroomName = value.ifEmpty { cleanroomName }

            MovieSlateEditField.INTERVENTION_NAME ->
                interventionName = value.ifEmpty { interventionName }

            MovieSlateEditField.ISOLATOR_GRADE ->
                isolatorGrade = value.ifEmpty { isolatorGrade }

            MovieSlateEditField.CLEANROOM_GRADE ->
                cleanroomGrade = value.ifEmpty { cleanroomGrade }

            MovieSlateEditField.OPERATOR_COUNT ->
                operatorCount = value.ifEmpty { operatorCount }

            MovieSlateEditField.TEST_PERSONNEL_COUNT ->
                testPersonnelCount = value.ifEmpty { testPersonnelCount }

            MovieSlateEditField.TEST_NUMBER ->
                testNumber = value.ifEmpty { testNumber }

            MovieSlateEditField.NOTES ->
                notes = value.ifEmpty { notes }

            MovieSlateEditField.INTERVENTION_ID ->
                interventionId = value.ifEmpty { "Tap to edit" }

            MovieSlateEditField.PROTOCOL_NUMBER ->
                protocolNumber = value.ifEmpty { "Tap to edit" }

            null -> Unit
        }

        persistFields()
        activeField = null
    }

    fun cancel() {
        activeField = null
    }
}

@Composable
fun rememberMovieSlateEditorState(): MovieSlateEditorState {
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    return remember(context) { MovieSlateEditorState(context) }
}

@Composable
fun MovieSlateEditDialog(state: MovieSlateEditorState) {
    val field = state.activeField ?: return

    val isNotes = field == MovieSlateEditField.NOTES

    AlertDialog(
        onDismissRequest = state::cancel,

        title = {
            Text(
                text = field.dialogTitle,
                fontWeight = FontWeight.Bold
            )
        },

        text = {
            Column(Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = state.draft,
                    onValueChange = state::updateDraft,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = !isNotes,
                    minLines = if (isNotes) 4 else 1,
                    maxLines = if (isNotes) 8 else 1,
                    keyboardOptions = KeyboardOptions(
                        capitalization = if (isNotes) {
                            KeyboardCapitalization.Sentences
                        } else {
                            KeyboardCapitalization.None
                        }
                    ),
                    label = {
                        Text(field.dialogTitle.removePrefix("Edit "))
                    }
                )
            }
        },

        confirmButton = {
            TextButton(onClick = state::save) {
                Text("Save")
            }
        },

        dismissButton = {
            TextButton(onClick = state::cancel) {
                Text("Cancel")
            }
        }
    )
}
