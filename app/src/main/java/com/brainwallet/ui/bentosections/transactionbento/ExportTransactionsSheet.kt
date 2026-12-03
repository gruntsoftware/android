package com.brainwallet.ui.bentosections.transactionbento

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.brainwallet.domain.ExportedTransactionsMapper
import com.brainwallet.presenter.entities.TxItem
import com.brainwallet.ui.theme.DesignTheme
import com.grunt.brainwallet.core.presentation.theme.BrainwalletTheme
import com.grunt.brainwallet.iap.export.transactions.presentation.screen.ExportTrxSheet
import kotlinx.collections.immutable.ImmutableList
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExportTransactionsSheet(
    transactions: ImmutableList<TxItem>,
    darkMode: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    exportedTransactionsMapper: ExportedTransactionsMapper = koinInject(),
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val exportedTransactions = remember(transactions) { exportedTransactionsMapper(transactions) }

    ModalBottomSheet(
        modifier = modifier,
        sheetState = sheetState,
        containerColor = DesignTheme.colors.surface,
        contentColor = DesignTheme.colors.content,
        onDismissRequest = onDismiss
    ) {
        // ExportTrxSheet reads the core module's theme locals, which are only set inside BrainwalletTheme
        BrainwalletTheme(darkTheme = darkMode) {
            ExportTrxSheet(
                transactions = exportedTransactions,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
