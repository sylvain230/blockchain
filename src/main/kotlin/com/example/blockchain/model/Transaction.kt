package com.example.blockchain.model

import com.example.blockchain.utils.CryptoUtils
import mu.KotlinLogging
import java.security.PrivateKey
import java.security.PublicKey

private val log = KotlinLogging.logger { }

data class Transaction(
    var transactionId: String, // Le hash de la transaction
    val sender: PublicKey,
    val recipient: PublicKey,
    val value: Double,
    var signature: ByteArray? = null, // Protection pour éviter que quelqu'un ne dépense nos fonds
    val inputs: MutableList<TransactionInput> = mutableListOf(),
    val outputs: MutableList<TransactionOutput> = mutableListOf(),
    var sequence: Int = 0 // Un décompte approximatif du nombre de transactions générées
) {

    companion object {
        fun simple(sender: PublicKey, recipient: PublicKey, value: Double): Transaction {
            val tx = Transaction(
                transactionId = "",
                sender = sender,
                recipient = recipient,
                value = value
            )
            tx.transactionId = CryptoUtils.applySha256(
                CryptoUtils.getStringFromKey(sender) +
                        CryptoUtils.getStringFromKey(recipient) +
                        value.toString() + tx.sequence)
            return tx
        }

        fun simpleWithInput(sender: PublicKey, recipient: PublicKey, value: Double, inputs: MutableList<TransactionInput>): Transaction {
            val tx = Transaction(
                transactionId = "",
                sender = sender,
                recipient = recipient,
                value = value,
                inputs = inputs
            )
            tx.transactionId = CryptoUtils.applySha256(
                CryptoUtils.getStringFromKey(sender) +
                        CryptoUtils.getStringFromKey(recipient) +
                        value.toString() + tx.sequence)
            return tx
        }
    }

    fun calculateHash(): String {
        sequence++//on augmente la séquence pour éviter d'avoir 2 fois la même clés de hash
        return CryptoUtils.applySha256(
            CryptoUtils.getStringFromKey(sender) +
                    CryptoUtils.getStringFromKey(recipient) +
                    value.toString() + sequence)
    }
    /**
     * Signe les données que l'on ne souhaite pas voir falsifiées.
     */
    fun generateSignature(privateKey: PrivateKey?) {
        val data = CryptoUtils.getStringFromKey(sender) + CryptoUtils.getStringFromKey(recipient) + value.toString()
        signature = CryptoUtils.applyECDSASig(privateKey, data)
    }

    /**
     * Vérifie que les données signées n'ont pas été falisifées.
     */
    fun verifySignature(): Boolean {
        val data = CryptoUtils.getStringFromKey(sender) + CryptoUtils.getStringFromKey(recipient) + value.toString()
        return CryptoUtils.verifyECDSASig(sender, data, signature)
    }

    /**
     * Retourne true si la transaction peut être effectuée.
     */
    fun processTransaction(blockChain: NoobChain): Boolean {
        if(!verifySignature()) {
            log.info { "Transaction signature failed to verify !!" }
            return false
        }

        // On récupère les transactions en entrées (il faut s'assurer qu'elles ne sont pas dépensées)
        inputs.forEach {
            it.utxo = blockChain.UTXOs[it.transactionOutputId]!!
        }

        // On vérifie que la transaction est valide
        if(getInputsValue() < blockChain.minimumTransaction) {
            log.info { "Transaction inputs too small : ${getInputsValue()}"  }
            return false
        }

        // Génération des transactions en sortie
        val leftOver = getInputsValue() - value // Récupération des données en entrée - le montant de la transaction actuelle
        transactionId = calculateHash()
        outputs.add(TransactionOutput.simple(recipient , value = value, transactionId)) // Transaction pour envoyer les données au destinataire
        outputs.add(TransactionOutput.simple(sender, leftOver, transactionId)) // On envoie le reste de la monnaie à l'expéditeur

        outputs.forEach { blockChain.UTXOs[it.id] = it }

        // Suppression des transactions en entrée venant de UTXO
        inputs.forEach {
            blockChain.UTXOs.remove(it.utxo?.id ?: "")
        }

        return true
    }

    private fun getInputsValue(): Double {
        return inputs.sumOf { it.utxo?.value ?: 0.0 }
    }

    private fun getOutputValue(): Double {
        return outputs.sumOf { it.value }
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as Transaction

        if (transactionId != other.transactionId) return false
        if (sender != other.sender) return false
        if (recipient != other.recipient) return false
        if (value != other.value) return false
        if (!signature.contentEquals(other.signature)) return false
        if (inputs != other.inputs) return false
        if (outputs != other.outputs) return false
        if (sequence != other.sequence) return false

        return true
    }

    override fun hashCode(): Int {
        var result = transactionId.hashCode()
        result = 31 * result + sender.hashCode()
        result = 31 * result + recipient.hashCode()
        result = 31 * result + value.hashCode()
        result = 31 * result + signature.contentHashCode()
        result = 31 * result + inputs.hashCode()
        result = 31 * result + outputs.hashCode()
        result = 31 * result + sequence
        return result
    }
}