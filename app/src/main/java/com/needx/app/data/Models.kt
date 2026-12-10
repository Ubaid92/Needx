package com.needx.app.data

enum class NeedCategory(val label: String) {
    FURNITURE("Furniture"),
    ELECTRONICS("Electronics"),
    SERVICES("Services"),
    EDUCATION("Education"),
    AUTO_PARTS("Auto Parts"),
    EVENTS("Events"),
    OTHER("Other")
}

enum class NeedStatus { OPEN, ACCEPTED, COMPLETED }

data class Need(
    val id: String,
    val title: String,
    val description: String,
    val category: NeedCategory,
    val area: String,
    /** Maximum product/service budget in PKR. */
    val budget: Int,
    /** Reward offered to the helper, in PKR. Separate from the budget. */
    val reward: Int,
    val status: NeedStatus = NeedStatus.OPEN,
    val ownerName: String,
    val createdAt: Long
)

/** What the Post Need form sends to the repository. */
data class NeedDraft(
    val title: String,
    val description: String,
    val category: NeedCategory,
    val area: String,
    val budget: Int,
    val reward: Int
)

object Pricing {
    /** Platform commission, as a percentage of the reward. Change in one place. */
    const val COMMISSION_PERCENT = 10
    const val MIN_REWARD = 50

    fun commission(reward: Int): Int = reward * COMMISSION_PERCENT / 100
    fun helperPayout(reward: Int): Int = reward - commission(reward)
}

object KarachiAreas {
    val all = listOf(
        "Gulshan-e-Iqbal", "Gulistan-e-Jauhar", "North Nazimabad", "Nazimabad",
        "Saddar", "Clifton", "DHA", "Korangi", "Malir", "Landhi",
        "Federal B Area", "North Karachi", "Orangi Town", "PECHS", "Bahadurabad",
        "Johar Mor", "Surjani Town", "Gulshan-e-Maymar"
    )
}
