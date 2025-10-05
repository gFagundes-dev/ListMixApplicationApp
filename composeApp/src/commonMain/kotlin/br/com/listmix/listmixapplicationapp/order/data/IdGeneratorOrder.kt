package br.com.listmix.listmixapplicationapp.order.data

object IdGeneratorOrder {
    private var currentId = 0

    fun getNextId(): Int = ++currentId

    fun reset(){
        currentId = 0
    }
}