package com.irfan.kidsvirtualworld.story

import com.irfan.kidsvirtualworld.world.Places.BARI
import com.irfan.kidsvirtualworld.world.Places.GARDEN
import com.irfan.kidsvirtualworld.world.Places.MARKET
import com.irfan.kidsvirtualworld.world.Places.PLAYGROUND
import com.irfan.kidsvirtualworld.world.Places.POND
import com.irfan.kidsvirtualworld.world.Places.SCHOOL

/** A dialogue line with an emotion tag. */
data class EmoLine(val emotion: Emotion, val text: String)

/** One season (পর্ব) of the story: 50 days sharing the same setting and goal. */
data class Season(
    val index: Int,
    val titleEn: String,
    val titleBn: String,
    val thingEn: String,
    val thingBn: String,
    val goalEn: String,
    val goalBn: String,
    val places: List<String>
)

/**
 * One learning theme for a day.
 * open = the wish or the problem, reply = the friend's reaction,
 * turn = the change of heart, resolve = the happy ending.
 * Every line is first person and speaker-neutral, so any character can say it.
 */
data class Theme(
    val en: String,
    val bn: String,
    val learningEn: String,
    val learningBn: String,
    val open: List<EmoLine>,
    val reply: List<EmoLine>,
    val turn: List<EmoLine>,
    val resolve: List<EmoLine>
)

data class HelperLine(val characterId: String, val line: EmoLine)

object StoryContent {

    const val SEASON_LENGTH = 50
    const val SEASON_COUNT = 20
    const val TOTAL_STEPS = SEASON_LENGTH * SEASON_COUNT

