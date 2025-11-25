package com.example.blockchain.service

import com.example.blockchain.model.Block
import mu.KotlinLogging
import org.springframework.stereotype.Service

private val log = KotlinLogging.logger { }

@Service
class BlockchainService {

    fun validateBlockchain(blockchain: List<Block>, difficulty: Int) : Boolean {
        var flag = true
        var previousNode: Block? = null
        val prefixString = CharArray(difficulty) { '0' }.concatToString()

        blockchain.forEach validateBlockChain@{ currentBlock ->
            val previousHash =
                if(blockchain.first() == currentBlock) {
                    "0"
                }  else {
                    previousNode?.hash
                }

            flag = currentBlock.hash == currentBlock.calculateBlockHash()
                    && previousHash == currentBlock.previousHash
                    && currentBlock.hash.substring(0, difficulty) == prefixString

            if(!flag) {
                log.info("Invalid Blockchain")
                return@validateBlockChain
            }

            previousNode = currentBlock

        }
        return flag
    }
}