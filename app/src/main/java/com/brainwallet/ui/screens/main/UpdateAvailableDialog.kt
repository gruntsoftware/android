package com.brainwallet.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.brainwallet.R
import com.brainwallet.ui.theme.IBMPlexSans

/**
 * Tells the user a newer version is on Google Play.
 *
 * @param onUpdate opens the Play Store listing
 * @param onLater closes the dialog
 * @param modifier applied to the dialog's surface
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UpdateAvailableDialog(
    onUpdate: () -> Unit,
    onLater: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BasicAlertDialog(onDismissRequest = onLater) {
        Surface(
            modifier = modifier,
            shape = RoundedCornerShape(15.dp),
            color = Color.White,
        ) {
            Column(modifier = Modifier.padding(start = 25.dp, top = 23.dp, end = 21.dp)) {
                Text(
                    text = stringResource(R.string.AppUpdate_title),
                    fontFamily = IBMPlexSans,
                    fontSize = 18.5.sp,
                    lineHeight = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                )
                Spacer(Modifier.height(13.dp))
                Text(
                    text = stringResource(R.string.AppUpdate_message),
                    fontFamily = IBMPlexSans,
                    fontSize = 16.sp,
                    lineHeight = 18.sp,
                    color = Color.Black,
                )
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                ) {
                    UpdateDialogButton(stringResource(R.string.AppUpdate_later), onLater)
                    UpdateDialogButton(stringResource(R.string.AppUpdate_update), onUpdate)
                }
            }
        }
    }
}

@Composable
private fun UpdateDialogButton(label: String, onClick: () -> Unit) {
    TextButton(onClick = onClick, colors = ButtonDefaults.textButtonColors(contentColor = ButtonPurple)) {
        Text(
            text = label,
            fontFamily = IBMPlexSans,
            fontSize = MaterialTheme.typography.labelLarge.fontSize * 1.04f,
            fontWeight = FontWeight.Bold,
        )
    }
}

private val ButtonPurple = Color(0xFF5E32C1)
