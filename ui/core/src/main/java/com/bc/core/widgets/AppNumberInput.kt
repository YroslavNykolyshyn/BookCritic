package com.bc.core.widgets

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.bc.core.theme.AppTheme


@Composable
fun AppNumberInput(
    label: String,
    value: String,
    onAction: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    height: Dp? = null,
    readOnly: Boolean = false,
    isRequiredError: Boolean = false,
) {
    val fieldShape = RoundedCornerShape(17.dp)
    val errorMessage = if (isRequiredError) "Field is required" else null

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color(0xFF79543E),
            fontWeight = FontWeight.Medium,
        )

        OutlinedTextField(
            value = value,
            onValueChange = { input ->
                val filteredValue = input.filter { it.isDigit() }
                onAction(filteredValue)
            },
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (height != null) Modifier.height(height)
                    else Modifier
                ),
            placeholder = {
                Text(
                    text = placeholder,
                    color = Color(0xFFA39484),
                )
            },
            singleLine = true,
            shape = fieldShape,
            isError = isRequiredError,
            supportingText = {
                errorMessage?.let { Text(it) }
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = AppTheme.colors.textPrimary,
                unfocusedTextColor = AppTheme.colors.textPrimary,

                focusedContainerColor = AppTheme.colors.inputBackground,
                unfocusedContainerColor = Color(0xFFFFFCF8),

                errorContainerColor = Color(0xFFFFF1ED),

                focusedBorderColor = Color(0xFF79543E),
                unfocusedBorderColor = Color(0xFFE8DED2),

                errorBorderColor = Color(0xFFBA5145),
                focusedSupportingTextColor = Color(0xFFBA5145),

                cursorColor = Color(0xFF79543E),
            ),
            textStyle = MaterialTheme.typography.bodyLarge,
            readOnly = readOnly,
        )
    }
}
