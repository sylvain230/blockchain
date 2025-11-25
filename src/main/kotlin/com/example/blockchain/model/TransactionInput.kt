package com.example.blockchain.model

data class TransactionInput(
    val transactionOutputId: String,
    var utxo: TransactionOutput? = null // contient la transaction de sortie non dépensée.
) {

}
