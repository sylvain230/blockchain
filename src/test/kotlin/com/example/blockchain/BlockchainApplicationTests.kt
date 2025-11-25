package com.example.blockchain

import com.example.blockchain.model.Block
import mu.KotlinLogging
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.*

private val log = KotlinLogging.logger { }

class BlockchainApplicationTests {

	private var blockchain: MutableList<Block> = mutableListOf()
	private val prefix = 4
	private val prefixString = CharArray(prefix) { '0' }.concatToString()

	@Test
	fun testMineBlock() {

		val firstBlock = Block(
			data = "This is a new Block.",
			previousHash = null,
			timestamp = Date().time)
		blockchain.add(firstBlock)

		val newBlock = Block(
			data = "This is a second Block.",
			previousHash = blockchain[blockchain.size - 1].hashCode().toString(),
			timestamp = Date().time)

		newBlock.mineBlock(prefix)
		assertTrue(newBlock.hash.substring(0, prefix) == prefixString)
		blockchain.add(newBlock)
	}

	@Test
	fun testValidationBlockchain() {
		var flag = true
		var previousNode: Block? = null

		val firstBlock = Block(
			data = "This is a new Block.",
			previousHash = "0",
			timestamp = Date().time)
		firstBlock.mineBlock(prefix)
		blockchain.add(firstBlock)

		val newBlock = Block(
			data = "This is a new Block.",
			previousHash = blockchain[blockchain.size - 1].hash,
			timestamp = Date().time)
		newBlock.mineBlock(prefix)
		blockchain.add(newBlock)


		blockchain.forEach validateBlockChain@{ currentBlock ->
			val previousHash =
				if(blockchain.first() == currentBlock) {
					"0"
				}  else {
					previousNode?.hash
				}

			flag = currentBlock.hash == currentBlock.calculateBlockHash()
					&& previousHash == currentBlock.previousHash
					&& currentBlock.hash.substring(0, prefix) == prefixString

			if(!flag) {
				log.info("exit")
				return@validateBlockChain
			}

			previousNode = currentBlock

		}
		assertTrue(flag)
	}
}
