package com.irfan.kidsvirtualworld.world

/** How a character's voice is tuned. Pitch/rate are the neutral (calm) values. */
data class VoiceProfile(
    val basePitch: Float,
    val baseRate: Float,
    /** Narrator prefers a second English voice when the phone has one. */
    val preferSecondVoice: Boolean = false
)

data class CharacterLook(
    val kind: Int = LookKind.HUMAN,
    val skin: Int = 0xFFF2C29B.toInt(),
    val hair: Int = 0xFF2B1B12.toInt(),
    val shirt: Int = 0xFFFFD23F.toInt(),
    val pants: Int = 0xFF3E6FB0.toInt(),
    val accent: Int = 0xFFE5533D.toInt(),
    val hairStyle: Int = HairStyle.SHORT,
    val hat: Int = HatStyle.NONE,
    val glasses: Boolean = false,
    val beard: Boolean = false,
    val moustache: Boolean = false,
    val saree: Boolean = false,
    val robe: Boolean = false,
    val bodyScale: Float = 1f
)

object LookKind {
    const val HUMAN = 0
    const val DOG = 1
    const val PARROT = 2
}

object HairStyle {
    const val SHORT = 0
    const val BUNS = 1
    const val LONG = 2
    const val BUN = 3
    const val CURLY = 4
}

object HatStyle {
    const val NONE = 0
    const val CAP = 1
    const val TUPI = 2
    const val TURBAN = 3
}

data class Character(
    val id: String,
    val name: String,
    val bnName: String,
    val bnRole: String,
    val personalityBn: String,
    val sampleLine: String,
    val voice: VoiceProfile,
    val look: CharacterLook
)

/** The cast of Rongdhonu Village. All speech is in English, all UI labels are in Bengali. */
object Characters {

    const val NARRATOR = "narrator"
    const val TOMMY = "tommy"
    const val LILY = "lily"
    const val MAYA = "maya"
    const val ROCKY = "rocky"
    const val DADI = "dadi"
    const val RAHIM = "rahim"
    const val BENU = "benu"

    val narrator = Character(
        id = NARRATOR,
        name = "Narrator",
        bnName = "গল্পকথক",
        bnRole = "গল্পের কথক",
        personalityBn = "শান্ত, উষ্ণ গলায় গল্পের শুরু আর শেষ বলেন। প্রতিদিনের শিক্ষাটা তিনিই মনে করিয়ে দেন।",
        sampleLine = "Hello, little friends! Welcome to Rongdhonu Village.",
        voice = VoiceProfile(basePitch = 0.62f, baseRate = 0.86f, preferSecondVoice = true),
        look = CharacterLook(
            skin = 0xFFE8B98F.toInt(),
            hair = 0xFFF4F1EA.toInt(),
            shirt = 0xFF6C4AB6.toInt(),
            pants = 0xFF3B2A6B.toInt(),
            accent = 0xFFFFC83D.toInt(),
            hairStyle = HairStyle.SHORT,
            hat = HatStyle.TURBAN,
            beard = true,
            robe = true,
            bodyScale = 1.04f
        )
    )

    val tommy = Character(
        id = TOMMY,
        name = "Tommy",
        bnName = "টমি",
        bnRole = "৮ বছরের চটপটে ছেলে",
        personalityBn = "সাহসী আর কৌতূহলী। সবকিছু জানতে চায়, আর বিপদে সবার আগে এগিয়ে যায়।",
        sampleLine = "Come on, everybody! Let us play by the pond!",
        voice = VoiceProfile(basePitch = 1.45f, baseRate = 1.02f),
        look = CharacterLook(
            skin = 0xFFF2C29B.toInt(),
            hair = 0xFF3B2416.toInt(),
            shirt = 0xFFFFD23F.toInt(),
            pants = 0xFF3E6FB0.toInt(),
            accent = 0xFFE5533D.toInt(),
            hairStyle = HairStyle.SHORT,
            hat = HatStyle.CAP
        )
    )

    val lily = Character(
        id = LILY,
        name = "Lily",
        bnName = "লিলি",
        bnRole = "৭ বছরের মিষ্টি মেয়ে",
        personalityBn = "দয়ালু আর মমতাময়ী। ফুল ভালোবাসে, আর বন্ধুর কষ্ট দেখলে সঙ্গে সঙ্গে পাশে দাঁড়ায়।",
        sampleLine = "Here, take this flower. It is for you!",
        voice = VoiceProfile(basePitch = 1.58f, baseRate = 0.98f),
        look = CharacterLook(
            skin = 0xFFF7CFAE.toInt(),
            hair = 0xFF2B1B12.toInt(),
            shirt = 0xFFFF7EB6.toInt(),
            pants = 0xFFFFE3F1.toInt(),
            accent = 0xFFE5533D.toInt(),
            hairStyle = HairStyle.BUNS
        )
    )

