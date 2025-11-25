package com.example.blockchain.utils

import com.example.blockchain.exception.CryptoException
import com.example.blockchain.model.Transaction
import java.security.*
import java.util.*

class CryptoUtils {
    companion object {

        /**
         * Appliquer une signature ECDSA et retourner le résultat.
         */
        fun applyECDSASig(privateKey: PrivateKey?, input: String): ByteArray {
            val dsa = Signature.getInstance("ECDSA", "BC")
            dsa.initSign(privateKey)
            val strByte = input.toByteArray()
            dsa.update(strByte)
            return dsa.sign()
        }

        /**
         * Vérifier la signature.
         */
        fun verifyECDSASig(publicKey: PublicKey?, data: String, signature: ByteArray?): Boolean {
            val ecdsaVerify = Signature.getInstance("ECDSA", "BC")
            ecdsaVerify.initVerify(publicKey)
            ecdsaVerify.update(data.toByteArray())
            return ecdsaVerify.verify(signature)
        }

        /**
         * retourne une chaine encodée de n'importe quelle clé.
         */
        fun getStringFromKey(key: Key?): String {
            if (key != null) {
                return Base64.getEncoder().encodeToString(key.encoded)
            } else {
                throw CryptoException("An error occurred. Key is null.")
            }
        }

        /**
         * Appliquer un sha256 a un String.
         */
        fun applySha256(input: String): String {
            val digest = MessageDigest.getInstance("SHA-256")
            val bytes = digest.digest(input.toByteArray(Charsets.UTF_8))

            val buffer = StringBuffer()
            bytes.forEach { buffer.append(String.format("%02x", it)) }

            return buffer.toString()
        }

        fun getMerkleRoot(transactions: List<Transaction>): String {
            var count = transactions.size
            var previousTreeLayer = mutableListOf<String>()
            transactions.forEach { previousTreeLayer.add(it.transactionId) }
            var treeLayer = previousTreeLayer
            while(count > 1) {
                treeLayer = mutableListOf()
                for(i in 1 until previousTreeLayer.size) {
                    treeLayer.add(applySha256(previousTreeLayer[i-1]) + previousTreeLayer[i])
                }
                count = treeLayer.size
                previousTreeLayer = treeLayer
            }
            val merkleRoot = if ((treeLayer.size == 1)) treeLayer[0] else ""
            return merkleRoot
        }

        fun getDifficultyString(difficulty: Int): String {
            return CharArray(difficulty) { '0' }.concatToString()
        }
    }
}