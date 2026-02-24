package com.nyl.carsolidaritatea.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nyl.carsolidaritatea.model.Account
import com.nyl.carsolidaritatea.model.Transaction
import com.nyl.carsolidaritatea.ui.theme.CARSolidaritateaTheme

object DashboardConstants {
    const val DASHBOARD_URL = "https://www.homecar.ro/index.zul#p_lista"
    
    val CSS = """
        /* Hide original content when native UI is active */
        .z-page { opacity: 0 !important; pointer-events: none !important; }
    """.trimIndent()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardTopBar(
    title: String,
    onLogoutClick: () -> Unit
) {
    TopAppBar(
        title = { 
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        },
        actions = {
            IconButton(onClick = onLogoutClick) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color(0xFF0088cc),
            titleContentColor = Color.White,
            actionIconContentColor = Color.White
        )
    )
}

@Composable
fun DashboardUI(
    associationName: String,
    lastUpdate: String,
    accounts: List<Account>,
    isLoading: Boolean
) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7F9))) {
        if (isLoading && accounts.isEmpty()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = Color(0xFF0088cc)
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    AssociationHeader(name = associationName, lastUpdate = lastUpdate)
                }
                
                items(accounts) { account ->
                    AccountCard(account = account)
                }
            }
        }
    }
}

@Composable
fun AssociationHeader(name: String, lastUpdate: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Text(
            text = name.ifEmpty { "C.A.R. SOLIDARITATEA" },
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF242d36)
        )
        if (lastUpdate.isNotEmpty()) {
            // Aggressively replace any whitespace (actual newlines, tabs, or literal \n strings) with a single space
            val formattedUpdate = lastUpdate
                .replace("\\n", " ")
                .replace(Regex("\\s+"), " ")
                .trim()
            Text(
                text = formattedUpdate,
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}

@Composable
fun AccountCard(account: Account) {
    var expanded by remember { mutableStateOf(false) }
    
    // Transform account type for display
    val displayType = if (account.type.trim().contains("Fond social lunar", ignoreCase = true)) {
        "Fond social traditional"
    } else {
        account.type
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayType,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0088cc)
                    )
                    Text(
                        text = "Fișa: ${account.fisa}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                Text(
                    text = account.balance,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF242d36)
                )
            }
            
            if (account.transactions.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = if (expanded) "Ascunde tranzacții" else "Vezi tranzacții",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFF0088cc)
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color(0xFF0088cc)
                    )
                }
                
                AnimatedVisibility(visible = expanded) {
                    Column(modifier = Modifier.padding(top = 12.dp)) {
                        account.transactions.forEach { transaction ->
                            TransactionRow(transaction)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF0F0F0))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionRow(transaction: Transaction) {
    // 1. Clean up extra whitespace and literal \n strings
    val cleanRaw = transaction.description
        .replace("\\n", " ")
        .replace("\n", " ")
        .replace(Regex("\\s+"), " ")
        .trim()
    
    // 2. Determine display description using "contains" for better robustness
    val isAcordDob = transaction.number.contains("Acord.dob.fd.ocaz", ignoreCase = true) || 
                     cleanRaw.contains("Acord.dob.fd.ocaz", ignoreCase = true)

    val displayDescription = when {
        // Special case for "Acord.dob.fd.ocaz." replaced with "Incasare:"
        isAcordDob -> {
            val stripped = cleanRaw.replace("Acord.dob.fd.ocaz.", "", ignoreCase = true).trim()
            "Incasare: $stripped"
        }
        
        cleanRaw.contains("Dobanda fond social lunar", ignoreCase = true) -> {
            "Incasare dobanda anuala fond social"
        }

        cleanRaw.contains("Fond social lunar", ignoreCase = true) &&
        !cleanRaw.contains("Dobanda", ignoreCase = true) -> {
            "Depunere fond social"
        }
        
        cleanRaw.contains("Fond social ocazional", ignoreCase = true) &&
        !cleanRaw.contains("Dobanda", ignoreCase = true) -> {
            "Depunere fond social ocazional"
        }
        
        else -> {
            // Fallback: Remove leading number if it matches the transaction number
            var d = cleanRaw
            if (transaction.number.isNotEmpty() && d.startsWith(transaction.number)) {
                d = d.removePrefix(transaction.number).trim()
            }
            d.ifEmpty { "Tranzacție" }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = transaction.date,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Bold,
                color = Color.Gray
            )
            Text(
                text = displayDescription,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF242d36)
            )
            // Only show document number if it's not the special "Acord.dob.fd.ocaz." string
            if (transaction.number.isNotEmpty() && !isAcordDob) {
                Text(
                    text = "Nr: ${transaction.number}",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.LightGray
                )
            }
        }
        Text(
            text = transaction.value,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Bold,
            color = if (transaction.value.contains("-")) Color(0xFFf45145) else Color(0xFF2e7d32)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DashboardPreview() {
    CARSolidaritateaTheme {
        DashboardUI(
            associationName = "ASOC. C.A.R. SOLIDARITATEA",
            lastUpdate = "Ultima actualizare: 17.02.2026 07:46:17",
            accounts = listOf(
                Account(
                    id = "1",
                    type = "Fond social lunar",
                    fisa = "1",
                    balance = "32,832.00",
                    transactions = listOf(
                        Transaction("30.01.2026", "2238484", "2238484\\nFond social lunar", "498.00"),
                        Transaction("31.12.2025", "Calculator", "Calculator\\nDobanda fond social lunar", "1,751.00")
                    )
                ),
                Account(
                    id = "2",
                    type = "Fond social ocazional",
                    fisa = "1",
                    balance = "164.00",
                    transactions = listOf(
                        Transaction("31.12.2025", "Acord.dob.fd.ocaz.", "Acord.dob.fd.ocaz.\\nDobanda fond social ocazional", "15.00")
                    )
                )
            ),
            isLoading = false
        )
    }
}
