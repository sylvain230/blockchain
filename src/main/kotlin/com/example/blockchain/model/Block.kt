package com.example.blockchain.model

import com.example.blockchain.utils.CryptoUtils
import mu.KotlinLogging
import java.security.MessageDigest

private val log = KotlinLogging.logger { }

data class Block(
    val previousHash: String? = "",
    var merkleRoot: String = "",
    val transactions: MutableList<Transaction> = mutableListOf(),
    val timestamp: Long? = null,
    var nonce: Int? = 0,
    var hash: String = calculateBlockHashInConstructor(previousHash, timestamp, merkleRoot, nonce)
) {
    companion object {
        fun fromPreviousHash(previousHash: String): Block {
            return Block(previousHash = previousHash)
        }
    }
    fun mineBlock(difficulty: Int) {
        merkleRoot = CryptoUtils.getMerkleRoot(transactions)
        val target = CryptoUtils.getDifficultyString(difficulty)
        // val prefixString = CharArray(prefix) { '0' }.concatToString()

        var nonce = this.nonce
        while (hash.substring(0, difficulty) != target) {
            log.info { nonce }
            nonce = nonce!! + 1
            this.nonce = nonce
            this.hash = calculateBlockHash()
        }
        log.info { "Block mined !!! $hash" }
    }

    fun calculateBlockHash(): String {

        val dataToHash: String = previousHash + timestamp + nonce.toString() + merkleRoot

        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(dataToHash.toByteArray(Charsets.UTF_8))

        val buffer = StringBuffer()
        bytes.forEach { buffer.append(String.format("%02x", it)) }

        return buffer.toString()
    }

    /**
     * Function pour ajouter une transaction au bloc courant
     */
    fun addTransaction(transaction: Transaction?, blockchain: NoobChain): Boolean {
        if(transaction == null) return false

        if(previousHash != "0" && !transaction.processTransaction(blockchain)) {
            log.error { "Transaction failed to process. Discarded." }
            return false
        }

        transactions.add(transaction)
        log.info { "Transaction successfully added to current block" }
        return true
    }
}

fun calculateBlockHashInConstructor(previousHash: String?, timestamp: Long?, merkleRoot: String, nonce: Int?): String {

    val dataToHash: String = previousHash + timestamp + nonce.toString() + merkleRoot

    val digest = MessageDigest.getInstance("SHA-256")
    val bytes = digest.digest(dataToHash.toByteArray(Charsets.UTF_8))

    val buffer = StringBuffer()
    bytes.forEach { buffer.append(String.format("%02x", it)) }

    return buffer.toString()

}