    val seasons: List<Season> = listOf(
        Season(1, "Mango Season", "মিষ্টি আমের মৌসুম", "mangoes", "আম",
            "Collect mangoes for the village fair and keep every one safe.",
            "গ্রামের মেলার জন্য আম জোগাড় করা আর প্রতিটা আম নিরাপদে রাখা।",
            listOf(GARDEN, BARI, MARKET, PLAYGROUND, SCHOOL, POND)),
        Season(2, "The Kite Festival", "ঘুড়ির উৎসব", "kites", "ঘুড়ি",
            "Make a strong kite and fly it high over the playground.",
            "শক্ত একটা ঘুড়ি বানিয়ে খেলার মাঠের ওপর দিয়ে অনেক উঁচুতে ওড়ানো।",
            listOf(PLAYGROUND, BARI, GARDEN, MARKET, SCHOOL, POND)),
        Season(3, "Ducks of the Pond", "পুকুরের হাঁস", "ducks", "হাঁস",
            "Count the ducks, find the lost duckling, and bring it home.",
            "হাঁস গুনে হারানো হাঁসছানাকে খুঁজে ঘরে ফিরিয়ে আনা।",
            listOf(POND, GARDEN, BARI, MARKET, PLAYGROUND, SCHOOL)),
        Season(4, "Rainy Days", "বৃষ্টির দিন", "rain clouds", "বৃষ্টির মেঘ",
            "Help the villagers get ready for the big rain.",
            "বড় বৃষ্টির জন্য গ্রামের মানুষকে প্রস্তুত করতে সাহায্য করা।",
            listOf(BARI, SCHOOL, MARKET, POND, GARDEN, PLAYGROUND)),
        Season(5, "The Book Box", "বইয়ের বাক্স", "books", "বই",
            "Sort the new books and share them with every child.",
            "নতুন বইগুলো সাজিয়ে গ্রামের সব শিশুর সাথে ভাগ করে নেওয়া।",
            listOf(SCHOOL, BARI, GARDEN, POND, MARKET, PLAYGROUND)),
        Season(6, "Market Day", "বাজারের দিন", "fresh vegetables", "তাজা সবজি",
            "Help Rahim Chacha set up his stall and sell honestly.",
            "রহিম চাচার দোকান সাজাতে সাহায্য করা আর সৎভাবে বেচাকেনা করা।",
            listOf(MARKET, BARI, GARDEN, PLAYGROUND, SCHOOL, POND)),
        Season(7, "The Flower Garden", "ফুলের বাগান", "flowers", "ফুল",
            "Water the flowers and make the garden bloom again.",
            "ফুলে জল দিয়ে বাগানকে আবার ফুটিয়ে তোলা।",
            listOf(GARDEN, BARI, POND, MARKET, PLAYGROUND, SCHOOL)),
        Season(8, "The Lost Kitten", "হারানো বিড়ালছানা", "the little kitten", "ছোট বিড়ালছানা",
            "Find the lost kitten and return it to its mother.",
            "হারানো বিড়ালছানাকে খুঁজে মায়ের কাছে ফিরিয়ে দেওয়া।",
            listOf(BARI, GARDEN, MARKET, SCHOOL, PLAYGROUND, POND)),
        Season(9, "Village Fair", "গ্রামের মেলা", "sweets and toys", "মিষ্টি আর খেলনা",
            "Plan the village fair and make every child smile.",
            "গ্রামের মেলা সাজানো আর সব শিশুর মুখে হাসি ফোটানো।",
            listOf(PLAYGROUND, MARKET, GARDEN, BARI, SCHOOL, POND)),
        Season(10, "The New Student", "নতুন ছাত্র", "the new student", "নতুন ছাত্র",
            "Welcome the new student and help him feel at home.",
            "নতুন ছাত্রকে স্বাগত জানানো আর তাকে আপন করে নেওয়া।",
            listOf(SCHOOL, PLAYGROUND, BARI, GARDEN, MARKET, POND)),
        Season(11, "The Bamboo Flute", "বাঁশের বাঁশি", "the bamboo flute", "বাঁশের বাঁশি",
            "Find the missing bamboo flute before the evening song.",
            "সন্ধ্যার গানের আগে হারানো বাঁশের বাঁশি খুঁজে বের করা।",
            listOf(GARDEN, BARI, POND, PLAYGROUND, MARKET, SCHOOL)),
        Season(12, "Cooking Day", "রান্নার উৎসব", "hot pitha", "গরম পিঠা",
            "Cook pitha together and share it with the whole village.",
            "একসাথে পিঠা বানিয়ে পুরো গ্রামের সাথে ভাগ করে খাওয়া।",
            listOf(BARI, MARKET, GARDEN, SCHOOL, PLAYGROUND, POND)),
        Season(13, "Stargazing Night", "তারা দেখার রাত", "the bright stars", "জ্বলজ্বলে তারা",
            "Learn the names of the stars and watch the sky together.",
            "তারাগুলোর নাম শেখা আর একসাথে আকাশ দেখা।",
            listOf(PLAYGROUND, BARI, POND, GARDEN, SCHOOL, MARKET)),
        Season(14, "Tree Planting Day", "গাছ লাগানোর দিন", "small saplings", "ছোট চারা গাছ",
            "Plant new trees and promise to water them every day.",
            "নতুন গাছ লাগানো আর রোজ জল দেওয়ার প্রতিশ্রুতি দেওয়া।",
            listOf(GARDEN, SCHOOL, BARI, PLAYGROUND, POND, MARKET)),
        Season(15, "The River Boat", "নদীর নৌকা", "the little boat", "ছোট্ট নৌকা",
            "Fix the little boat and row safely to the other bank.",
            "ছোট্ট নৌকা সারিয়ে নিরাপদে ওপারে পৌঁছানো।",
            listOf(POND, PLAYGROUND, MARKET, BARI, GARDEN, SCHOOL)),
        Season(16, "The Letter", "চিঠির খাম", "the lost letter", "হারানো চিঠি",
            "Deliver the lost letter to the right person in the village.",
            "হারানো চিঠিটা গ্রামের সঠিক মানুষের কাছে পৌঁছে দেওয়া।",
            listOf(BARI, MARKET, SCHOOL, PLAYGROUND, GARDEN, POND)),
        Season(17, "Winter Birds", "শীতের পাখি", "little birds", "ছোট পাখি",
            "Feed the winter birds and build them a warm nest box.",
            "শীতের পাখিদের খাবার দেওয়া আর তাদের জন্য উষ্ণ বাসা বানানো।",
            listOf(GARDEN, BARI, POND, PLAYGROUND, SCHOOL, MARKET)),
        Season(18, "Games on the Field", "মাঠের খেলা", "the football", "ফুটবল",
            "Make a fair team and play the best match of the year.",
            "ন্যায্য দল বানিয়ে বছরের সেরা খেলাটা খেলা।",
            listOf(PLAYGROUND, SCHOOL, GARDEN, BARI, MARKET, POND)),
        Season(19, "Rainbow After Rain", "বৃষ্টির পরে রংধনু", "the rainbow", "রংধনু",
            "Find all seven colours and paint the village wall with them.",
            "সাত রং খুঁজে বের করে গ্রামের দেয়ালে সেগুলো আঁকা।",
            listOf(POND, GARDEN, PLAYGROUND, BARI, SCHOOL, MARKET)),
        Season(20, "The Festival of Lamps", "প্রদীপের উৎসব", "the little lamps", "ছোট্ট প্রদীপ",
            "Light lamps for the last festival and thank everyone in the village.",
            "শেষ উৎসবে প্রদীপ জ্বালানো আর গ্রামের সবাইকে ধন্যবাদ দেওয়া।",
            listOf(BARI, SCHOOL, GARDEN, PLAYGROUND, POND, MARKET))
    )

