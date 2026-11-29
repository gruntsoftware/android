package com.brainwallet.ui.bentosections.shopbento.pages

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dns
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.brainwallet.R

@Composable
fun TrustedNodeView(
    darkMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    ShopPromoPage(
        title = stringResource(R.string.trusted_node_entry_title),
        darkMode = darkMode,
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            imageVector = Icons.Default.Dns,
            contentDescription = null,
            tint = if (darkMode) Color.White else Color.Black,
            modifier = Modifier.size(28.dp),
        )
    }
}
