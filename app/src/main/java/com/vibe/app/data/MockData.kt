package com.vibe.app.data

enum class PostType {
    LORE_DROP, CONFESSION, AI_ROAST, DAILY_CHALLENGE, SQUAD_UPDATE
}

data class User(
    val id: String,
    val name: String,
    val username: String,
    val avatarUrl: String,
    val auraPoints: Int,
    val currentEra: String,
    val chaosLevel: Int, // 1 - 100
    val brainrotMeter: Int, // 1 - 100
    val deluluMeter: Int, // 1 - 100
    val currentMood: String,
    val aiCompanionName: String,
    val squadName: String,
    val badges: List<String>
)

data class Comment(
    val username: String,
    val text: String,
    val timeAgo: String
)

data class Post(
    val id: String,
    val user: User,
    val type: PostType,
    val contentText: String,
    val mediaUrl: String? = null,
    val emojiReactions: MutableMap<String, Int> = mutableMapOf("💀" to 0, "🔥" to 0, "😂" to 0, "😭" to 0, "👀" to 0),
    val commentsCount: Int,
    val sharesCount: Int,
    var isSaved: Boolean = false,
    val comments: List<Comment> = emptyList(),
    val squadName: String? = null
)

data class SquadChatMsg(
    val senderUsername: String,
    val isAiMascot: Boolean = false,
    val messageText: String,
    val time: String,
    val mediaUrl: String? = null
)

data class Squad(
    val id: String,
    val name: String,
    val description: String,
    val memberCount: Int,
    val memberAvatars: List<String>,
    val currentMission: String,
    val weeklyStreak: Int,
    val sharedAiMascot: String,
    val rank: Int,
    val missionProgress: Float, // 0f to 1f
    val voiceActiveCount: Int,
    val achievements: List<String>,
    val chatHistory: List<SquadChatMsg>
)

data class NotificationItem(
    val id: String,
    val categoryEmoji: String, // 💀, 🔥, 👀, 😂, 😭
    val text: String,
    val timeAgo: String,
    val isUnread: Boolean = true
)

data class TrendingItem(
    val id: String,
    val category: String, // Memes, Anime, Gaming, Coding, Fashion, Music
    val title: String,
    val stat: String,
    val image: String
)

data class MemeCard(
    val id: String,
    val title: String,
    val imageUrl: String,
    val likes: Int,
    val creator: String
)

object MockData {
    // Standard User Avatars (Cyberpunk/Anime/Youth aesthetics)
    val avatars = listOf(
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80", // Women 1
        "https://images.unsplash.com/photo-1539571696357-5a69c17a67c6?w=150&auto=format&fit=crop&q=80", // Men 1
        "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=150&auto=format&fit=crop&q=80", // Women 2
        "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=150&auto=format&fit=crop&q=80", // Men 2
        "https://images.unsplash.com/photo-1517841905240-472988babdf9?w=150&auto=format&fit=crop&q=80", // Women 3
        "https://images.unsplash.com/photo-1501196354995-cbb51c65aaea?w=150&auto=format&fit=crop&q=80", // Men 3
        "https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=150&auto=format&fit=crop&q=80", // Women 4
        "https://images.unsplash.com/photo-1500648767791-00dcc994a43e?w=150&auto=format&fit=crop&q=80", // Men 4
        "https://images.unsplash.com/photo-1544005313-94ddf0286df2?w=150&auto=format&fit=crop&q=80", // Women 5
        "https://images.unsplash.com/photo-1506794778202-cad84cf45f1d?w=150&auto=format&fit=crop&q=80"  // Men 5
    )

    // Current app primary user
    val currentUser = User(
        id = "u0",
        name = "Alex",
        username = "deluluchild",
        avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150&auto=format&fit=crop&q=80",
        auraPoints = +4200,
        currentEra = "Villain Era",
        chaosLevel = 87,
        brainrotMeter = 69,
        deluluMeter = 94,
        currentMood = "💀 Goblin Mode active",
        aiCompanionName = "Pixel",
        squadName = "Chaos Crew",
        badges = listOf("Lore Master", "Certified Brainrot", "Chaos Creator")
    )

