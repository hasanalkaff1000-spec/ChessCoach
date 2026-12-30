package com.chesscoach

data class Gambit(
    val id: Int,
    val name: String,
    val side: String,
    val movesUci: List<String>,
    val movesSan: String,
    val idea: String
)

object GambitDatabase {
    val all: List<Gambit> = GambitListA.list() + GambitListB.list()
}
