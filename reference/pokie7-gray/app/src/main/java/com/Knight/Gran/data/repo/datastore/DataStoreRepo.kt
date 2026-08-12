package com.Knight.Gran.data.repo.datastore

interface DataStoreRepo {
    fun saveScore(score: Int)
    fun getScore(): Int
    fun getBestScore(): Int
    fun savePokie(pokie: String)
    fun getPokie(): String
    fun saveSeven()
    fun getSeven(): Boolean
    fun getOne(): String
    fun saveOne(one: String)
}