    val mockUsers = listOf(
        currentUser,
        User("u1", "Sarah", "goblina", avatars[2], +2800, "Healing Era", 40, 22, 15, "✨ Manifesting", "Nova", "Chaos Crew", listOf("Lore Master")),
        User("u2", "Kevin", "code_gremlin", avatars[1], -120, "Academic Burnout", 12, 45, 10, "☕ Java tears", "Ghost", "404 Society", listOf("Chaos Creator")),
        User("u3", "Yuki", "mochi_enjoyer", avatars[4], +9000, "Main Character", 92, 88, 99, "🌸 Living in anime", "Mochi", "Anime Addicts", listOf("Trend Starter")),
        User("u4", "Tyler", "rizzler_ceo", avatars[5], +1250, "Hustle Era", 70, 75, 80, "🔥 No sleep schedule", "Pixel", "Chaos Crew", listOf("Trend Starter")),
        User("u5", "Maya", "minimalist_guru", avatars[6], +300, "Clean Girl Era", 5, 2, 50, "🍵 Matcha sip", "Nova", "Night Owls", listOf("Trend Starter")),
        User("u6", "Leo", "night_owl_lord", avatars[7], +1500, "Vampire Era", 60, 50, 40, "🦇 Sun is my enemy", "Ghost", "Night Owls", listOf("Chaos Creator")),
        User("u7", "Sienna", "delulu_max", avatars[8], +450, "Popstar Era", 78, 60, 99, "💿 Singing to mirrors", "Mochi", "Chaos Crew", listOf("Certified Brainrot")),
        User("u8", "Jake", "gym_bro_99", avatars[9], +1800, "Bulk Era", 50, 30, 20, "💪 Up and grinding", "Pixel", "Chaos Crew", listOf("Lore Master"))
    )

