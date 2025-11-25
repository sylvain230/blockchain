package com.example.blockchain.model

import com.example.blockchain.difficulty


data class NoobChain(
    val blockchain: MutableList<Block> = mutableListOf(),
    val UTXOs: MutableMap<String, TransactionOutput> = mutableMapOf(),
    val minimumTransaction: Float = 0.1f
) {
    fun addBlock(newBlock: Block) {
        newBlock.mineBlock(difficulty)
        blockchain.add(newBlock)
    }
}