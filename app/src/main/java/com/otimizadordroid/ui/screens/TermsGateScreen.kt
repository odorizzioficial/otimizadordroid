package com.otimizadordroid.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.otimizadordroid.ui.components.GlassCard
import com.otimizadordroid.ui.components.GlowButton
import com.otimizadordroid.ui.i18n.Strings

/**
 * Shown once, blocking the rest of the app, right after a fresh install - gated by
 * [com.otimizadordroid.data.repository.AppSettings.hasAcceptedTerms]. Never reappears
 * after the user taps the accept button, even across app restarts (persisted in
 * DataStore, not just in-memory).
 */
@Composable
fun TermsGateScreen(strings: Strings, onAccept: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val scrollState = rememberScrollState()
    // maxValue is Int.MAX_VALUE until the first layout pass; once measured, the button
    // unlocks only when the user has scrolled all the way down (or nothing needs scrolling).
    val reachedEnd by remember {
        derivedStateOf {
            scrollState.maxValue != Int.MAX_VALUE && scrollState.value >= scrollState.maxValue - 8
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp)
            .padding(top = 32.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = strings.termsGateTitle,
            style = MaterialTheme.typography.headlineLarge,
            color = scheme.onSurface,
            fontWeight = FontWeight.Bold
        )
        GlassCard(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = strings.termsBody + strings.termsPerformanceDebloatAddendum,
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(4.dp))
        if (!reachedEnd) {
            Text(
                text = strings.termsScrollHint,
                style = MaterialTheme.typography.labelMedium,
                color = scheme.onSurfaceVariant
            )
        }
        GlowButton(text = strings.termsAcceptButton, enabled = reachedEnd, onClick = onAccept)
    }
}
