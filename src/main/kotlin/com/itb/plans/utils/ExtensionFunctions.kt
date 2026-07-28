package com.itb.plans.utils

import kotlin.math.roundToInt
import kotlin.math.pow

fun Double.roundTo(decimals: Int): Double {
    val multiplier = 10.0.pow(decimals)
    return (this * multiplier).roundToInt() / multiplier
}