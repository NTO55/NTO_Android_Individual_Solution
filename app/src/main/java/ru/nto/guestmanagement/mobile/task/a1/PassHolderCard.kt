package ru.nto.guestmanagement.mobile.task.a1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import ru.nto.guestmanagement.mobile.R
import ru.nto.guestmanagement.mobile.model.PassDetails
import ru.nto.guestmanagement.mobile.ui.TestIds
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy", Locale.ROOT)
private val timeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("HH:mm", Locale.ROOT)
private val dateTimeFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm", Locale.ROOT)

@Composable
fun PassHolderCard(pass: PassDetails, modifier: Modifier = Modifier) {
    val validPeriod = if (pass.validFrom.toLocalDate() == pass.validTo.toLocalDate()) {
        stringResource(
            R.string.pass_valid_same_day,
            pass.validFrom.format(dateFormatter),
            pass.validFrom.format(timeFormatter),
            pass.validTo.format(timeFormatter),
        )
    } else {
        stringResource(
            R.string.pass_valid_range,
            pass.validFrom.format(dateTimeFormatter),
            pass.validTo.format(dateTimeFormatter),
        )
    }

    val entriesLimit = if (pass.maxEntries == 1) {
        stringResource(R.string.pass_single_entry)
    } else {
        "Лимит: ${pass.maxEntries} ${entryWord(pass.maxEntries)}"
    }

    Card(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = pass.visitor.fullName,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.testTag(TestIds.PASS_HOLDER),
            )
            val organization = pass.visitor.organization
            if (organization != null && organization.isNotBlank()) {
                Text(
                    text = organization,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.testTag(TestIds.PASS_ORGANIZATION),
                )
            }
            Text(
                text = validPeriod,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag(TestIds.PASS_VALID_PERIOD),
            )
            Text(
                text = entriesLimit,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.testTag(TestIds.PASS_ENTRIES_LIMIT),
            )
        }
    }
}

private fun entryWord(value: Int): String {
    val lastTwoDigits = value % 100
    val lastDigit = value % 10
    return when {
        lastTwoDigits in 11..14 -> "проходов"
        lastDigit == 1 -> "проход"
        lastDigit in 2..4 -> "прохода"
        else -> "проходов"
    }
}
