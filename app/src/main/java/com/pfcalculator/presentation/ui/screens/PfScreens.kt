package com.pfcalculator.presentation.ui.screens

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.pfcalculator.BuildConfig
import com.pfcalculator.R
import com.pfcalculator.ads.AdManager
import com.pfcalculator.domain.engine.MaturityResult
import com.pfcalculator.domain.engine.WithdrawalResult
import com.pfcalculator.presentation.ui.components.AdBanner
import com.pfcalculator.presentation.viewmodel.MaturityInput
import com.pfcalculator.presentation.viewmodel.PfViewModel
import com.pfcalculator.presentation.viewmodel.WithdrawalInput
import com.pfcalculator.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MaturityCalculatorScreen(
    adManager: AdManager,
    adsEnabled: Boolean,
    viewModel: PfViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.maturity_title)) }) },
        bottomBar = { AdBanner(adManager, adsEnabled) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MaturityInputCard(state.maturityInput) { updated ->
                viewModel.updateMaturity { updated }
            }
            state.maturityResult?.let { MaturityResultCard(it) }
                ?: Text(stringResource(R.string.enter_valid_details))
            DisclaimerCard()
            Button(
                onClick = {
                    activity?.let { adManager.maybeShowInterstitialAd(it) }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.recalculate)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WithdrawalCalculatorScreen(
    adManager: AdManager,
    adsEnabled: Boolean,
    viewModel: PfViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val activity = LocalContext.current as? Activity

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.withdrawal_title)) }) },
        bottomBar = { AdBanner(adManager, adsEnabled) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            WithdrawalInputCard(state.withdrawalInput) { updated ->
                viewModel.updateWithdrawal { updated }
            }
            state.withdrawalResult?.let { WithdrawalResultCard(it) }
                ?: Text(stringResource(R.string.enter_valid_details))
            DisclaimerCard()
            Button(
                onClick = {
                    activity?.let { adManager.maybeShowInterstitialAd(it) }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.recalculate)) }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PensionInfoScreen(
    adManager: AdManager,
    adsEnabled: Boolean
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.pension_title)) }) },
        bottomBar = { AdBanner(adManager, adsEnabled) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.pension_eps_heading), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.pension_eps_info))
                }
            }
            Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    InfoBullet(stringResource(R.string.pension_eligibility_service))
                    InfoBullet(stringResource(R.string.pension_eligibility_age))
                    InfoBullet(stringResource(R.string.pension_eligibility_formula))
                    InfoBullet(stringResource(R.string.pension_eligibility_note))
                }
            }
            DisclaimerCard()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PfSettingsScreen(
    adManager: AdManager,
    adsEnabled: Boolean,
    viewModel: PfViewModel = hiltViewModel()
) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.settings)) }) },
        bottomBar = { AdBanner(adManager, adsEnabled) }
    ) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(stringResource(R.string.ads_toggle))
                    Text(stringResource(R.string.ads_toggle_desc), style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = prefs.adsEnabled, onCheckedChange = { viewModel.setAds(it) })
            }
            HorizontalDivider()
            ListItem(
                headlineContent = { Text(stringResource(R.string.about)) },
                supportingContent = { Text(stringResource(R.string.about_desc)) },
                leadingContent = { Icon(Icons.Default.Info, null) }
            )
            Text(
                stringResource(R.string.version_label, BuildConfig.VERSION_NAME),
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = 16.dp)
            )
            TextButton(
                onClick = {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(context.getString(R.string.privacy_policy_url)))
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text(stringResource(R.string.privacy_policy)) }
        }
    }
}

@Composable
private fun MaturityInputCard(input: MaturityInput, onChange: (MaturityInput) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.maturity_inputs), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            PfNumberField(input.monthlyBasicSalary, { onChange(input.copy(monthlyBasicSalary = it)) }, stringResource(R.string.monthly_basic_salary))
            PfNumberField(input.employeePfPercent, { onChange(input.copy(employeePfPercent = it)) }, stringResource(R.string.employee_pf_percent), decimal = true)
            PfNumberField(input.employerPfPercent, { onChange(input.copy(employerPfPercent = it)) }, stringResource(R.string.employer_pf_percent), decimal = true)
            PfNumberField(input.yearsOfService, { onChange(input.copy(yearsOfService = it)) }, stringResource(R.string.years_of_service))
            PfNumberField(input.annualInterestRate, { onChange(input.copy(annualInterestRate = it)) }, stringResource(R.string.annual_interest_rate), decimal = true)
        }
    }
}

@Composable
private fun WithdrawalInputCard(input: WithdrawalInput, onChange: (WithdrawalInput) -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.withdrawal_inputs), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            PfNumberField(input.currentBalance, { onChange(input.copy(currentBalance = it)) }, stringResource(R.string.current_balance))
            PfNumberField(input.yearsRemaining, { onChange(input.copy(yearsRemaining = it)) }, stringResource(R.string.years_remaining))
            PfNumberField(input.monthlyContribution, { onChange(input.copy(monthlyContribution = it)) }, stringResource(R.string.monthly_contribution))
            PfNumberField(input.annualInterestRate, { onChange(input.copy(annualInterestRate = it)) }, stringResource(R.string.annual_interest_rate), decimal = true)
        }
    }
}

@Composable
private fun PfNumberField(value: String, onValueChange: (String) -> Unit, label: String, decimal: Boolean = false) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        keyboardOptions = KeyboardOptions(
            keyboardType = if (decimal) KeyboardType.Decimal else KeyboardType.Number
        ),
        modifier = Modifier.fillMaxWidth(),
        singleLine = true
    )
}

@Composable
private fun MaturityResultCard(result: MaturityResult) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.results), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ResultLine(stringResource(R.string.total_corpus), FormatUtils.currency(result.totalCorpus))
            ResultLine(stringResource(R.string.monthly_contribution_result), FormatUtils.currency(result.monthlyContribution))
            ResultLine(stringResource(R.string.total_employee_contribution), FormatUtils.currency(result.totalEmployeeContribution))
            ResultLine(stringResource(R.string.total_employer_contribution), FormatUtils.currency(result.totalEmployerContribution))
            ResultLine(stringResource(R.string.total_interest_earned), FormatUtils.currency(result.totalInterest))
        }
    }
}

@Composable
private fun WithdrawalResultCard(result: WithdrawalResult) {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(stringResource(R.string.results), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            ResultLine(stringResource(R.string.projected_balance), FormatUtils.currency(result.projectedBalance))
            ResultLine(stringResource(R.string.future_contributions), FormatUtils.currency(result.totalNewContributions))
            ResultLine(stringResource(R.string.total_interest_earned), FormatUtils.currency(result.totalInterest))
        }
    }
}

@Composable
private fun ResultLine(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label)
        Text(value, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun DisclaimerCard() {
    Card(
        Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
            Text(stringResource(R.string.disclaimer), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun InfoBullet(text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Text("• ", fontWeight = FontWeight.Bold)
        Text(text, style = MaterialTheme.typography.bodyMedium)
    }
}
