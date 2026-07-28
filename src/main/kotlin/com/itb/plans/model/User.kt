package com.itb.plans.model

import com.itb.plans.enums.MembershipLevel

data class User(
    val id: String,
    val name: String,
    val membershipLevel: MembershipLevel
)