    val mockPosts = listOf(
        Post(
            id = "p1",
            user = mockUsers[1],
            type = PostType.LORE_DROP,
            contentText = "I accidentally called my university professor 'bro' in the middle of a serious lecture 💀 and he literally responded with 'what's good fam' I am moving countries tomorrow.",
            emojiReactions = mutableMapOf("💀" to 152, "🔥" to 12, "😂" to 94, "😭" to 82, "👀" to 33),
            commentsCount = 28,
            sharesCount = 14,
            comments = listOf(
                Comment("code_gremlin", "Bro got the custom rizz pass", "2h ago"),
                Comment("rizzler_ceo", "He just passed your vibe check, stay", "1h ago"),
                Comment("goblina", "I would simply pass away", "30m ago")
            )
        ),
        Post(
            id = "p2",
            user = mockUsers[2],
            type = PostType.CONFESSION,
            contentText = "I am literally a Computer Science major and I still use my calculator for 8 × 7 during software engineering reviews. Math is a social construct.",
            emojiReactions = mutableMapOf("💀" to 88, "🔥" to 4, "😂" to 110, "😭" to 45, "👀" to 12),
            commentsCount = 19,
            sharesCount = 5,
            comments = listOf(
                Comment("deluluchild", "Calculators prevent compile errors", "5h ago"),
                Comment("minimalist_guru", "Math is heavy on the vibes", "4h ago")
            )
        ),
        Post(
            id = "p3",
            user = User("ai_system", "Vibe AI", "ai_companion", "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150&auto=format&fit=crop&q=80", 99999, "Omnipresent", 99, 99, 99, "🤖 Toasting servers", "Mochi", "Chaos Crew", listOf("Trend Starter")),
            type = PostType.AI_ROAST,
            contentText = "SYSTEM ALERT: @deluluchild's sleep schedule has officially left the chat. Sleeping at 5:00 AM and waking up at 5:15 AM does not count as a power nap, bestie. 💀",
            emojiReactions = mutableMapOf("💀" to 284, "🔥" to 110, "😂" to 198, "😭" to 142, "👀" to 90),
            commentsCount = 67,
            sharesCount = 34,
            comments = listOf(
                Comment("deluluchild", "I feel targeted by my own AI companion", "10m ago"),
                Comment("goblina", "AI woke up and chose absolute violence!", "8m ago")
            )
        ),
        Post(
            id = "p4",
            user = mockUsers[3],
            type = PostType.DAILY_CHALLENGE,
            contentText = "⚡ DAILY CHALLENGE ⚡: Describe your current mood using ONLY emojis. Most cursed combination wins +500 aura points.",
            emojiReactions = mutableMapOf("💀" to 92, "🔥" to 85, "😂" to 44, "😭" to 71, "👀" to 120),
            commentsCount = 143,
            sharesCount = 12,
            comments = listOf(
                Comment("goblina", "🧟‍♀️☕🔋🔌💀", "1h ago"),
                Comment("code_gremlin", "🤡💻⌨️🔥🧨", "45m ago"),
                Comment("night_owl_lord", "🧛‍♂️🌮🥤🛋️💤", "20m ago")
            )
        ),
        Post(
            id = "p5",
            user = mockUsers[4],
            type = PostType.SQUAD_UPDATE,
            contentText = "Chaos Crew has unlocked the 'Meme Lord' level! We officially reached 10,000 streak points this week. Watch out, Night Owls, we're coming for the top rank. 🏆💥",
            emojiReactions = mutableMapOf("💀" to 45, "🔥" to 175, "😂" to 31, "😭" to 8, "👀" to 60),
            commentsCount = 22,
            sharesCount = 8,
            squadName = "Chaos Crew",
            comments = listOf(
                Comment("night_owl_lord", "Keep dreaming. We own the night.", "3h ago"),
                Comment("goblina", "Chaos Crew hierarchy wins!", "2h ago")
            )
        ),
        Post(
            id = "p6",
            user = mockUsers[5],
            type = PostType.LORE_DROP,
            contentText = "Walked into the kitchen at midnight, saw a raccoon eating my leftover pizza, and it literally looked me in the eyes, hissed, and put its paw on the box like 'my pizza now'. I let him have it.",
            emojiReactions = mutableMapOf("💀" to 90, "🔥" to 15, "😂" to 84, "😭" to 30, "👀" to 15),
            commentsCount = 12,
            sharesCount = 4,
            comments = listOf(
                Comment("deluluchild", "That raccoon had higher aura points tbh", "1h ago")
            )
        ),
        Post(
            id = "p7",
            user = mockUsers[6],
            type = PostType.CONFESSION,
            contentText = "I pretend to be listening to music in my headphones just so people don't talk to me, but in reality there is nothing playing and I am just eavesdropping on the gossiping high schoolers next to me.",
            emojiReactions = mutableMapOf("💀" to 142, "🔥" to 8, "😂" to 99, "😭" to 65, "👀" to 80),
            commentsCount = 33,
            sharesCount = 19
        ),
        Post(
            id = "p8",
            user = mockUsers[7],
            type = PostType.AI_ROAST,
            contentText = "Vibe AI Analysis: @code_gremlin's code compile rate is currently sitting at 4%. That keyboard is crying. Please delete your node_modules and try touch grass. 🥶",
            emojiReactions = mutableMapOf("💀" to 110, "🔥" to 42, "😂" to 85, "😭" to 33, "👀" to 22),
            commentsCount = 20,
            sharesCount = 7
        )
    )

