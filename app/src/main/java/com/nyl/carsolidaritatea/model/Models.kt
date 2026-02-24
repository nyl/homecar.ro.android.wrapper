package com.nyl.carsolidaritatea.model

data class TransactionDetail(
    val label: String,
    val value: String,
    val isBold: Boolean = false
)

data class Transaction(
    val date: String,
    val number: String,
    val description: String,
    val value: String,
    val details: List<TransactionDetail> = emptyList()
)

data class Account(
    val id: String,
    val type: String,
    val fisa: String,
    val balance: String,
    val transactions: List<Transaction> = emptyList()
)

data class ImprumutTransaction(
    val date: String,
    val number: String,
    val description: String,
    val value: String,
    val incasat: String,
    val dobanda: String,
    val soldImprumut: String,
    val soldDobanda: String
)

data class Imprumut(
    val id: String,
    val name: String,
    val numberAndDate: String,
    val balance: String,
    val transactions: List<ImprumutTransaction>
)
