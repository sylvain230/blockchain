package com.example.blockchain.model

import com.example.blockchain.utils.CryptoUtils
import java.security.PublicKey

class TransactionOutput(
    var id: String,
    val recipient: PublicKey, // Le nouveau possesseur des coins
    val value: Double, // Le montant des coins
    val parentTransactionId: String,
) {

    companion object {
        fun simple(recipient: PublicKey, value: Double, parentTransactionId: String): TransactionOutput {
            val tx = TransactionOutput(
                id = "",
                recipient = recipient,
                value = value,
                parentTransactionId = parentTransactionId
            )
            tx.id = CryptoUtils.applySha256(CryptoUtils.getStringFromKey(recipient)) + value + parentTransactionId
            return tx
        }
    }

    // Vérifie si le coin nous appartient
    fun isMine(publicKey: PublicKey): Boolean {
        return publicKey == recipient
    }
}