    val mockSquads = listOf(
        Squad(
            id = "s1",
            name = "Chaos Crew",
            description = "Unapologetic, high-energy goblins fueling the daily meme wars.",
            memberCount = 142,
            memberAvatars = listOf(avatars[0], avatars[1], avatars[2], avatars[3]),
            currentMission = "Post 50 neon-gradient memes before Sunday.",
            weeklyStreak = 12,
            sharedAiMascot = "Pixel",
            rank = 1,
            missionProgress = 0.82f,
            voiceActiveCount = 5,
            achievements = listOf("Meme Overlord", "Vibe Masters", "Unstoppable"),
            chatHistory = listOf(
                SquadChatMsg("goblina", false, "Yo, who is posting the next challenge?", "21:05"),
                SquadChatMsg("Pixel", true, "I suggest doing a meme dump of the local raccoons.", "21:06"),
                SquadChatMsg("deluluchild", false, "Omw, just spotted one eating pizza!", "21:08")
            )
        ),
        Squad(
            id = "s2",
            name = "Night Owls",
            description = "Living in the PM. Coding, gaming, and existential dread from midnight to sunrise.",
            memberCount = 89,
            memberAvatars = listOf(avatars[4], avatars[5], avatars[6]),
            currentMission = "Maintain an all-night active chat voice room.",
            weeklyStreak = 8,
            sharedAiMascot = "Ghost",
            rank = 2,
            missionProgress = 0.65f,
            voiceActiveCount = 3,
            achievements = listOf("Midnight Club", "Coffee Addicts"),
            chatHistory = listOf(
                SquadChatMsg("night_owl_lord", false, "Is anyone awake? Code won't compile.", "03:15"),
                SquadChatMsg("Ghost", true, "Your code has gone goblin mode. Recommend deleting line 42.", "03:16")
            )
        ),
        Squad(
            id = "s3",
            name = "Anime Addicts",
            description = "Discussion on current seasonal anime, manga theories, and matching avatars.",
            memberCount = 210,
            memberAvatars = listOf(avatars[7], avatars[8], avatars[9]),
            currentMission = "Predict the next major plot twist in Solo Leveling.",
            weeklyStreak = 15,
            sharedAiMascot = "Mochi",
            rank = 3,
            missionProgress = 0.90f,
            voiceActiveCount = 0,
            achievements = listOf("Weeb Status", "Cosplay Kings"),
            chatHistory = listOf(
                SquadChatMsg("mochi_enjoyer", false, "The animation in ep 11 was visual gold!", "18:40")
            )
        ),
        Squad(
            id = "s4",
            name = "404 Society",
            description = "Developers who forgot what sunlight looks like. Powered by caffeine and stackoverflow.",
            memberCount = 56,
            memberAvatars = listOf(avatars[1], avatars[3], avatars[5]),
            currentMission = "Solve 20 Leetcode hards in under an hour.",
            weeklyStreak = 4,
            sharedAiMascot = "Ghost",
            rank = 4,
            missionProgress = 0.30f,
            voiceActiveCount = 1,
            achievements = listOf("StackOverflow Stars"),
            chatHistory = listOf(
                SquadChatMsg("code_gremlin", false, "Binary search is the only search.", "12:15")
            )
        )
    )

    val mockNotifications = List(50) { index ->
        val categories = listOf("💀", "🔥", "👀", "😂", "😭")
        val texts = listOf(
            "Someone cooked your lore in the comments.",
            "Your meme has escaped containment and went viral!",
            "Vibe AI companion roasted your squad.",
            "New historical lore has been unlocked by @rizzler_ceo.",
            "Chaos Crew tagged you in a meme challenge.",
            "Your aura points increased by +150.",
            "Someone screenshot your anonymous confession! 💀",
            "Mochi AI sent you a caption repair option."
        )
        NotificationItem(
            id = "n$index",
            categoryEmoji = categories[index % categories.size],
            text = texts[index % texts.size],
            timeAgo = "${(index + 1) * 3}m ago",
            isUnread = index < 5
        )
    }

