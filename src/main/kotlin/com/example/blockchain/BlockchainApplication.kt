package com.example.blockchain

import com.example.blockchain.model.*
import com.example.blockchain.service.BlockchainService
import com.google.gson.GsonBuilder
import mu.KotlinLogging
import org.bouncycastle.jce.provider.BouncyCastleProvider
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.ApplicationContext
import java.security.Security
import java.util.*

private val log = KotlinLogging.logger { }

//var blockchain: MutableList<Block> = mutableListOf()

internal const val difficulty = 3

@SpringBootApplication
class BlockchainApplication
	fun main(args: Array<String>) {
		val context: ApplicationContext = runApplication<BlockchainApplication>(*args)
//		testTransactionAtoB()
//		testBlockchain(context)
		testCompleteBlockchain(context)
	}

fun testCompleteBlockchain(context: ApplicationContext) {
	Security.addProvider(BouncyCastleProvider())

	val blockChain = NoobChain()

	val walletA = Wallet.generateKeyPair()
	val walletB = Wallet.generateKeyPair()
	val coinBase = Wallet.generateKeyPair()

	val genesisTransaction = Transaction.simple(coinBase.publicKey, walletA.publicKey, 100.0)
	genesisTransaction.generateSignature(coinBase.privateKey)
	genesisTransaction.transactionId = "0"
	genesisTransaction.outputs.add(TransactionOutput.simple(genesisTransaction.recipient,genesisTransaction.value, genesisTransaction.transactionId))
	blockChain.UTXOs[genesisTransaction.outputs[0].id] = genesisTransaction.outputs[0]

	log.info { "Creating and mining genesis block ..." }
	val genesis = Block("0")
	genesis.addTransaction(genesisTransaction, blockChain)
	blockChain.addBlock(genesis)


	//testing
	val block1 = Block(genesis.hash)
	println(
		"""
				
				WalletA's balance is: ${walletA.getBalance()}
				""".trimIndent()
	)
	println("\nWalletA is Attempting to send funds (40) to WalletB...")
	block1.addTransaction(walletA.sendFunds(walletB.publicKey, 40.0), blockChain)
	blockChain.addBlock(block1)
	println(
		"""
				
				WalletA's balance is: ${walletA.getBalance()}
				""".trimIndent()
	)
	println("WalletB's balance is: " + walletB.getBalance())
}

//fun testBlockchain(context: ApplicationContext) {
//	val blockchainService = context.getBean(BlockchainService::class.java)
//
//	val firstBlock = Block(
//		merkleRoot = "This is a new Block.",
//		previousHash = "0",
//		timestamp = Date().time
//	)
//	blockchain.add(firstBlock)
//	firstBlock.mineBlock(difficulty)
//
//	val secondBlock = Block(
//		merkleRoot = "This is a second Block.",
//		previousHash = blockchain[blockchain.size - 1].hash,
//		timestamp = Date().time
//	)
//	blockchain.add(secondBlock)
//	secondBlock.mineBlock(difficulty)
//
//	val thirdBlock = Block(
//		merkleRoot = "This is a third Block.",
//		previousHash = blockchain[blockchain.size - 1].hash,
//		timestamp = Date().time
//	)
//	blockchain.add(thirdBlock)
//	thirdBlock.mineBlock(difficulty)
//
//	val fourthBlock = Block(
//		merkleRoot = "This is a fourth Block.",
//		previousHash = blockchain[blockchain.size - 1].hash,
//		timestamp = Date().time
//	)
//	blockchain.add(fourthBlock)
//	fourthBlock.mineBlock(difficulty)
//
//
//	log.info(
//		"""Blockchain is Valid: ${blockchainService.validateBlockchain(blockchain, difficulty)}
//				""".trimIndent()
//	)
//
//	val blockchainJson: String = GsonBuilder().setPrettyPrinting().create().toJson(blockchain)
//	log.info("\nThe block chain: ")
//	log.info(blockchainJson)
//
//}

//fun testTransactionAtoB() {
//
//	Security.addProvider(BouncyCastleProvider())
//	val blockchain: MutableList<Block> = mutableListOf()
//	val difficulty = 5
//	val walletA = Wallet.generateKeyPair()
//	val walletB = Wallet.generateKeyPair()
//
//	log.info { "Private and public keys : " }
//	log.info { CryptoUtils.getStringFromKey(walletA.privateKey) }
//	log.info { CryptoUtils.getStringFromKey(walletB.publicKey) }
//
//	// On crée une transaction du Wallet A au Wallet B
//	val transaction = Transaction(
//		from = walletA.publicKey,
//		to = walletB.publicKey,
//		value = 5,
//		inputs = null
//	)
//	transaction.generateSignature(walletA.privateKey)
//
//	// On vérifie que la signature fonctionne avec la clé publique
//	log.info { "Is signature verified" }
//	log.info { transaction.verifySignature() }
//
//}