    val maya = Character(
        id = MAYA,
        name = "Maya",
        bnName = "মায়া",
        bnRole = "১১ বছরের বড় বোন",
        personalityBn = "বুদ্ধিমতী আর ধৈর্যশীল। পড়াশোনায় ভালো, আর সমস্যার সমাধান বের করতে ভালোবাসে।",
        sampleLine = "Think calmly. I am sure we can find a way.",
        voice = VoiceProfile(basePitch = 1.28f, baseRate = 1.05f),
        look = CharacterLook(
            skin = 0xFFEDBE96.toInt(),
            hair = 0xFF24160F.toInt(),
            shirt = 0xFF3FB27F.toInt(),
            pants = 0xFF2E7D5B.toInt(),
            accent = 0xFFFFC83D.toInt(),
            hairStyle = HairStyle.LONG,
            glasses = true,
            bodyScale = 1.08f
        )
    )

    val rocky = Character(
        id = ROCKY,
        name = "Rocky",
        bnName = "রকি",
        bnRole = "টমির পিলু কুকুরছানা",
        personalityBn = "দুষ্টু-মিষ্টি আর চঞ্চল। লাফানো, দৌড়ানো আর সবাইকে হাসানো তার কাজ।",
        sampleLine = "Woof! Woof! Let us run and play!",
        voice = VoiceProfile(basePitch = 1.72f, baseRate = 1.10f),
        look = CharacterLook(
            kind = LookKind.DOG,
            skin = 0xFFB97A4B.toInt(),
            hair = 0xFF8A5A33.toInt(),
            shirt = 0xFFE5533D.toInt(),
            pants = 0xFFFFFFFF.toInt(),
            accent = 0xFFE5533D.toInt(),
            bodyScale = 0.92f
        )
    )

    val dadi = Character(
        id = DADI,
        name = "Dadi",
        bnName = "দাদি",
        bnRole = "টমি আর লিলির দাদি",
        personalityBn = "নরম গলায় গল্প বলেন। ধৈর্য, ভালোবাসা আর সততা শেখান।",
        sampleLine = "Come here, my dears. Dadi will tell you a little secret.",
        voice = VoiceProfile(basePitch = 0.98f, baseRate = 0.92f),
        look = CharacterLook(
            skin = 0xFFE3B48C.toInt(),
            hair = 0xFFD9D9D9.toInt(),
            shirt = 0xFFFBF7EE.toInt(),
            pants = 0xFFE56B5D.toInt(),
            accent = 0xFFE5533D.toInt(),
            hairStyle = HairStyle.BUN,
            glasses = true,
            saree = true,
            bodyScale = 1.0f
        )
    )

    val rahim = Character(
        id = RAHIM,
        name = "Rahim Chacha",
        bnName = "রহিম চাচা",
        bnRole = "বাজারের দোকানি",
        personalityBn = "হাসিখুশি আর সৎ। সবার সাথে ভালো ব্যবহার করেন, আর ছোটদের খুব স্নেহ করেন।",
        sampleLine = "Salaam, little friends! Can I help you with that?",
        voice = VoiceProfile(basePitch = 0.78f, baseRate = 0.95f),
        look = CharacterLook(
            skin = 0xFFD9A273.toInt(),
            hair = 0xFF222222.toInt(),
            shirt = 0xFF2FA86A.toInt(),
            pants = 0xFFF5F0E1.toInt(),
            accent = 0xFFF5F0E1.toInt(),
            hairStyle = HairStyle.SHORT,
            hat = HatStyle.TUPI,
            moustache = true,
            bodyScale = 1.06f
        )
    )

    val benu = Character(
        id = BENU,
        name = "Benu",
        bnName = "বেনু",
        bnRole = "সবুজ টিয়া",
        personalityBn = "মজার আর একটু দুষ্টু। যা শোনে, তাই বড় গলায় বলে ফেরে।",
        sampleLine = "Squawk! Good morning! Good morning!",
        voice = VoiceProfile(basePitch = 1.80f, baseRate = 1.12f),
        look = CharacterLook(
            kind = LookKind.PARROT,
            skin = 0xFF3FBF5F.toInt(),
            hair = 0xFFFFD23F.toInt(),
            shirt = 0xFFFFC83D.toInt(),
            pants = 0xFFFF7A3D.toInt(),
            accent = 0xFFE5533D.toInt(),
            bodyScale = 0.9f
        )
    )

    val all: List<Character> = listOf(narrator, tommy, lily, maya, rocky, dadi, rahim, benu)

    /** The five friends who lead the dialogue scenes. */
    val kids: List<Character> = listOf(tommy, lily, maya, rocky, benu)

    private val byIdMap: Map<String, Character> = all.associateBy { it.id }

    fun byId(id: String): Character = byIdMap[id] ?: narrator
}
