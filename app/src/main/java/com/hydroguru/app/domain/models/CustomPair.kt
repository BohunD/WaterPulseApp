package com.hydroguru.app.domain.models

data class CustomPair<A, B>(val first: A, val second: B) {
    fun toPair(): Pair<A, B> = Pair(first, second)
    companion object {
        fun <A, B> from(pair: Pair<A, B>) = CustomPair(pair.first, pair.second)
    }
}