package com.rkg.medicinereminder.feature_refill.presentation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rkg.medicinereminder.feature_refill.domain.model.PillStock
import com.rkg.medicinereminder.feature_refill.domain.model.RefillStatus
import com.rkg.medicinereminder.ui.theme.ErrorSoft
import com.rkg.medicinereminder.ui.theme.MedicinereminderTheme
import com.rkg.medicinereminder.ui.theme.TealPrimary
import com.rkg.medicinereminder.ui.theme.TextSecondary

private val LowStockColor = Color(0xFF9A5B00)   // dark amber, readable on white
private val QUICK_COUNTS = listOf(10, 14, 28, 30, 60, 90)

/**
 * The optional "Track pill stock" card on the Add/Edit screen.
 * Put it directly in the screen's Column, NOT inside the "Take with food" Row.
 */
@Composable
fun PillStockSection(
    form: StockFormState,
    onTrackingChange: (Boolean) -> Unit,
    onPillCountChange: (String) -> Unit,
    onThresholdChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.outlinedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            // The whole header row is the switch's tap target, which is easier to hit than the switch alone.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(value = form.tracking, role = Role.Switch, onValueChange = onTrackingChange),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Inventory2,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        "Track pill stock",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Get a reminder before you run out",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(8.dp))
                Switch(checked = form.tracking, onCheckedChange = null)
            }

            AnimatedVisibility(visible = form.tracking) {
                Column(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        NumberField(
                            value = form.pillCountText,
                            onChange = onPillCountChange,
                            label = "Pills in stock",
                            suffix = "pills",
                            modifier = Modifier.weight(1f)
                        )
                        NumberField(
                            value = form.thresholdText,
                            onChange = onThresholdChange,
                            label = "Remind me at",
                            suffix = "left",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    QuickCounts(selected = form.pillCountText, onPick = onPillCountChange)
                    ReminderSummary(form.thresholdText)
                }
            }
        }
    }
}

@Composable
private fun NumberField(
    value: String,
    onChange: (String) -> Unit,
    label: String,
    suffix: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        suffix = { Text(suffix) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuickCounts(selected: String, onPick: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            "Quick pick",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            QUICK_COUNTS.forEach { count ->
                val text = count.toString()
                FilterChip(
                    selected = selected == text,
                    onClick = { onPick(text) },
                    label = { Text(text) }
                )
            }
        }
    }
}

@Composable
private fun ReminderSummary(thresholdText: String) {
    val threshold = thresholdText.toIntOrNull()
    val message = if (threshold != null && threshold >= 1) {
        "You'll get a reminder when $threshold ${if (threshold == 1) "pill is" else "pills are"} left."
    } else {
        "Enter how many pills should trigger a refill reminder."
    }
    Row(verticalAlignment = Alignment.Top) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** "28 pills left" on a medicine card. Turns amber when low, red when empty, and offers "Add pills". */
@Composable
fun StockStatusLine(stock: PillStock, onAddPills: () -> Unit, modifier: Modifier = Modifier) {
    val (text, color) = when (stock.status) {
        RefillStatus.OK -> pillsLeft(stock.pillCount) to TextSecondary
        RefillStatus.LOW -> "${pillsLeft(stock.pillCount)}, refill soon" to LowStockColor
        RefillStatus.EMPTY -> "Out of pills" to ErrorSoft
    }
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (stock.status == RefillStatus.OK) FontWeight.Normal else FontWeight.SemiBold,
            color = color,
            modifier = Modifier.weight(1f, fill = false)
        )
        if (stock.status != RefillStatus.OK) {
            Spacer(Modifier.width(4.dp))
            TextButton(
                onClick = onAddPills,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
            ) {
                Text("Add pills", color = TealPrimary, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun pillsLeft(count: Int): String = if (count == 1) "1 pill left" else "$count pills left"

/** Asks how many pills were added. The count is added to what is left, not replaced. */
@Composable
fun AddPillsDialog(medicineName: String, onConfirm: (Int) -> Unit, onDismiss: () -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val added = text.toIntOrNull()
    val valid = added != null && added in 1..PillStock.MAX_PILLS

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add pills to $medicineName") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { new -> if (new.length <= 4 && new.all(Char::isDigit)) text = new },
                label = { Text("Pills added") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
        },
        confirmButton = {
            TextButton(onClick = { added?.let(onConfirm) }, enabled = valid) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Preview(showBackground = true)
@Composable
private fun PillStockSectionPreview() {
    MedicinereminderTheme {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            PillStockSection(
                form = StockFormState(tracking = true, pillCountText = "30", thresholdText = "5"),
                onTrackingChange = {}, onPillCountChange = {}, onThresholdChange = {}
            )
            PillStockSection(
                form = StockFormState(),
                onTrackingChange = {}, onPillCountChange = {}, onThresholdChange = {}
            )
        }
    }
}