package com.itb.plans.enums

enum class MembershipLevel(val discountPercentage: Int, val displayName: String) {
    BASIC(0, "Básico"),
    SILVER(10, "Plata"),
    GOLD(20, "Oro")
}