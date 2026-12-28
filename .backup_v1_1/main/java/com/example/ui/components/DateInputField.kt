package com.example.ui.components

import android.app.DatePickerDialog
import android.content.Context
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.DateUtils
import java.util.Calendar
import java.util.Locale

fun showNativeDatePicker(
    context: Context,
    initialDateText: String,
    onPicked: (String) -> Unit
) {
    val cal = Calendar.getInstance()
    DateUtils.parseToMillis(initialDateText)?.let { millis ->
        cal.timeInMillis = millis
    }
    DatePickerDialog(
        context,
        { _, year, month, dayOfMonth ->
            val formatted = String.format(Locale.ENGLISH, "%02d/%02d/%04d", dayOfMonth, month + 1, year)
            onPicked(formatted)
        },
        cal.get(Calendar.YEAR),
        cal.get(Calendar.MONTH),
        cal.get(Calendar.DAY_OF_MONTH)
    ).show()
}

@Composable
fun DateInputField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    supportingText: String? = null,
    isError: Boolean = false,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    OutlinedTextField(
        value = value,
        onValueChange = { raw ->
            val cleaned = raw.filter { it.isDigit() || it == '/' }.take(10)
            onValueChange(cleaned)
        },
        label = { Text(label) },
        placeholder = { Text("DD/MM/YYYY") },
        singleLine = true,
        isError = isError,
        supportingText = supportingText?.let { msg -> { Text(msg) } },
        trailingIcon = {
            IconButton(
                onClick = { showNativeDatePicker(context, value, onValueChange) },
                modifier = Modifier.testTag("${testTag}_picker_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.CalendarMonth,
                    contentDescription = stringResource(R.string.cd_date_picker),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        },
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.secondary,
            unfocusedBorderColor = com.example.ui.theme.MyCrewColors.semantic.cardBorder
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag)
    )
}
