package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

class GameViewModel : ViewModel() {

    // User Profile state
    private val _username = MutableStateFlow("villain_gj")
    val username = _username.asStateFlow()

    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _userAvatar = MutableStateFlow(1) // 1 to 6 cartoon avatars
    val userAvatar = _userAvatar.asStateFlow()

    private val _userFrame = MutableStateFlow("VIP 1") // "VIP 1", "Bronze", "Silver", "Gold", "Platinum", "Diamond", "Legend"
    val userFrame = _userFrame.asStateFlow()

    private val _activeBet = MutableStateFlow(500) // chosen bet pool
    val activeBet = _activeBet.asStateFlow()

    private val _level = MutableStateFlow(24)
    val level = _level.asStateFlow()

    private val _coins = MutableStateFlow(12400)
    val coins = _coins.asStateFlow()

    private val _gems = MutableStateFlow(150)
    val gems = _gems.asStateFlow()

    private val _currentRank = MutableStateFlow("PLATINUM II")
    val currentRank = _currentRank.asStateFlow()

    private val _activeTheme = MutableStateFlow("Cyberpunk")
    val activeTheme = _activeTheme.asStateFlow()

    // Game state flow
    private val _gameState = MutableStateFlow(GameState())
    val gameState: StateFlow<GameState> = _gameState.asStateFlow()

    // Shop, achievements, missions
    private val _shopItems = MutableStateFlow<List<ShopItem>>(emptyList())
    val shopItems = _shopItems.asStateFlow()

    private val _achievements = MutableStateFlow<List<Achievement>>(emptyList())
    val achievements = _achievements.asStateFlow()

    private val _dailyMissionProgress = MutableStateFlow(12) // out of 15
    val dailyMissionProgress = _dailyMissionProgress.asStateFlow()

    // Private Room Lobby States
    private val _privateRoomCode = MutableStateFlow<String?>(null)
    val privateRoomCode = _privateRoomCode.asStateFlow()

    private val _lobbyPlayerCount = MutableStateFlow(4) // 3 or 4
    val lobbyPlayerCount = _lobbyPlayerCount.asStateFlow()

    private val _lobbyOpponents = MutableStateFlow<List<PlayerProfile>>(emptyList())
    val lobbyOpponents = _lobbyOpponents.asStateFlow()

    private val _availableFriends = MutableStateFlow<List<PlayerProfile>>(emptyList())
    val availableFriends = _availableFriends.asStateFlow()

    private val _isInvitingFriend = MutableStateFlow<Map<String, Boolean>>(emptyMap())
    val isInvitingFriend = _isInvitingFriend.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        _availableFriends.value = listOf(
            PlayerProfile("friend_lucy", "LUCY_0X", 45, 11, "Netrunner"),
            PlayerProfile("friend_neo", "NEO_CODER", 32, 14, "Script Kid"),
            PlayerProfile("friend_v", "V_NIGHT_CITY", 50, 17, "Mercenary"),
            PlayerProfile("friend_alt", "ALT_CUNNINGHAM", 99, 20, "AI Legend")
        )

        _shopItems.value = listOf(
            ShopItem("theme_neon", "Neon Theme", 1200, false, "theme", false),
            ShopItem("theme_cyber", "Cyberpunk Theme", 2000, false, "theme", true),
            ShopItem("theme_space", "Space Theme", 150, true, "theme", false),
            ShopItem("skin_gold", "Gold Cards", 3000, false, "skin", false),
            ShopItem("skin_matrix", "Matrix Cards", 250, true, "skin", false),
            ShopItem("emote_laugh", "Laugh Emoji", 500, false, "emote", true),
            ShopItem("emote_fire", "Fire Emoji", 800, false, "emote", true),
            ShopItem("emote_skull", "Skull Emoji", 50, true, "emote", false)
        )

