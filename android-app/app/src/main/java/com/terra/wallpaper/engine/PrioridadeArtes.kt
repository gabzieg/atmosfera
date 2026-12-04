package com.terra.wallpaper.engine

/** Partição estável: posse real primeiro, sem mudar a ordem editorial de cada grupo. */
object PrioridadeArtes {
    fun <T> ordenar(itens: List<T>, comprada: (T) -> Boolean): List<T> {
        val (adquiridas, demais) = itens.partition(comprada)
        return adquiridas + demais
    }
}