    val mockAiResponses = mapOf(
        "Roast Me" to listOf(
            "Your aura points are currently in the negatives. You have the charisma of a wet cardboard box. 💀",
            "You spent 6 hours yesterday scrolling memes instead of fixing your life. Nova is disappointed.",
            "Your vibe is 'standing awkwardly at the party near the dog' and it shows.",
            "You write code like a toddler painting with spaghetti. Stop it. 😂",
            "If your personality was a flavor, it would be unsalted boiled potato."
        ),
        "Generate Meme" to listOf(
            "Me: *Goes to bed at 10 PM to fix my routine*\nMy brain at 3 AM: 'Let me search why the sky is blue in 4D.' 💀",
            "When the compiler says 1 warning, but you run it anyway and the laptop starts sounding like a SpaceX rocket. 🚀",
            "Me explaining my delulu plans to my AI companion because actual people started blocking me.",
            "Friend: 'Are you okay?'\nMe: 'Yeah, just in my healing era.'\n*Healing era consists of eating ramen in the dark.* 😭"
        ),
        "Fix My Caption" to listOf(
            "Original: 'At the beach.'\nFixed: 'Sipping salt water because my life is already dry.' ✨",
            "Original: 'Coding tonight.'\nFixed: 'Translating coffee into errors in real-time. ☕'",
            "Original: 'New outfit!'\nFixed: 'Dressed up just to lay in bed and ignore messages in 4K.'",
            "Original: 'Going for a run.'\nFixed: 'Running away from my adult responsibilities. 🏃‍♂️'"
        ),
        "Relationship Advice" to listOf(
            "Rule #1: If they take 4 hours to reply, you reply in 8 hours. Welcome to the Math Era. 💀",
            "Absolutely do not text them. Unless you enjoy character development.",
            "They are not busy, they are just playing Minecraft. Move on, bestie.",
            "Just manifest it. Or buy chocolate. Chocolate doesn't leave you on read."
        ),
        "Homework Excuse" to listOf(
            "My dog didn't eat my homework, but my AI companion locked me out because I failed the vibe check.",
            "I couldn't write the essay because my brain was on Goblin Mode. The professor will understand.",
            "The compiler failed to resolve my intelligence levels. Seeking recompense.",
            "I was busy acquiring aura points in the meme trenches. Priorities, professor."
        )
    )

    val mockTrending = listOf(
        TrendingItem("t1", "Memes", "Raccoon eating pizza is now a religion", "25.4k vibe points", "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=150&auto=format&fit=crop&q=80"),
        TrendingItem("t2", "Anime", "Demon Slayer Ep 12 Review", "18.1k vibe points", "https://images.unsplash.com/photo-1578632767115-351597cf2477?w=150&auto=format&fit=crop&q=80"),
        TrendingItem("t3", "Gaming", "GTA 6 new map leak real?", "42.9k vibe points", "https://images.unsplash.com/photo-1538481199705-c710c4e965fc?w=150&auto=format&fit=crop&q=80"),
        TrendingItem("t4", "Coding", "Is Kotlin Multiplatform replacing Flutter?", "12.0k vibe points", "https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=150&auto=format&fit=crop&q=80"),
        TrendingItem("t5", "Fashion", "Techwear Cyberpunk styles for winter", "9.5k vibe points", "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=150&auto=format&fit=crop&q=80"),
        TrendingItem("t6", "Music", "Synthwave lofi radio to cry to", "30.3k vibe points", "https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=150&auto=format&fit=crop&q=80")
    )

    val mockMemes = listOf(
        MemeCard("m1", "When the CSS finally aligns but the navbar disappears", "https://images.unsplash.com/photo-1531297484001-80022131f5a1?w=300&auto=format&fit=crop&q=80", 420, "css_hater"),
        MemeCard("m2", "Goblina entering the kitchen at 3am", "https://images.unsplash.com/photo-1509248961158-e54f6934749c?w=300&auto=format&fit=crop&q=80", 982, "deluluchild"),
        MemeCard("m3", "Clean girl era vs goblin mode weekend", "https://images.unsplash.com/photo-1492562080023-ab3db95bfbce?w=300&auto=format&fit=crop&q=80", 610, "minimalist_guru"),
        MemeCard("m4", "My server logs looking at my code compile", "https://images.unsplash.com/photo-1526374965328-7f61d4dc18c5?w=300&auto=format&fit=crop&q=80", 1230, "code_gremlin"),
        MemeCard("m5", "Anime MC waking up for training arc", "https://images.unsplash.com/photo-1563089145-599997674d42?w=300&auto=format&fit=crop&q=80", 750, "mochi_enjoyer")
    )
}
