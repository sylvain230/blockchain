package com.example.blockchain

import com.example.blockchain.model.Block
import com.example.blockchain.model.Transaction
import com.example.blockchain.model.Wallet
import com.example.blockchain.utils.CryptoUtils
import mu.KotlinLogging
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.security.Security

private val log = KotlinLogging.logger { }

class WalletsAndSigsTests {

    val blockchain: MutableList<Block> = mutableListOf()
    val difficulty = 5
    val walletA = Wallet()
    val walletB = Wallet()

//    @BeforeEach
//    fun init() {
//        Security.addProvider(BouncyCastleProvider())
//    }
//
//    @Test
//    fun testWalletAndSigs() {
//
//        log.info { "Private and public keys : " }
//        log.info { CryptoUtils.getStringFromKey(walletA.privateKey!!) }
//        log.info { CryptoUtils.getStringFromKey(walletB.publicKey!!) }
//
//        // On crée une transaction du Wallet A au Wallet B
//        val transaction = Transaction(
//            from = walletA.publicKey,
//            to = walletB.publicKey,
//            value = 5F,
//            inputs = null
//        )
//        transaction.generateSignature(walletA.privateKey)
//
//        // On vérifie que la signature fonctionne avec la clé publique
//        log.info { "Is signature verified" }
//        log.info { transaction.verifySignature() }
//    }

    @Test
    fun test() {
        twoSum(intArrayOf(3, 2, 4), 6)

    }

fun twoSum(nums: IntArray, target: Int): IntArray? {
    for (i in 0 until nums.size - 1) {
        for (j in 0 until nums.size - 1) {
            if (i != j && nums[i] + nums[j] == target) {
                val monTableau = IntArray(2)
                monTableau[0] = i
                monTableau[1] = j
                return monTableau
            }
        }
    }
    return null
}
}