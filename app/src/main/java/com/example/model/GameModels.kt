package com.example.model

enum class CardColor {
    RED, BLUE, YELLOW, GREEN, WILD
}

enum class CardType(val displayName: String) {
    NUM_0("0"),
    NUM_1("1"),
    NUM_2("2"),
    NUM_3("3"),
    NUM_4("4"),
    NUM_5("5"),
    NUM_6("6"),
    NUM_7("7"),
    NUM_8("8"),
    NUM_9("9"),
    SKIP("Skip"),
    REVERSE("Reverse"),
    DRAW_2("+2 Draw"),
    DRAW_4("+4 Draw"),
    DISCARD_ALL("Discard All"),
    SKIP_EVERYONE("Skip Everyone"),
    WILD("Wild"),
    WILD_REVERSE_DRAW_4("Wild Rev +4"),
    WILD_DRAW_6("Wild +6"),
    WILD_DRAW_10("Wild +10"),
    WILD_COLOR_ROULETTE("Wild Roulette")
}

data class Card(
    val id: String,
    val color: CardColor,
    val type: CardType,
    val isSilent: Boolean = false
) {
    val isDrawCard: Boolean
        get() = type == CardType.DRAW_2 || type == CardType.DRAW_4 || 
                type == CardType.WILD_REVERSE_DRAW_4 || 
                type == CardType.WILD_DRAW_6 || type == CardType.WILD_DRAW_10

    val drawCount: Int
        get() = when (type) {
            CardType.DRAW_2 -> 2
            CardType.DRAW_4 -> 4
            CardType.WILD_REVERSE_DRAW_4 -> 4
            CardType.WILD_DRAW_6 -> 6
            CardType.WILD_DRAW_10 -> 10
            else -> 0
        }

    val score: Int
        get() = when (type) {
            CardType.NUM_0, CardType.NUM_1, CardType.NUM_2, CardType.NUM_3, CardType.NUM_4,
            CardType.NUM_5, CardType.NUM_6, CardType.NUM_7, CardType.NUM_8, CardType.NUM_9 -> type.ordinal
            CardType.SKIP, CardType.REVERSE, CardType.DRAW_2, CardType.DRAW_4, CardType.DISCARD_ALL, CardType.SKIP_EVERYONE -> 20
            else -> 50
        }
}

data class Player(
    val id: String,
    val name: String,
    val isHuman: Boolean,
    val cards: List<Card> = emptyList(),
    val isEliminated: Boolean = false,
    val avatarSeed: Int = 0,
    val level: Int = 1,
    val title: String = "Rookie"
)

data class GameState(
    val players: List<Player> = emptyList(),
    val deck: List<Card> = emptyList(),
    val discardPile: List<Card> = emptyList(),
    val currentTurnIndex: Int = 0,
    val isClockwise: Boolean = true,
    val activeDrawStack: Int = 0,
    val activeColor: CardColor = CardColor.RED,
    val lastPlayedCard: Card? = null,
    val winner: Player? = null,
    val logs: List<String> = emptyList(),
    val pendingWildAction: Boolean = false,
    val pendingSwapAction: Boolean = false,
    val pendingDestroyAction: Boolean = false,
    val showColorChooser: Boolean = false,
    val showSwapDialog: Boolean = false,
    val showRouletteColorChooser: Boolean = false,
    val gameActive: Boolean = false,
    val selectedPlayerCount: Int = 4, // 2, 4, 6, 8 players
    val aiDifficulty: String = "Medium", // Easy, Medium, Hard, Nightmare AI
    val unoCallDeadlineMs: Long = 0, // Deadline to call UNO
    val showUnoButton: Boolean = false,
    val unoCalledSuccessfully: Boolean = false,
    
    // Stats for final summary
    val cardsPlayedCount: Int = 0,
    val drawCardsCount: Int = 0,
    val longestCombo: Int = 0,
    val totalDrawsThisMatch: Int = 0,
    val matchStartTimeMs: Long = 0,
    val matchesPlayed: Int = 0,
    val matchesWon: Int = 0
)

data class Achievement(
    val id: String,
    val title: String,
    val description: String,
    val isUnlocked: Boolean = false,
    val iconName: String
)

data class ShopItem(
    val id: String,
    val name: String,
    val cost: Int,
    val isGems: Boolean,
    val type: String, // "skin", "theme", "emote"
    val isUnlocked: Boolean = false
)

data class PlayerProfile(
    val id: String,
    val name: String,
    val level: Int,
    val avatarSeed: Int,
    val title: String,
    val isOnline: Boolean = true
)

