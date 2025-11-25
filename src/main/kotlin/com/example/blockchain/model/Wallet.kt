package com.example.blockchain.model

import mu.KotlinLogging
import java.security.*
import java.security.spec.ECGenParameterSpec

private val log = KotlinLogging.logger { }

class Wallet(
    val privateKey: PrivateKey,
    val publicKey: PublicKey,
    val utxos: MutableMap<String, TransactionOutput>? = mutableMapOf()
) {

    companion object {
        fun generateKeyPair(): Wallet {
            val keygen: KeyPairGenerator = KeyPairGenerator.getInstance("ECDSA", "BC")
            val random: SecureRandom = SecureRandom.getInstance("SHA1PRNG")
            val ecSpec: ECGenParameterSpec = ECGenParameterSpec("prime192v1")

            // On initialise le key generator et on génère une KeyPair
            keygen.initialize(ecSpec, random)
            val keyPair: KeyPair = keygen.generateKeyPair()

            // On attribut les private key et public key à notre wallet
            return Wallet(keyPair.private, keyPair.public)
        }
    }

    /**
     * Retourne le total du wallet et stocke les transactions UTXO dans ce wallet.
     */
    fun getBalance(): Double {
        var total = 0.0
        utxos?.forEach {
            val utxo = it.value
            if(utxo.isMine(publicKey)) {
                utxos[utxo.id] = utxo
                total += utxo.value
            }
        }
        return total
    }

    fun sendFunds(recipient: PublicKey, value: Double): Transaction? {
        if(getBalance() < value) {
            log.error { "Not enough funds to send transaction. Transaction discarded" }
            return null
        }

        // Création de la liste des inputs de la transaction
        val inputs = mutableListOf<TransactionInput>()

        var total = 0.0
        for (item in utxos?.entries!!) {
            val utxo = item.value
            total += utxo.value
            inputs.add(TransactionInput(utxo.id))
            if(total > value) break
        }

        val newTransaction = Transaction.simpleWithInput(
            sender = publicKey,
            recipient = recipient,
            value = value,
            inputs = inputs)

        newTransaction.generateSignature(privateKey)

        inputs.forEach { utxos.remove(it.transactionOutputId) }

        return newTransaction
    }
}