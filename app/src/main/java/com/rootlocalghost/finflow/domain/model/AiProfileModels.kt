package com.rootlocalghost.finflow.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class UserFinancialRole(val label: String) {
    STUDENT("Student"),
    SALARIED("Salaried Job"),
    FREELANCER("Freelancer"),
    BUSINESS_OWNER("Business Owner"),
    HOMEMAKER("Homemaker"),
    RETIRED("Retired"),
    OTHER("Other")
}

@Serializable
enum class LivingSituation(val label: String) {
    WITH_FAMILY("With Family"),
    RENTING_ALONE("Renting Alone"),
    SHARED_ROOM("Shared Room / Flat"),
    HOSTEL_DORM("Hostel / Dorm"),
    OWN_HOME("Own Home")
}

@Serializable
enum class IncomeStability(val label: String) {
    FIXED_MONTHLY("Fixed Monthly"),
    VARIABLE_IRREGULAR("Variable / Irregular"),
    MIXED("Fixed + Side Income"),
    ALLOWANCE_BASED("Allowance Based"),
    NO_REGULAR_INCOME("No Regular Income")
}

@Serializable
data class UserFinancialProfile(
    val role: UserFinancialRole? = null,
    val livingSituation: LivingSituation? = null,
    val incomeStability: IncomeStability? = null,
    val typicalMonthlyIncomeNote: String = "",
    val fixedObligationsNote: String = "",
    val primaryFinancialGoal: String = "",
    val customInstructions: String = ""
) {
    val hasAnyInfo: Boolean
        get() = role != null ||
            livingSituation != null ||
            incomeStability != null ||
            typicalMonthlyIncomeNote.isNotBlank() ||
            fixedObligationsNote.isNotBlank() ||
            primaryFinancialGoal.isNotBlank() ||
            customInstructions.isNotBlank()
}

@Serializable
data class AiMemoryFact(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val category: String = "general",
    val source: String = "user",
    val createdAt: Long = System.currentTimeMillis()
)
