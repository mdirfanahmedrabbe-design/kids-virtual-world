package com.irfan.kidsvirtualworld.world

/** A place in Rongdhonu Village. [id] is stored in step JSON. */
data class Place(
    val id: String,
    val nameEn: String,
    val nameBn: String,
    val descBn: String,
    val color: Long
)

object Places {
    const val VILLAGE_EN = "Rongdhonu Village"
    const val VILLAGE_BN = "রঙধনু গ্রাম"

    const val BARI = "bari"
    const val SCHOOL = "school"
    const val GARDEN = "garden"
    const val POND = "pond"
    const val MARKET = "market"
    const val PLAYGROUND = "playground"

    val all: List<Place> = listOf(
        Place(BARI, "Home", "বাড়ি", "মাটির ঘর, খোলা উঠান আর ছায়া দেওয়া আমগাছ।", 0xFFFFB74D),
        Place(SCHOOL, "School", "স্কুল", "ছোট্ট পাঠশালা। সাদা চকের বোর্ড আর ছাদের ওপর লাল পতাকা।", 0xFF64B5F6),
        Place(GARDEN, "Garden", "বাগান", "রঙিন ফুল, সবজির সারি আর প্রজাপতির খেলা।", 0xFF66BB6A),
        Place(POND, "Pond", "পুকুর", "পদ্মফুলের পুকুর। হাঁসেরা সাঁতার কাটে, মাছেরা লুকোচুরি খেলে।", 0xFF4DD0E1),
        Place(MARKET, "Market", "বাজার", "রহিম চাচার দোকান, রঙিন সবজির ঝুড়ি আর মিষ্টির পসরা।", 0xFFBA68C8),
        Place(PLAYGROUND, "Playground", "খেলার মাঠ", "বিশাল সবুজ মাঠ, দোলনা আর ফুটবল।", 0xFF9CCC65)
    )

    private val byIdMap: Map<String, Place> = all.associateBy { it.id }

    fun byId(id: String): Place = byIdMap[id] ?: all.first()
}