    val themes: List<Theme> = listOf(
        Theme(
            "Sharing", "ভাগ করে নেওয়া",
            "Sharing makes a small joy grow big.",
            "ভাগ করে দিলে ছোট আনন্দ বড় হয়ে যায়।",
            listOf(
                EmoLine(Emotion.EXCITED, "Look at all these! I want to keep every single one for myself."),
                EmoLine(Emotion.HAPPY, "I got so many today! I will not give any of them away.")
            ),
            listOf(
                EmoLine(Emotion.SAD, "Oh no. That makes me feel left out and a little sad."),
                EmoLine(Emotion.SURPRISED, "Really? Not even one tiny piece for your friend?")
            ),
            listOf(
                EmoLine(Emotion.KIND, "Wait. If I share, everyone can smile with me."),
                EmoLine(Emotion.HAPPY, "You know what? A friend's smile is worth more than things.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "Here, take some! Sharing feels even better than keeping."),
                EmoLine(Emotion.EXCITED, "Come on, everybody! Let us share and enjoy together!")
            )
        ),
        Theme(
            "Honesty", "সততা",
            "Telling the truth makes your heart light and strong.",
            "সত্যি কথা বললে মন হালকা আর সাহসী হয়।",
            listOf(
                EmoLine(Emotion.SAD, "I broke it by mistake, and I am afraid to tell anyone."),
                EmoLine(Emotion.SCARED, "If I say I did it, everyone will be angry with me.")
            ),
            listOf(
                EmoLine(Emotion.KIND, "A true friend tells the truth, even when it is hard."),
                EmoLine(Emotion.CALM, "Take a deep breath. The truth is always the best way.")
            ),
            listOf(
                EmoLine(Emotion.SAD, "I feel heavy inside when I hide my mistake."),
                EmoLine(Emotion.SCARED, "But what if they do not forgive me?")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "I did it, and I am sorry. I will fix it too!"),
                EmoLine(Emotion.KIND, "Thank you for telling the truth. We can fix this together.")
            )
        ),
        Theme(
            "Courage", "সাহস",
            "Courage means trying even when your knees shake.",
            "সাহস মানে হাঁটু কাঁপলেও চেষ্টা করে যাওয়া।",
            listOf(
                EmoLine(Emotion.SCARED, "What if I fall? I do not want to try at all."),
                EmoLine(Emotion.SAD, "I am too small. I can never do that.")
            ),
            listOf(
                EmoLine(Emotion.KIND, "I will stand beside you. You are not alone."),
                EmoLine(Emotion.HAPPY, "Take one small step. Then take one more.")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "You really think I can do it?"),
                EmoLine(Emotion.CALM, "Maybe I can try just one little time.")
            ),
            listOf(
                EmoLine(Emotion.EXCITED, "I did it! I was scared, but I tried!"),
                EmoLine(Emotion.HAPPY, "That was not so bad. Let us try it again together!")
            )
        ),
        Theme(
            "Kindness", "দয়া",
            "A kind word can warm a cold day.",
            "একটা ভালোবাসার কথা ঠান্ডা দিনকেও উষ্ণ করে দেয়।",
            listOf(
                EmoLine(Emotion.SAD, "Nobody is talking to me today. I feel very lonely."),
                EmoLine(Emotion.KIND, "That little one looks hungry and cold.")
            ),
            listOf(
                EmoLine(Emotion.KIND, "Come and sit with us. We are happy to have you."),
                EmoLine(Emotion.HAPPY, "Here, you can have mine. I do not need it.")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "You would really do that for me?"),
                EmoLine(Emotion.KIND, "I did not know a small act could mean so much.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "Thank you! You are a true friend."),
                EmoLine(Emotion.KIND, "Now we are all warm and happy together.")
            )
        ),
        Theme(
            "Teamwork", "দলবদ্ধতা",
            "Together we can do more than alone.",
            "একসাথে মিলে কঠিন কাজও সহজ হয়ে যায়।",
            listOf(
                EmoLine(Emotion.SAD, "This work is too big. I cannot finish it alone."),
                EmoLine(Emotion.EXCITED, "I want to do all of it by myself, right now!")
            ),
            listOf(
                EmoLine(Emotion.KIND, "Let us do it together. Many hands make it light."),
                EmoLine(Emotion.HAPPY, "You take that side, and I will take this side.")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "Oh! With your help it is already half done."),
                EmoLine(Emotion.HAPPY, "Working together is much more fun.")
            ),
            listOf(
                EmoLine(Emotion.EXCITED, "We did it! Teamwork is the best!"),
                EmoLine(Emotion.HAPPY, "Hooray for our team! Let us do a happy dance.")
            )
        ),
        Theme(
            "Curiosity", "কৌতূহল",
            "Every question opens a new door.",
            "প্রতিটা প্রশ্ন একটা নতুন দরজা খুলে দেয়।",
            listOf(
                EmoLine(Emotion.SURPRISED, "Why is it like this? I want to know everything!"),
                EmoLine(Emotion.EXCITED, "Look, look! Something strange is happening over there.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "What a good question! Let us find the answer together."),
                EmoLine(Emotion.CALM, "If we look closely, we may learn something new.")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "Oh, so that is how it works!"),
                EmoLine(Emotion.EXCITED, "I never knew that before. Let us look even closer.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "Now I understand it! Asking questions is fun."),
                EmoLine(Emotion.EXCITED, "Let us tell everyone what we found out!")
            )
        ),
        Theme(
            "Patience", "ধৈর্য",
            "Good things come to those who wait calmly.",
            "ধৈর্য ধরে অপেক্ষা করলে ভালো ফল পাওয়া যায়।",
            listOf(
                EmoLine(Emotion.SAD, "It is taking so long! I cannot wait any more."),
                EmoLine(Emotion.EXCITED, "I want it right now, right this minute!")
            ),
            listOf(
                EmoLine(Emotion.CALM, "Slow and steady wins the race. Let us breathe and wait."),
                EmoLine(Emotion.KIND, "Good things take a little time, like a seed growing.")
            ),
            listOf(
                EmoLine(Emotion.CALM, "Okay. I will take a deep breath and wait."),
                EmoLine(Emotion.SURPRISED, "Oh, look! It is almost ready.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "It was worth the wait! Thank you for helping me be patient."),
                EmoLine(Emotion.KIND, "Waiting is hard, but now I am so happy.")
            )
        ),
        Theme(
            "Respect", "সম্মান",
            "Respect makes everyone feel valued.",
            "সম্মান দিলে সবাই নিজেকে মূল্যবান মনে করে।",
            listOf(
                EmoLine(Emotion.SAD, "I was rude to my friend, and now I feel bad."),
                EmoLine(Emotion.SURPRISED, "Why do I have to listen to others?")
            ),
            listOf(
                EmoLine(Emotion.KIND, "Everyone has feelings. Speak to others the way you want to be spoken to."),
                EmoLine(Emotion.CALM, "Listen first, then speak. Everyone deserves that.")
            ),
            listOf(
                EmoLine(Emotion.SAD, "I did not think about how my friend felt."),
                EmoLine(Emotion.KIND, "I should say sorry and listen better next time.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "I am sorry for being rude. Forgive me, please."),
                EmoLine(Emotion.KIND, "Thank you for listening. We are friends again.")
            )
        ),
        Theme(
            "Helping", "সাহায্য করা",
            "When we help others, we help ourselves too.",
            "অন্যকে সাহায্য করলে নিজেরও উপকার হয়।",
            listOf(
                EmoLine(Emotion.SAD, "Nobody is helping me, and I cannot do this alone."),
                EmoLine(Emotion.SCARED, "Oh no! Who will help me now?")
            ),
            listOf(
                EmoLine(Emotion.KIND, "I can help you. Show me what to do."),
                EmoLine(Emotion.HAPPY, "Do not worry. Let us fix this together.")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "You are helping me? Just like that?"),
                EmoLine(Emotion.HAPPY, "It is so easy when someone helps.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "Thank you, my friend. I will help you next time too."),
                EmoLine(Emotion.KIND, "Helping feels so good. Let us help someone else now.")
            )
        ),
        Theme(
            "Saving Water", "জল বাঁচানো",
            "Every drop of water is a little treasure.",
            "জলের প্রতিটা ফোঁটা একটু একটু করে সম্পদ।",
            listOf(
                EmoLine(Emotion.SAD, "The tap is running and the water is being wasted."),
                EmoLine(Emotion.SURPRISED, "The pond looks so small today. Where did the water go?")
            ),
            listOf(
                EmoLine(Emotion.CALM, "Close the tap. Every drop is precious."),
                EmoLine(Emotion.KIND, "We must save water for the trees and the birds.")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "Oh, I left the tap open! I am so sorry."),
                EmoLine(Emotion.KIND, "If we all save a little, there will be plenty.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "I closed the tap! The water is saved."),
                EmoLine(Emotion.EXCITED, "Let us tell everyone to save water!")
            )
        ),
        Theme(
            "Cleanliness", "পরিচ্ছন্নতা",
            "A clean place makes a happy mind.",
            "পরিষ্কার জায়গা মনে আনন্দ আনে।",
            listOf(
                EmoLine(Emotion.SAD, "This place is so messy. I cannot find anything."),
                EmoLine(Emotion.SURPRISED, "Who left all this rubbish here?")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "Let us clean it together. It will be quick."),
                EmoLine(Emotion.KIND, "We can put the rubbish in the bin.")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "Wow, it looks so much better already!"),
                EmoLine(Emotion.HAPPY, "A clean place feels so nice.")
            ),
            listOf(
                EmoLine(Emotion.EXCITED, "We cleaned it all up! What a beautiful place!"),
                EmoLine(Emotion.HAPPY, "Now everything is clean and tidy. Well done, everyone!")
            )
        ),
        Theme(
            "Friendship", "বন্ধুত্ব",
            "A good friend is a treasure for life.",
            "ভালো বন্ধু সারা জীবনের সম্পদ।",
            listOf(
                EmoLine(Emotion.SAD, "My friend is angry with me, and I do not know why."),
                EmoLine(Emotion.SCARED, "What if nobody wants to be my friend?")
            ),
            listOf(
                EmoLine(Emotion.KIND, "Friends talk and listen. Let us sort it out."),
                EmoLine(Emotion.HAPPY, "I will be your friend. Come, let us play.")
            ),
            listOf(
                EmoLine(Emotion.SAD, "I think I hurt my friend's feelings."),
                EmoLine(Emotion.KIND, "I should say sorry and listen to my friend.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "I am sorry, friend. Let us be friends forever!"),
                EmoLine(Emotion.EXCITED, "Friends again! Let us go and play together!")
            )
        ),
        Theme(
            "Listening", "মন দিয়ে শোনা",
            "Listening helps you learn and makes others happy.",
            "মন দিয়ে শুনলে শেখা হয় আর অন্যরাও খুশি হয়।",
            listOf(
                EmoLine(Emotion.SAD, "Nobody listens to me. Everyone talks over me."),
                EmoLine(Emotion.EXCITED, "Wait, wait! I want to say something!")
            ),
            listOf(
                EmoLine(Emotion.KIND, "I am listening. Please tell me slowly."),
                EmoLine(Emotion.CALM, "Let us be quiet and listen to our friend.")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "Oh, I was not listening before. Now I understand."),
                EmoLine(Emotion.HAPPY, "You listened to me! Thank you.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "Now I hear you clearly. That is a great idea!"),
                EmoLine(Emotion.KIND, "Listening is a gift we can give to anyone.")
            )
        ),
        Theme(
            "Saying Sorry", "ক্ষমা চাওয়া",
            "Saying sorry takes a strong and gentle heart.",
            "ক্ষমা চাইতে সাহসী আর কোমল মন দরকার।",
            listOf(
                EmoLine(Emotion.SAD, "I said something mean, and it hurt my friend."),
                EmoLine(Emotion.SCARED, "I know I was wrong, but I am afraid to say sorry.")
            ),
            listOf(
                EmoLine(Emotion.KIND, "A brave heart says sorry, and a kind heart forgives."),
                EmoLine(Emotion.KIND, "One small sorry can fix a big problem.")
            ),
            listOf(
                EmoLine(Emotion.SAD, "I do not want my friend to be sad because of me."),
                EmoLine(Emotion.CALM, "Okay. I will say sorry from my heart.")
            ),
            listOf(
                EmoLine(Emotion.KIND, "I am truly sorry. Please forgive me."),
                EmoLine(Emotion.HAPPY, "I forgive you! Thank you for saying sorry.")
            )
        ),
        Theme(
            "Nature", "প্রকৃতি",
            "Nature is full of wonders if we look closely.",
            "খুঁটিয়ে দেখলে প্রকৃতিতে নানা রকম আশ্চর্য পাওয়া যায়।",
            listOf(
                EmoLine(Emotion.SURPRISED, "A butterfly is sitting right on this leaf!"),
                EmoLine(Emotion.EXCITED, "Look at the tiny eggs under this leaf!")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "Nature has so many surprises. Let us watch quietly."),
                EmoLine(Emotion.KIND, "We must not touch the nest. The birds live there.")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "Oh, the butterfly drinks sweet juice from the flower."),
                EmoLine(Emotion.HAPPY, "Everything in nature has its own job.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "We saw so many amazing things today!"),
                EmoLine(Emotion.KIND, "Let us keep nature safe and beautiful.")
            )
        ),
        Theme(
            "Saving Money", "সঞ্চয়",
            "A little saved every day becomes a big help one day.",
            "প্রতিদিন অল্প অল্প জমিয়ে রাখলে একদিন বড় সাহায্য হয়।",
            listOf(
                EmoLine(Emotion.EXCITED, "I want to buy everything in the shop!"),
                EmoLine(Emotion.SAD, "I spent all my coins, and now I have nothing.")
            ),
            listOf(
                EmoLine(Emotion.CALM, "Save a little today for tomorrow."),
                EmoLine(Emotion.KIND, "Think first. Do you really need it?")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "Oh! If I save my coins, I can buy something better later."),
                EmoLine(Emotion.CALM, "Maybe I do not need that toy today.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "I put a coin in my bank today!"),
                EmoLine(Emotion.EXCITED, "Look at my savings grow! I will save more.")
            )
        ),
        Theme(
            "Health", "সুস্থতা",
            "Good food and play keep your body strong.",
            "ভালো খাবার আর খেলাধুলা শরীরকে শক্ত রাখে।",
            listOf(
                EmoLine(Emotion.SAD, "I feel weak and tired today."),
                EmoLine(Emotion.SCARED, "I do not want to eat vegetables at all.")
            ),
            listOf(
                EmoLine(Emotion.KIND, "Eat your vegetables and drink water. You will feel strong."),
                EmoLine(Emotion.HAPPY, "Come, let us run and play outside in the sun.")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "Really? Vegetables make me strong?"),
                EmoLine(Emotion.HAPPY, "Playing outside is so much fun!")
            ),
            listOf(
                EmoLine(Emotion.EXCITED, "I feel strong and full of energy now!"),
                EmoLine(Emotion.HAPPY, "Good food, clean water, and play. I feel great!")
            )
        ),
        Theme(
            "Time", "সময়",
            "Doing things on time keeps us calm and ready.",
            "সময়মতো কাজ করলে মন শান্ত আর প্রস্তুত থাকে।",
            listOf(
                EmoLine(Emotion.SCARED, "Oh no! I am late again. What will I do?"),
                EmoLine(Emotion.SAD, "I always miss the morning fun because I am late.")
            ),
            listOf(
                EmoLine(Emotion.CALM, "Start a little early, and you will never hurry."),
                EmoLine(Emotion.KIND, "Let us make a small plan for tomorrow.")
            ),
            listOf(
                EmoLine(Emotion.SURPRISED, "If I wake up early, I have time for everything!"),
                EmoLine(Emotion.HAPPY, "I finished my work before the bell rang!")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "I was on time today! It feels so good."),
                EmoLine(Emotion.EXCITED, "Let us make a plan again tomorrow!")
            )
        ),
        Theme(
            "Forgiveness", "ক্ষমা",
            "Forgiving a friend makes your heart light.",
            "বন্ধুকে ক্ষমা করলে মন হালকা হয়ে যায়।",
            listOf(
                EmoLine(Emotion.SAD, "My friend broke my favourite thing, and I am very angry."),
                EmoLine(Emotion.EXCITED, "I am so angry! I will never talk to my friend again.")
            ),
            listOf(
                EmoLine(Emotion.KIND, "Being angry is okay. But let us talk about it."),
                EmoLine(Emotion.CALM, "Your friend feels sorry. Everyone makes mistakes.")
            ),
            listOf(
                EmoLine(Emotion.SAD, "I miss playing with my friend."),
                EmoLine(Emotion.KIND, "Maybe my friend did not mean to do it.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "I forgive you. Let us play together again."),
                EmoLine(Emotion.KIND, "Thank you for saying you are sorry. Friends again!")
            )
        ),
        Theme(
            "Gratitude", "কৃতজ্ঞতা",
            "Saying thank you makes everyone smile.",
            "ধন্যবাদ বললে সবাই খুশি হয়।",
            listOf(
                EmoLine(Emotion.CALM, "Everyone here does so much for us, every single day."),
                EmoLine(Emotion.SAD, "I forgot to thank my friend for helping me.")
            ),
            listOf(
                EmoLine(Emotion.KIND, "A simple thank you means a lot to people."),
                EmoLine(Emotion.HAPPY, "Let us thank everyone who helps us.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "I want to say thank you to all of my friends."),
                EmoLine(Emotion.KIND, "Even small help deserves a big thank you.")
            ),
            listOf(
                EmoLine(Emotion.HAPPY, "Thank you so much! You are the best!"),
                EmoLine(Emotion.EXCITED, "Thank you, everyone! What a wonderful day!")
            )
        )
    )

    /** Opening lines of the narrator (scene 1). */
    val narratorOpenings: List<EmoLine> = listOf(
        EmoLine(Emotion.HAPPY, "Hello, little friends! Welcome back to {village}."),
        EmoLine(Emotion.CALM, "Good morning, children! The sun is shining over {village}."),
        EmoLine(Emotion.EXCITED, "What a wonderful day it is in {village}!"),
        EmoLine(Emotion.HAPPY, "Listen, listen! A new story is starting in {village}."),
        EmoLine(Emotion.CALM, "The birds are singing sweetly in {village} today."),
        EmoLine(Emotion.HAPPY, "Another happy morning begins in {village}."),
        EmoLine(Emotion.EXCITED, "Gather round, children! {village} is waking up."),
        EmoLine(Emotion.KIND, "Look at the sky! It is a beautiful day in {village}.")
    )

    /** Middle line of the narrator's opening (scene 1). */
    val narratorOpeningMiddles: List<String> = listOf(
        "This is day {day} of {seasonEn}.",
        "Day {day} of {seasonEn} begins now.",
        "Welcome to day {day} of {seasonEn}.",
        "Our story of {seasonEn} continues on day {day}."
    )

    /** Closing lines of the narrator (last scene). */
    val narratorClosings: List<EmoLine> = listOf(
        EmoLine(Emotion.KIND, "What a lovely ending! Remember this: {learningEn}"),
        EmoLine(Emotion.HAPPY, "Well done, my dears! Always remember: {learningEn}"),
        EmoLine(Emotion.KIND, "And so the day ends happily. {learningEn}"),
        EmoLine(Emotion.EXCITED, "A big clap for our friends! {learningEn}"),
        EmoLine(Emotion.CALM, "That was a wonderful story. {learningEn}")
    )

    /** Farewell line of the narrator (last scene). */
    val narratorFarewells: List<String> = listOf(
        "See you tomorrow in {village}!",
        "Goodbye for now, and keep smiling!",
        "Take care, little friends!",
        "Sweet dreams, and see you tomorrow!"
    )

    /** Helper lines for the extra character in 6-scene steps. */
    val helperLines: List<HelperLine> = listOf(
        HelperLine("dadi", EmoLine(Emotion.KIND, "Do not worry, my little ones. Every problem has a small key.")),
        HelperLine("dadi", EmoLine(Emotion.HAPPY, "Come closer, dears. Let me tell you a little secret.")),
        HelperLine("dadi", EmoLine(Emotion.KIND, "Slow and steady, my child. Good things take a little time.")),
        HelperLine("dadi", EmoLine(Emotion.HAPPY, "You are growing up so well. Dadi is proud of you.")),
        HelperLine("rahim", EmoLine(Emotion.HAPPY, "Salaam, little friends! Can I help you with that?")),
        HelperLine("rahim", EmoLine(Emotion.KIND, "A good friend is worth more than gold.")),
        HelperLine("rahim", EmoLine(Emotion.HAPPY, "I have an idea, and it is a very good one!")),
        HelperLine("rahim", EmoLine(Emotion.CALM, "Think a little, then act. That is the way."))
    )
}
