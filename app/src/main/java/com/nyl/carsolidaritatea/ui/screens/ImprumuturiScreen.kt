package com.nyl.carsolidaritatea.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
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
import com.nyl.carsolidaritatea.model.Imprumut
import com.nyl.carsolidaritatea.model.ImprumutTransaction
import com.nyl.carsolidaritatea.ui.theme.CARSolidaritateaTheme

@Composable
fun ImprumuturiUI(
    imprumuturi: List<Imprumut>,
    isLoading: Boolean
) {
    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF5F7F9))) {
        if (isLoading && imprumuturi.isEmpty()) {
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
                items(imprumuturi) { imprumut ->
                    ImprumutCard(imprumut = imprumut)
                }
            }
        }
    }
}

@Composable
fun ImprumutCard(imprumut: Imprumut) {
    var expanded by remember { mutableStateOf(false) }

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
                        text = imprumut.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0088cc)
                    )
                    Text(
                        text = imprumut.numberAndDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray
                    )
                }
                Text(
                    text = "Sold ramas: ${imprumut.balance}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF242d36)
                )
            }
            
            if (imprumut.transactions.isNotEmpty()) {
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
                        imprumut.transactions.forEach { transaction ->
                            ImprumutTransactionRow(transaction)
                            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp), color = Color(0xFFF0F0F0))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ImprumutTransactionRow(transaction: ImprumutTransaction) {
    var expanded by remember { mutableStateOf(false) }

    Column {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { expanded = !expanded }
                .padding(vertical = 4.dp),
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
                    text = transaction.number,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF242d36)
                )
                 Text(
                    text = transaction.description,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.LightGray
                )
            }
            Text(
                text = transaction.value,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Bold,
                color = if (transaction.value.contains("-")) Color(0xFFf45145) else Color(0xFF2e7d32)
            )
            Icon(
                imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                contentDescription = "Expand transaction details",
                tint = Color(0xFF0088cc),
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        AnimatedVisibility(visible = expanded) {
            Column(modifier = Modifier.padding(start = 16.dp, top = 8.dp, end = 16.dp, bottom = 8.dp)) {
                TransactionDetailRow(label = if (transaction.date == "27.11.2025") "Împrumut acordat:" else "Împrumut încasat:", value = transaction.incasat)
                TransactionDetailRow(label = if (transaction.date == "27.11.2025") "Dobânda calculată:" else "Dobânda încasată:", value = transaction.dobanda)
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp), color = Color(0xFFF0F0F0))
                TransactionDetailRow(label = "Sold împrumut:", value = transaction.soldImprumut, isBold = true)
                TransactionDetailRow(label = "Sold dobândă:", value = transaction.soldDobanda, isBold = true)
            }
        }
    }
}

@Composable
fun TransactionDetailRow(label: String, value: String, isBold: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = if (isBold) Color(0xFF242d36) else Color.Gray
        )
    }
}


@Preview(showBackground = true)
@Composable
fun ImprumuturiPreview() {
    val imprumuturi = listOf(
        Imprumut(
            id = "1",
            name = "Împrumut",
            numberAndDate = "415 din 27.11.2025",
            balance = "2,736.00",
            transactions = listOf(
                ImprumutTransaction(
                    date = "30.01.2026",
                    number = "2238504",
                    description = "NITESCU I ION 810",
                    value = "1,500.00",
                    incasat = "1,472.00",
                    dobanda = "28.00",
                    soldImprumut = "2,736.00",
                    soldDobanda = "196.00"
                ),
                ImprumutTransaction(
                    date = "30.12.2025",
                    number = "2238161",
                    description = "NITESCU I ION 810",
                    value = "998.00",
                    incasat = "961.00",
                    dobanda = "37.00",
                    soldImprumut = "4,208.00",
                    soldDobanda = "224.00"
                ),
                ImprumutTransaction(
                    date = "28.11.2025",
                    number = "2207154",
                    description = "NITESCU I ION 810",
                    value = "832.00",
                    incasat = "831.00",
                    dobanda = "1.00",
                    soldImprumut = "5,169.00",
                    soldDobanda = "261.00"
                ),
                ImprumutTransaction(
                    date = "27.11.2025",
                    number = "415",
                    description = "NITESCU I ION 810",
                    value = "6,262.00",
                    incasat = "6,000.00", // "Împrumut acordat"
                    dobanda = "262.00", // "Dobânda calculată"
                    soldImprumut = "6,000.00",
                    soldDobanda = "262.00"
                )
            )
        )
    )
    CARSolidaritateaTheme {
        ImprumuturiUI(imprumuturi = imprumuturi, isLoading = false)
    }
}