        _achievements.value = listOf(
            Achievement("ach_1", "100 Wins", "Win 100 matches in Ranked", false, "trophy"),
            Achievement("ach_2", "Destroyer", "Play 50 Destroy Cards", true, "kaboom"),
            Achievement("ach_3", "Merciless", "Eliminate 3 opponents in a single match", false, "skull"),
            Achievement("ach_4", "Combo King", "Stack draw count above 15", true, "fire")
        )
    }

    fun purchaseItem(item: ShopItem) {
        if (item.isGems) {
            if (_gems.value >= item.cost) {
                _gems.value -= item.cost
                _shopItems.value = _shopItems.value.map {
                    if (it.id == item.id) it.copy(isUnlocked = true) else it
                }
            }
        } else {
            if (_coins.value >= item.cost) {
                _coins.value -= item.cost
                _shopItems.value = _shopItems.value.map {
                    if (it.id == item.id) it.copy(isUnlocked = true) else it
                }
            }
        }
    }

    fun selectTheme(themeName: String) {
        _activeTheme.value = themeName
    }

    fun setUsername(newUsername: String) {
        if (newUsername.isNotBlank()) {
            _username.value = newUsername
        }
    }

    fun setUserAvatar(avatarIndex: Int) {
        _userAvatar.value = avatarIndex
    }

    fun setUserFrame(frame: String) {
        _userFrame.value = frame
    }

    fun setActiveBet(bet: Int) {
        _activeBet.value = bet
    }

    fun login(user: String, provider: String = "Classic") {
        _username.value = user.ifBlank { "LUCKY_CHALLENGER" }
        _isLoggedIn.value = true
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    // --- GAMEPLAY LOGIC ---

    fun startNewGame(playerCount: Int, difficulty: String) {
        // Deduct active coin bet at the start of the match
        _coins.value = (_coins.value - _activeBet.value).coerceAtLeast(0)

        val deck = generateNoMercyDeck()
        val players = mutableListOf<Player>()

        // Human Player
        players.add(
            Player(
                id = "human",
                name = _username.value,
                isHuman = true,
                avatarSeed = 7,
                level = _level.value,
                title = "Apex Player"
            )
        )

        // Bot Players
        val botNames = listOf("Ratna", "Greta kitty", "Tiara", "ZERO_COOL", "DOOM_GUY", "PULSE", "SPECTER")
        for (i in 1 until playerCount) {
            val botName = botNames.getOrElse(i - 1) { "BOT_$i" }
            players.add(
                Player(
                    id = "bot_$i",
                    name = botName,
                    isHuman = false,
                    avatarSeed = i * 3 + 2,
                    level = Random.nextInt(10, 45),
                    title = when (difficulty) {
                        "Nightmare" -> "Nightmare AI"
                        "Hard" -> "Challenger"
                        "Easy" -> "Rookie"
                        else -> "Gladiator"
                    }
                )
            )
        }

        // Deal Cards
        var deckMutable = deck.toMutableList()
        val dealtPlayers = players.map { player ->
            val cards = mutableListOf<Card>()
            repeat(7) {
                if (deckMutable.isNotEmpty()) {
                    cards.add(deckMutable.removeAt(0))
                }
            }
            player.copy(cards = cards)
        }

        // Initial Discard Card (must not be special wildcard for simplicity)
        var initialDiscard: Card? = null
        val remainingDeck = deckMutable.toMutableList()
        for (i in remainingDeck.indices) {
            val card = remainingDeck[i]
            if (card.color != CardColor.WILD) {
                initialDiscard = remainingDeck.removeAt(i)
                break
            }
        }
        if (initialDiscard == null) {
            initialDiscard = Card(UUID.randomUUID().toString(), CardColor.RED, CardType.NUM_5)
        }

        _gameState.value = GameState(
            players = dealtPlayers,
            deck = remainingDeck,
            discardPile = listOf(initialDiscard),
            currentTurnIndex = 0,
            isClockwise = true,
            activeDrawStack = 0,
            activeColor = initialDiscard.color,
            lastPlayedCard = initialDiscard,
            winner = null,
            logs = listOf("Match started with $playerCount players ($difficulty AI).", "Starting card: ${initialDiscard.color} ${initialDiscard.type.displayName}"),
            gameActive = true,
            selectedPlayerCount = playerCount,
            aiDifficulty = difficulty,
            matchStartTimeMs = System.currentTimeMillis(),
            cardsPlayedCount = 0,
            drawCardsCount = 0,
            longestCombo = 0,
            totalDrawsThisMatch = 0
        )

        // Check if Bot has the first turn
        checkAndExecuteBotTurn()
    }

    fun startCustomGame(opponents: List<PlayerProfile>, difficulty: String = "Hard") {
        val deck = generateNoMercyDeck()
        val players = mutableListOf<Player>()

        // Human Player
        players.add(
            Player(
                id = "human",
                name = _username.value,
                isHuman = true,
                avatarSeed = 7,
                level = _level.value,
                title = "Apex Player"
            )
        )

        // Custom Opponents
        for (i in opponents.indices) {
            val opp = opponents[i]
            players.add(
                Player(
                    id = "bot_${i + 1}",
                    name = opp.name,
                    isHuman = false,
                    avatarSeed = opp.avatarSeed,
                    level = opp.level,
                    title = opp.title
                )
            )
        }

        // Deal Cards
        var deckMutable = deck.toMutableList()
        val dealtPlayers = players.map { player ->
            val cards = mutableListOf<Card>()
            repeat(7) {
                if (deckMutable.isNotEmpty()) {
                    cards.add(deckMutable.removeAt(0))
                }
            }
            player.copy(cards = cards)
        }

        // Initial Discard Card
        var initialDiscard: Card? = null
        val remainingDeck = deckMutable.toMutableList()
        for (i in remainingDeck.indices) {
            val card = remainingDeck[i]
            if (card.color != CardColor.WILD) {
                initialDiscard = remainingDeck.removeAt(i)
                break
            }
        }
        if (initialDiscard == null) {
            initialDiscard = Card(UUID.randomUUID().toString(), CardColor.RED, CardType.NUM_5)
        }

        _gameState.value = GameState(
            players = dealtPlayers,
            deck = remainingDeck,
            discardPile = listOf(initialDiscard),
            currentTurnIndex = 0,
            isClockwise = true,
            activeDrawStack = 0,
            activeColor = initialDiscard.color,
            lastPlayedCard = initialDiscard,
            winner = null,
            logs = listOf(
                "Private room match launched with ${opponents.size + 1} players!",
                "Starting card: ${initialDiscard.color} ${initialDiscard.type.displayName}"
            ),
            gameActive = true,
            selectedPlayerCount = opponents.size + 1,
            aiDifficulty = difficulty,
            matchStartTimeMs = System.currentTimeMillis(),
            cardsPlayedCount = 0,
            drawCardsCount = 0,
            longestCombo = 0,
            totalDrawsThisMatch = 0
        )

        // Check if Bot has the first turn
        checkAndExecuteBotTurn()
    }

    fun hostPrivateRoom(playerCount: Int) {
        val randomCode = "ROOM-${Random.nextInt(1000, 9999)}"
        _privateRoomCode.value = randomCode
        _lobbyPlayerCount.value = playerCount
        _lobbyOpponents.value = emptyList()
        _isInvitingFriend.value = emptyMap()
    }

    fun joinPrivateRoomWithCode(code: String, playerCount: Int) {
        _privateRoomCode.value = code.uppercase()
        _lobbyPlayerCount.value = playerCount
        _lobbyOpponents.value = emptyList()
        _isInvitingFriend.value = emptyMap()
        
        // Auto-invite two friends after joining so the room is populated
        viewModelScope.launch {
            delay(500)
            inviteFriendToLobby("friend_lucy")
            if (playerCount == 4) {
                delay(1000)
                inviteFriendToLobby("friend_neo")
            }
        }
    }

    fun leavePrivateRoom() {
        _privateRoomCode.value = null
        _lobbyOpponents.value = emptyList()
        _isInvitingFriend.value = emptyMap()
    }

    fun inviteFriendToLobby(friendId: String) {
        val friend = _availableFriends.value.find { it.id == friendId } ?: return
        if (_lobbyOpponents.value.any { it.id == friendId }) return // already in lobby
        if (_lobbyOpponents.value.size >= _lobbyPlayerCount.value - 1) return // lobby full

        // Start simulated sending animation
        _isInvitingFriend.value = _isInvitingFriend.value + (friendId to true)

        viewModelScope.launch {
            delay(1000) // Simulating network latency
            _isInvitingFriend.value = _isInvitingFriend.value + (friendId to false)
            _lobbyOpponents.value = _lobbyOpponents.value + friend
        }
    }

    fun kickFriendFromLobby(friendId: String) {
        _lobbyOpponents.value = _lobbyOpponents.value.filter { it.id != friendId }
    }

    fun launchPrivateMatch() {
        val opponents = _lobbyOpponents.value
        if (opponents.size < _lobbyPlayerCount.value - 1) return // Need enough players
        
        // Start custom game with these opponents
        startCustomGame(opponents, "Hard")
        
        // Clear room code after launching
        _privateRoomCode.value = null
    }

    private fun generateNoMercyDeck(): List<Card> {
        val deck = mutableListOf<Card>()
        val colors = listOf(CardColor.RED, CardColor.BLUE, CardColor.YELLOW, CardColor.GREEN)

        // 1. Number Cards: 0-9 twice per color (making 2 of each number card 0-9 per color, so 0 cards are 8 in total)
        for (color in colors) {
            for (i in 0..9) {
                val numType = CardType.values()[i] // NUM_0 is ordinal 0, NUM_1 is 1, etc.
                deck.add(Card(UUID.randomUUID().toString(), color, numType))
                deck.add(Card(UUID.randomUUID().toString(), color, numType))
            }

            // 2. Color Action Cards: Skip, Reverse, Draw 2 (+2), Draw 4 (+4), Discard All, Skip Everyone
            // Each color has 2 of each:
            repeat(2) {
                deck.add(Card(UUID.randomUUID().toString(), color, CardType.SKIP))
                deck.add(Card(UUID.randomUUID().toString(), color, CardType.REVERSE))
                deck.add(Card(UUID.randomUUID().toString(), color, CardType.DRAW_2))
                deck.add(Card(UUID.randomUUID().toString(), color, CardType.DRAW_4))
                deck.add(Card(UUID.randomUUID().toString(), color, CardType.DISCARD_ALL))
                deck.add(Card(UUID.randomUUID().toString(), color, CardType.SKIP_EVERYONE))
            }
        }

        // 3. Wild Cards:
        // - Wild: 10 cards
        // - Wild Reverse Draw 4: 10 cards
        // - Wild Draw 6: 6 cards
        // - Wild Draw 10: 6 cards
        // - Wild Color Roulette: 8 cards
        // Total = 80 + 48 + 40 = 168 cards!
        repeat(10) {
            deck.add(Card(UUID.randomUUID().toString(), CardColor.WILD, CardType.WILD))
            deck.add(Card(UUID.randomUUID().toString(), CardColor.WILD, CardType.WILD_REVERSE_DRAW_4))
        }
        repeat(6) {
            deck.add(Card(UUID.randomUUID().toString(), CardColor.WILD, CardType.WILD_DRAW_6))
            deck.add(Card(UUID.randomUUID().toString(), CardColor.WILD, CardType.WILD_DRAW_10))
        }
        repeat(8) {
            deck.add(Card(UUID.randomUUID().toString(), CardColor.WILD, CardType.WILD_COLOR_ROULETTE))
        }

        return deck.shuffled()
    }

    fun isCardPlayable(card: Card): Boolean {
        val state = _gameState.value
        val topCard = state.lastPlayedCard ?: return true

        // Under an active draw stack, player MUST play a card that matches stacking rules
        if (state.activeDrawStack > 0) {
            // Can only play another Draw card of equal or higher value
            if (card.isDrawCard) {
                val topDrawCount = topCard.drawCount
                return card.drawCount >= topDrawCount
            }
            return false
        }

        // Standard matching rules
        if (card.color == CardColor.WILD) return true
        if (card.color == state.activeColor) return true
        if (card.type == topCard.type) return true

        return false
    }

    fun playCard(card: Card, chosenWildColor: CardColor? = null) {
        val state = _gameState.value
        if (!state.gameActive || state.winner != null) return

        val currentPlayer = state.players[state.currentTurnIndex]
        if (!currentPlayer.isHuman) return // Not user's turn

        if (!isCardPlayable(card)) {
            addLog("This card cannot be played now!")
            return
        }

        executePlayCardAction(currentPlayer, card, chosenWildColor)
    }

    private fun executePlayCardAction(player: Player, card: Card, chosenWildColor: CardColor?) {
        val state = _gameState.value
        com.example.util.SoundEffects.playCardPlay()
        val updatedHand = player.cards.filter { it.id != card.id }
        val updatedPlayer = player.copy(cards = updatedHand)

        val nextColor = if (card.color == CardColor.WILD) {
            chosenWildColor ?: CardColor.RED
        } else {
            card.color
        }

        var newDrawStack = state.activeDrawStack
        if (card.isDrawCard) {
            newDrawStack += card.drawCount
            // Daily mission progress update when player stacks
            if (player.isHuman) {
                _dailyMissionProgress.value = (_dailyMissionProgress.value + 1).coerceAtMost(15)
            }
        }

        // Apply instant changes to players list
        var updatedPlayers = state.players.map { if (it.id == player.id) updatedPlayer else it }

        var logs = state.logs.toMutableList()
        logs.add(0, "${player.name} played ${card.color.name.lowercase().capitalize()} ${card.type.displayName}")
        if (card.color == CardColor.WILD) {
            logs.add(0, "Color changed to ${nextColor.name}")
        }

        _gameState.value = state.copy(
            players = updatedPlayers,
            discardPile = state.discardPile + card,
            lastPlayedCard = card,
            activeColor = nextColor,
            activeDrawStack = newDrawStack,
            logs = logs,
            cardsPlayedCount = state.cardsPlayedCount + (if (player.isHuman) 1 else 0),
            drawCardsCount = state.drawCardsCount + (if (player.isHuman && card.isDrawCard) 1 else 0)
        )

        // Perform special card actions (Skip, Reverse, Swap, Shuffle, etc.)
        viewModelScope.launch {
            applyCardSpecialEffects(card, player, chosenWildColor)
        }
    }

    private suspend fun applyCardSpecialEffects(card: Card, player: Player, chosenWildColor: CardColor?) {
        val state = _gameState.value
        var nextTurnIndex = state.currentTurnIndex
        var isClockwise = state.isClockwise
        var playersList = state.players.toMutableList()
        val logs = state.logs.toMutableList()

        when (card.type) {
            CardType.SKIP -> {
                nextTurnIndex = getNextActivePlayerIndex(nextTurnIndex, isClockwise, playersList)
                val skippedPlayer = playersList[nextTurnIndex]
                logs.add(0, "${skippedPlayer.name} was skipped!")
            }
            CardType.REVERSE -> {
                isClockwise = !isClockwise
                logs.add(0, "Play direction reversed!")
            }
            CardType.WILD_REVERSE_DRAW_4 -> {
                isClockwise = !isClockwise
                logs.add(0, "Play direction reversed! Next player faces accumulated penalty!")
            }
            CardType.DISCARD_ALL -> {
                val matchColor = card.color
                if (matchColor != CardColor.WILD) {
                    val toDiscard = playersList[state.currentTurnIndex].cards.filter { it.color == matchColor }
                    val updatedHand = playersList[state.currentTurnIndex].cards.filter { it.color != matchColor }
                    playersList[state.currentTurnIndex] = playersList[state.currentTurnIndex].copy(cards = updatedHand)
                    logs.add(0, "${player.name} discarded all ${matchColor.name.lowercase()} cards (${toDiscard.size} cards)!")
                }
            }
            CardType.SKIP_EVERYONE -> {
                nextTurnIndex = state.currentTurnIndex
                logs.add(0, "${player.name} skipped everyone and gets another turn!")
            }
            CardType.NUM_7 -> {
                if (player.isHuman) {
                    _gameState.value = _gameState.value.copy(
                        showSwapDialog = true,
                        players = playersList,
                        logs = logs
                    )
                    return // PAUSE, wait for user selection
                } else {
                    val activeOpponents = playersList.filter { !it.isEliminated && it.id != player.id }
                    if (activeOpponents.isNotEmpty()) {
                        val targetPlayer = activeOpponents.minBy { it.cards.size }
                        val targetIdx = playersList.indexOfFirst { it.id == targetPlayer.id }
                        val handA = playersList[state.currentTurnIndex].cards
                        val handB = playersList[targetIdx].cards
                        playersList[state.currentTurnIndex] = playersList[state.currentTurnIndex].copy(cards = handB)
                        playersList[targetIdx] = playersList[targetIdx].copy(cards = handA)
                        logs.add(0, "🔄 7's Swap! ${player.name} swapped hand with ${targetPlayer.name}!")
                    }
                }
            }
            CardType.NUM_0 -> {
                val activePlayers = playersList.filter { !it.isEliminated }
                if (activePlayers.size > 1) {
                    val hands = activePlayers.map { it.cards }
                    val rotatedHands = if (isClockwise) {
                        List(activePlayers.size) { i ->
                            hands[(i - 1 + activePlayers.size) % activePlayers.size]
                        }
                    } else {
                        List(activePlayers.size) { i ->
                            hands[(i + 1) % activePlayers.size]
                        }
                    }
                    var handIdx = 0
                    playersList = playersList.map { p ->
                        if (!p.isEliminated) {
                            p.copy(cards = rotatedHands[handIdx++])
                        } else {
                            p
                        }
                    }.toMutableList()
                    logs.add(0, "🔄 0's Pass! All player hands passed to the next player!")
                }
            }
            CardType.WILD_COLOR_ROULETTE -> {
                val rouletteTargetIdx = getNextActivePlayerIndex(state.currentTurnIndex, isClockwise, playersList)
                val targetPlayer = playersList[rouletteTargetIdx]
                if (targetPlayer.isHuman) {
                    nextTurnIndex = rouletteTargetIdx
                    _gameState.value = _gameState.value.copy(
                        players = playersList,
                        currentTurnIndex = nextTurnIndex,
                        isClockwise = isClockwise,
                        showRouletteColorChooser = true,
                        logs = logs + "🎰 Roulette! Choose a color to test your luck!"
                    )
                    return // PAUSE, wait for human selection
                } else {
                    val botColors = targetPlayer.cards.filter { it.color != CardColor.WILD }.groupBy { it.color }
                    val chosenColor = botColors.maxByOrNull { it.value.size }?.key ?: listOf(CardColor.RED, CardColor.BLUE, CardColor.YELLOW, CardColor.GREEN).random()
                    val (updatedPlayers, deckRemaining) = runRouletteDrawLogic(targetPlayer, chosenColor, playersList, logs)
                    playersList = updatedPlayers.toMutableList()
                    nextTurnIndex = getNextActivePlayerIndex(rouletteTargetIdx, isClockwise, playersList)
                    _gameState.value = _gameState.value.copy(
                        players = playersList,
                        deck = deckRemaining,
                        currentTurnIndex = nextTurnIndex,
                        isClockwise = isClockwise,
                        logs = logs
                    )
                    checkAndExecuteBotTurn()
                    return
                }
            }
            else -> {}
        }

        // Check if player has won
        val activePlayerPostAction = playersList.firstOrNull { it.id == player.id }
        if (activePlayerPostAction != null && activePlayerPostAction.cards.isEmpty() && !activePlayerPostAction.isEliminated) {
            logs.add(0, "🏆 ${player.name} has played their last card and won the game!")
            _gameState.value = _gameState.value.copy(
                players = playersList,
                winner = player,
                gameActive = false,
                logs = logs
            )
            handleGameEnd(player)
            return
        }

        // Advance turn
        nextTurnIndex = getNextActivePlayerIndex(nextTurnIndex, isClockwise, playersList)

        // Check UNO warning for players
        val checkUnoPlayer = playersList[state.currentTurnIndex]
        var showUnoBtn = false
        if (checkUnoPlayer.isHuman && checkUnoPlayer.cards.size == 1) {
            showUnoBtn = true
            logs.add(0, "⚠️ UNO ALERT! Press the UNO button within 3 seconds!")
        }

        _gameState.value = _gameState.value.copy(
            players = playersList,
            currentTurnIndex = nextTurnIndex,
            isClockwise = isClockwise,
            logs = logs,
            showUnoButton = showUnoBtn,
            unoCallDeadlineMs = if (showUnoBtn) System.currentTimeMillis() + 3000 else 0
        )

        // Trigger bot turn if next player is not human
        checkAndExecuteBotTurn()
    }

    private fun checkMercyElimination(player: Player, logs: MutableList<String>): Player {
        if (player.cards.size >= 25 && !player.isEliminated) {
            logs.add(0, "💀 MERCY RULE! ${player.name} holds ${player.cards.size} cards and is ELIMINATED!")
            return player.copy(isEliminated = true, cards = emptyList())
        }
        return player
    }

    private fun getNextActivePlayerIndex(currentIdx: Int, isClockwise: Boolean, players: List<Player>): Int {
        val size = players.size
        var nextIdx = currentIdx
        repeat(size) {
            nextIdx = if (isClockwise) (nextIdx + 1) % size else (nextIdx - 1 + size) % size
            if (!players[nextIdx].isEliminated) {
                return nextIdx
            }
        }
        return currentIdx
    }

    fun drawCard() {
        val state = _gameState.value
        if (!state.gameActive || state.winner != null) return

        val currentPlayer = state.players[state.currentTurnIndex]
        if (!currentPlayer.isHuman) return

        executeDrawAction(currentPlayer)
    }

    private fun executeDrawAction(player: Player) {
        val state = _gameState.value
        var deckMutable = state.deck.toMutableList()
        val logs = state.logs.toMutableList()

        if (deckMutable.isEmpty()) {
            // Reshuffle discard pile back to deck
            val discardWithoutTop = state.discardPile.dropLast(1)
            if (discardWithoutTop.isNotEmpty()) {
                deckMutable = discardWithoutTop.shuffled().toMutableList()
                logs.add(0, "Shuffled discard pile back into the deck.")
            } else {
                // Totally fresh deck
                deckMutable = generateNoMercyDeck().toMutableList()
                logs.add(0, "Generated a fresh new card deck.")
            }
        }

        val cardsToDraw = if (state.activeDrawStack > 0) state.activeDrawStack else 1
        val drawnCards = mutableListOf<Card>()
        repeat(cardsToDraw) {
            if (deckMutable.isNotEmpty()) {
                drawnCards.add(deckMutable.removeAt(0))
            }
        }

        var updatedPlayer = player.copy(cards = player.cards + drawnCards)
        logs.add(0, "${player.name} drew $cardsToDraw cards.")

        // Check Mercy Rule
        updatedPlayer = checkMercyElimination(updatedPlayer, logs)

        var playersList = state.players.map { if (it.id == player.id) updatedPlayer else it }

        // Check if only one player remains active
        val activePlayersCount = playersList.count { !it.isEliminated }
        var winnerPlayer: Player? = null
        var isGameActive = true
        if (activePlayersCount == 1) {
            winnerPlayer = playersList.first { !it.isEliminated }
            logs.add(0, "🏆 Game over! ${winnerPlayer.name} is the last survivor!")
            isGameActive = false
        }

        _gameState.value = state.copy(
            players = playersList,
            deck = deckMutable,
            activeDrawStack = 0, // Reset draw stack penalty
            logs = logs,
            winner = winnerPlayer,
            gameActive = isGameActive,
            totalDrawsThisMatch = state.totalDrawsThisMatch + (if (player.isHuman) cardsToDraw else 0)
        )

        if (winnerPlayer != null) {
            handleGameEnd(winnerPlayer)
            return
        }

        // Advance turn
        val nextIdx = getNextActivePlayerIndex(state.currentTurnIndex, state.isClockwise, playersList)
        _gameState.value = _gameState.value.copy(currentTurnIndex = nextIdx)

        checkAndExecuteBotTurn()
    }

    fun callUno() {
        val state = _gameState.value
        val currentPlayer = state.players[state.currentTurnIndex]
        if (!currentPlayer.isHuman) return

        if (currentPlayer.cards.size == 1) {
            com.example.util.SoundEffects.playUnoMelody()
            val logs = state.logs.toMutableList()
            logs.add(0, "📣 ${currentPlayer.name} shouted UNO Royale! Safe!")
            _gameState.value = state.copy(
                showUnoButton = false,
                logs = logs,
                unoCalledSuccessfully = true
            )
        }
    }

    private fun checkAndExecuteBotTurn() {
        val state = _gameState.value
        if (!state.gameActive || state.winner != null) return

        val currentPlayer = state.players[state.currentTurnIndex]
        if (!currentPlayer.isHuman) {
            viewModelScope.launch {
                delay(1200) // Realistic bot response time
                executeBotMove(currentPlayer)
            }
        }
    }

    private fun executeBotMove(bot: Player) {
        val state = _gameState.value
        val playableCards = bot.cards.filter { isCardPlayable(it) }
        val logs = state.logs.toMutableList()

        if (playableCards.isEmpty()) {
            // Bot must draw
            var deckMutable = state.deck.toMutableList()
            val cardsToDraw = if (state.activeDrawStack > 0) state.activeDrawStack else 1
            val drawnCards = mutableListOf<Card>()
            
            repeat(cardsToDraw) {
                if (deckMutable.isNotEmpty()) {
                    drawnCards.add(deckMutable.removeAt(0))
                }
            }

            var updatedBot = bot.copy(cards = bot.cards + drawnCards)
            logs.add(0, "🤖 ${bot.name} drew $cardsToDraw cards.")
            updatedBot = checkMercyElimination(updatedBot, logs)

            var playersList = state.players.map { if (it.id == bot.id) updatedBot else it }

            // Check remaining survivors
            val activePlayersCount = playersList.count { !it.isEliminated }
            var winnerPlayer: Player? = null
            var isGameActive = true
            if (activePlayersCount == 1) {
                winnerPlayer = playersList.first { !it.isEliminated }
                logs.add(0, "🏆 Game over! ${winnerPlayer.name} is the last survivor!")
                isGameActive = false
            }

            _gameState.value = state.copy(
                players = playersList,
                deck = deckMutable,
                activeDrawStack = 0,
                logs = logs,
                winner = winnerPlayer,
                gameActive = isGameActive
            )

            if (winnerPlayer != null) {
                handleGameEnd(winnerPlayer)
                return
            }

            // Next turn
            val nextIdx = getNextActivePlayerIndex(_gameState.value.currentTurnIndex, _gameState.value.isClockwise, playersList)
            _gameState.value = _gameState.value.copy(currentTurnIndex = nextIdx)
            checkAndExecuteBotTurn()
        } else {
            // Bot plays a card
            // Strategy: Hard/Nightmare AI targets high stack cards, Easy plays random
            val cardToPlay = when (state.aiDifficulty) {
                "Nightmare", "Hard" -> {
                    // Try to play high score / draw cards first
                    playableCards.maxByOrNull { it.score } ?: playableCards.random()
                }
                else -> playableCards.random()
            }

            // If card is wild, choose a color that the bot has most of in its hand
            val chosenWildColor = if (cardToPlay.color == CardColor.WILD) {
                val colorCounts = bot.cards.filter { it.color != CardColor.WILD }
                    .groupBy { it.color }
                    .mapValues { it.value.size }
                colorCounts.maxByOrNull { it.value }?.key ?: listOf(CardColor.RED, CardColor.BLUE, CardColor.YELLOW, CardColor.GREEN).random()
            } else {
                null
            }

            // If card is Swap Hand and Bot has many cards, swap with the user!
            val updatedBotCards = bot.cards.filter { it.id != cardToPlay.id }
            var updatedBot = bot.copy(cards = updatedBotCards)

            val nextColor = chosenWildColor ?: cardToPlay.color
            var newDrawStack = state.activeDrawStack
            if (cardToPlay.isDrawCard) {
                newDrawStack += cardToPlay.drawCount
            }

            var playersList = state.players.map { if (it.id == bot.id) updatedBot else it }.toMutableList()
            logs.add(0, "🤖 ${bot.name} played ${cardToPlay.color.name.lowercase().capitalize()} ${cardToPlay.type.displayName}")
            if (cardToPlay.color == CardColor.WILD) {
                logs.add(0, "🤖 ${bot.name} selected color ${nextColor.name}")
            }

            _gameState.value = state.copy(
                players = playersList,
                discardPile = state.discardPile + cardToPlay,
                lastPlayedCard = cardToPlay,
                activeColor = nextColor,
                activeDrawStack = newDrawStack,
                logs = logs
            )

            // Trigger special card effects for Bot
            viewModelScope.launch {
                applyCardSpecialEffects(cardToPlay, bot, chosenWildColor)
            }
        }
    }

    private fun handleGameEnd(winner: Player) {
        val matchDurationSec = (System.currentTimeMillis() - _gameState.value.matchStartTimeMs) / 1000
        val isUserWinner = winner.id == "human"
        val betAmount = _activeBet.value

        if (isUserWinner) {
            com.example.util.SoundEffects.playUnoMelody()
            val winnings = betAmount * 2
            _coins.value += winnings
            _gems.value += 15
            _level.value += 1
            
            // Auto level-up frame logic
            val lvl = _level.value
            _userFrame.value = when {
                lvl < 6 -> "VIP 1"
                lvl < 13 -> "Bronze"
                lvl < 21 -> "Silver"
                lvl < 31 -> "Gold"
                lvl < 41 -> "Platinum"
                lvl < 56 -> "Diamond"
                else -> "Legend"
            }
            
            updateRank(increase = true)
            addLog("🎉 VICTORY! Double Win! Recovered bet and gained +$winnings Coins, +15 Gems!")
        } else {
            val consolation = (betAmount * 0.1f).toInt().coerceAtLeast(10)
            _coins.value += consolation
            updateRank(increase = false)
            addLog("💔 DEFEAT! Lost the bet pool. Gained +$consolation Coins consolation prize.")
        }
    }

    private fun updateRank(increase: Boolean) {
        val ranks = listOf("BRONZE", "SILVER", "GOLD", "PLATINUM IV", "PLATINUM II", "DIAMOND", "MASTER", "LEGEND")
        val current = _currentRank.value
        val index = ranks.indexOf(current)
        if (increase) {
            if (index < ranks.size - 1) {
                _currentRank.value = ranks[index + 1]
            }
        } else {
            if (index > 0 && Random.nextFloat() > 0.6) { // slight chance of derank
                _currentRank.value = ranks[index - 1]
            }
        }
    }

    fun swapHandWithPlayer(targetPlayerId: String) {
        val state = _gameState.value
        val currentPlayerIdx = state.currentTurnIndex
        val currentPlayer = state.players[currentPlayerIdx]
        
        val targetIdx = state.players.indexOfFirst { it.id == targetPlayerId }
        if (targetIdx == -1) return
        val targetPlayer = state.players[targetIdx]
        
        val logs = state.logs.toMutableList()
        logs.add(0, "🔄 7's Swap! You swapped hand with ${targetPlayer.name}!")
        
        val playersList = state.players.toMutableList()
        val handA = currentPlayer.cards
        val handB = targetPlayer.cards
        
        playersList[currentPlayerIdx] = currentPlayer.copy(cards = handB)
        playersList[targetIdx] = targetPlayer.copy(cards = handA)
        
        // Now resume turn advancement
        var nextTurnIndex = getNextActivePlayerIndex(currentPlayerIdx, state.isClockwise, playersList)
        
        // Check UNO warning for players
        val checkUnoPlayer = playersList[nextTurnIndex]
        var showUnoBtn = false
        if (checkUnoPlayer.isHuman && checkUnoPlayer.cards.size == 1) {
            showUnoBtn = true
            logs.add(0, "⚠️ UNO ALERT! Press the UNO button within 3 seconds!")
        }
        
        _gameState.value = state.copy(
            players = playersList,
            showSwapDialog = false,
            currentTurnIndex = nextTurnIndex,
            logs = logs,
            showUnoButton = showUnoBtn,
            unoCallDeadlineMs = if (showUnoBtn) System.currentTimeMillis() + 3000 else 0
        )
        
        checkAndExecuteBotTurn()
    }

    private fun runRouletteDrawLogic(
        targetPlayer: Player,
        chosenColor: CardColor,
        players: List<Player>,
        logs: MutableList<String>
    ): Pair<List<Player>, List<Card>> {
        var deckMutable = _gameState.value.deck.toMutableList()
        val revealedCards = mutableListOf<Card>()
        
        var foundColor = false
        var attempts = 0
        while (!foundColor && attempts < 150) {
            attempts++
            if (deckMutable.isEmpty()) {
                val discardWithoutTop = _gameState.value.discardPile.dropLast(1)
                if (discardWithoutTop.isNotEmpty()) {
                    deckMutable = discardWithoutTop.shuffled().toMutableList()
                } else {
                    deckMutable = generateNoMercyDeck().toMutableList()
                }
            }
            if (deckMutable.isNotEmpty()) {
                val card = deckMutable.removeAt(0)
                revealedCards.add(card)
                if (card.color == chosenColor) {
                    foundColor = true
                }
            } else {
                break
            }
        }
        
        logs.add(0, "🎰 Roulette! ${targetPlayer.name} drew ${revealedCards.size} cards before finding a ${chosenColor.name} card!")
        
        var updatedPlayer = targetPlayer.copy(cards = targetPlayer.cards + revealedCards)
        updatedPlayer = checkMercyElimination(updatedPlayer, logs)
        
        val updatedPlayers = players.map { if (it.id == targetPlayer.id) updatedPlayer else it }
        return Pair(updatedPlayers, deckMutable)
    }

    fun executeRouletteAction(chosenColor: CardColor) {
        val state = _gameState.value
        val targetPlayer = state.players[state.currentTurnIndex]
        val logs = state.logs.toMutableList()
        
        val (updatedPlayers, deckRemaining) = runRouletteDrawLogic(targetPlayer, chosenColor, state.players, logs)
        
        // Advance turn index because target player lost their turn
        val nextTurnIndex = getNextActivePlayerIndex(state.currentTurnIndex, state.isClockwise, updatedPlayers)
        
        // Check UNO warning for players
        val checkUnoPlayer = updatedPlayers[nextTurnIndex]
        var showUnoBtn = false
        if (checkUnoPlayer.isHuman && checkUnoPlayer.cards.size == 1) {
            showUnoBtn = true
            logs.add(0, "⚠️ UNO ALERT! Press the UNO button within 3 seconds!")
        }
        
        _gameState.value = state.copy(
            players = updatedPlayers,
            deck = deckRemaining,
            showRouletteColorChooser = false,
            currentTurnIndex = nextTurnIndex,
            logs = logs,
            showUnoButton = showUnoBtn,
            unoCallDeadlineMs = if (showUnoBtn) System.currentTimeMillis() + 3000 else 0
        )
        
        checkAndExecuteBotTurn()
    }

    private fun addLog(message: String) {
        val state = _gameState.value
        _gameState.value = state.copy(logs = listOf(message) + state.logs)
    }
}
