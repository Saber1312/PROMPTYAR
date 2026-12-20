package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.core.i18n.appStrings
import com.example.domain.model.PromptyarRegistry
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioCard
import com.example.ui.theme.PromptYarTheme

@Composable
fun ExpertsScreen(onOpenStudio: () -> Unit) {
    val strings = appStrings()
    val isFa = strings.isPersian
    val colors = PromptYarTheme.colors

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(12.dp))
            Text(strings.expertsTitle, style = MaterialTheme.typography.headlineSmall)
            Spacer(modifier = Modifier.height(8.dp))
            StudioCard(containerColor = colors.aiBlueContainer.copy(alpha = 0.55f), borderColor = colors.aiBlue.copy(alpha = 0.35f)) {
                Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(Icons.Outlined.Info, contentDescription = null, tint = colors.aiBlue, modifier = Modifier.size(20.dp))
                    Text(
                        text = strings.expertsTransparencyNote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        items(PromptyarRegistry.aiAgents, key = { it.id }) { agent ->
            StudioCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(if (isFa) agent.nameFa else agent.nameEn, style = MaterialTheme.typography.titleMedium)
                    StatusPill(
                        text = if (agent.alwaysActive) {
                            if (isFa) "همیشه فعال" else "Always active"
                        } else {
                            if (isFa) "شرطی" else "Conditional"
                        },
                        containerColor = if (agent.alwaysActive) colors.mintContainer else MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (agent.alwaysActive) colors.mint else MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = if (isFa) agent.roleFa else agent.roleEn,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = (if (isFa) "اجرا: " else "Execution: ") + (if (isFa) agent.executionModelFa else agent.executionModelEn),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = (if (isFa) "زمان فعال‌سازی: " else "Activated: ") + (if (isFa) agent.activatedWhenFa else agent.activatedWhenEn),
                    style = MaterialTheme.typography.labelSmall,
                    color = colors.textSecondary
                )
            }
        }

        item {
            Button(
                onClick = onOpenStudio,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(strings.studioTitle)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
