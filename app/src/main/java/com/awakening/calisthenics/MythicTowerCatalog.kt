package com.awakening.calisthenics

internal data class MythicTower(
    val id: String,
    val name: String,
    val culture: String,
    val theme: String,
    val symbol: String,
    val deities: List<Triple<String, String, String>>
)

internal val mythicTowers = listOf(
    MythicTower("greek", "Tour de l'Olympe", "Mythologie grecque", "classical", "⚡", listOf(
        Triple("Zeus", "Mythologie grecque", "⚡"), Triple("Héra", "Mythologie grecque", "👑"), Triple("Poséidon", "Mythologie grecque", "🔱"),
        Triple("Athéna", "Mythologie grecque", "🦉"), Triple("Arès", "Mythologie grecque", "⚔️"), Triple("Apollon", "Mythologie grecque", "☀️"),
        Triple("Artémis", "Mythologie grecque", "🏹"), Triple("Déméter", "Mythologie grecque", "🌾"), Triple("Aphrodite", "Mythologie grecque", "🌹"),
        Triple("Hermès", "Mythologie grecque", "🪽"), Triple("Héphaïstos", "Mythologie grecque", "🔥"), Triple("Hadès", "Mythologie grecque", "💀")
    )),
    MythicTower("egypt", "Tour des Sables éternels", "Mythologie égyptienne", "egypt", "𓂀", listOf(
        Triple("Rê", "Mythologie égyptienne", "☀️"), Triple("Anubis", "Mythologie égyptienne", "🐺"), Triple("Osiris", "Mythologie égyptienne", "⚰️"),
        Triple("Isis", "Mythologie égyptienne", "🪽"), Triple("Horus", "Mythologie égyptienne", "🦅"), Triple("Seth", "Mythologie égyptienne", "🌪️"),
        Triple("Thot", "Mythologie égyptienne", "📜"), Triple("Bastet", "Mythologie égyptienne", "🐈"), Triple("Hathor", "Mythologie égyptienne", "🎶"),
        Triple("Sekhmet", "Mythologie égyptienne", "🦁"), Triple("Sobek", "Mythologie égyptienne", "🐊"), Triple("Amon", "Mythologie égyptienne", "👑")
    )),
    MythicTower("norse", "Tour des Neuf Royaumes", "Mythologie nordique", "nordic", "ᚱ", listOf(
        Triple("Odin", "Mythologie nordique", "🪶"), Triple("Thor", "Mythologie nordique", "🔨"), Triple("Loki", "Mythologie nordique", "🃏"),
        Triple("Freyja", "Mythologie nordique", "🐈"), Triple("Freyr", "Mythologie nordique", "🌿"), Triple("Týr", "Mythologie nordique", "⚔️"),
        Triple("Heimdall", "Mythologie nordique", "🌈"), Triple("Frigg", "Mythologie nordique", "👑"), Triple("Baldr", "Mythologie nordique", "✨"),
        Triple("Hel", "Mythologie nordique", "💀"), Triple("Njörd", "Mythologie nordique", "🌊"), Triple("Surtr", "Mythologie nordique", "🔥")
    )),
    MythicTower("japan", "Tour des Kami", "Mythologie japonaise", "east_asian", "⛩️", listOf(
        Triple("Amaterasu", "Mythologie japonaise", "☀️"), Triple("Tsukuyomi", "Mythologie japonaise", "🌙"), Triple("Susanoo", "Mythologie japonaise", "🌊"),
        Triple("Izanagi", "Mythologie japonaise", "🗡️"), Triple("Izanami", "Mythologie japonaise", "🖤"), Triple("Inari", "Mythologie japonaise", "🦊"),
        Triple("Raijin", "Mythologie japonaise", "⚡"), Triple("Fūjin", "Mythologie japonaise", "🌬️"), Triple("Hachiman", "Mythologie japonaise", "🏹"),
        Triple("Benzaiten", "Mythologie japonaise", "🎼"), Triple("Ōkuninushi", "Mythologie japonaise", "🌱"), Triple("Ryūjin", "Mythologie japonaise", "🐉")
    )),
    MythicTower("china", "Tour des Cieux célestes", "Mythologie chinoise", "east_asian", "🐉", listOf(
        Triple("Empereur de Jade", "Mythologie chinoise", "👑"), Triple("Nuwa", "Mythologie chinoise", "🐍"), Triple("Fuxi", "Mythologie chinoise", "☯️"),
        Triple("Shennong", "Mythologie chinoise", "🌿"), Triple("Xiwangmu", "Mythologie chinoise", "🍑"), Triple("Guanyin", "Mythologie chinoise", "🪷"),
        Triple("Nezha", "Mythologie chinoise", "🔥"), Triple("Erlang Shen", "Mythologie chinoise", "👁️"), Triple("Lei Gong", "Mythologie chinoise", "⚡"),
        Triple("Chang'e", "Mythologie chinoise", "🌙"), Triple("Gonggong", "Mythologie chinoise", "🌊"), Triple("Ao Guang", "Mythologie chinoise", "🐲")
    )),
    MythicTower("celtic", "Tour des anciens menhirs", "Mythologie celtique", "celtic", "☘️", listOf(
        Triple("Dagda", "Mythologie celtique", "🥁"), Triple("Morrigan", "Mythologie celtique", "🐦‍⬛"), Triple("Lugh", "Mythologie celtique", "☀️"),
        Triple("Brigid", "Mythologie celtique", "🔥"), Triple("Cernunnos", "Mythologie celtique", "🦌"), Triple("Nuada", "Mythologie celtique", "⚔️"),
        Triple("Manannán", "Mythologie celtique", "🌊"), Triple("Aengus", "Mythologie celtique", "💘"), Triple("Danu", "Mythologie celtique", "🌿"),
        Triple("Epona", "Mythologie celtique", "🐎"), Triple("Belenos", "Mythologie celtique", "☀️"), Triple("Balor", "Mythologie celtique", "👁️")
    )),
    MythicTower("slavic", "Tour des esprits anciens", "Mythologie slave", "gothic", "🌲", listOf(
        Triple("Perun", "Mythologie slave", "⚡"), Triple("Veles", "Mythologie slave", "🐍"), Triple("Mokosh", "Mythologie slave", "🧵"),
        Triple("Svarog", "Mythologie slave", "🔥"), Triple("Dazhbog", "Mythologie slave", "☀️"), Triple("Stribog", "Mythologie slave", "🌬️"),
        Triple("Morana", "Mythologie slave", "❄️"), Triple("Lada", "Mythologie slave", "🌸"), Triple("Jarilo", "Mythologie slave", "🌱"),
        Triple("Rod", "Mythologie slave", "✨"), Triple("Simargl", "Mythologie slave", "🐕"), Triple("Chernobog", "Mythologie slave", "🌑")
    )),
    MythicTower("hindu", "Tour du mont Meru", "Mythologie hindoue", "indian", "🪷", listOf(
        Triple("Brahma", "Mythologie hindoue", "📿"), Triple("Vishnu", "Mythologie hindoue", "🪷"), Triple("Shiva", "Mythologie hindoue", "🔱"),
        Triple("Lakshmi", "Mythologie hindoue", "🌺"), Triple("Saraswati", "Mythologie hindoue", "🎼"), Triple("Parvati", "Mythologie hindoue", "🌸"),
        Triple("Ganesha", "Mythologie hindoue", "🐘"), Triple("Kartikeya", "Mythologie hindoue", "🦚"), Triple("Hanuman", "Mythologie hindoue", "🐒"),
        Triple("Indra", "Mythologie hindoue", "⚡"), Triple("Kali", "Mythologie hindoue", "🗡️"), Triple("Yama", "Mythologie hindoue", "💀")
    )),
    MythicTower("mesopotamia", "Tour de Babylone", "Mythologie mésopotamienne", "ancient_east", "𒀭", listOf(
        Triple("Anu", "Mythologie mésopotamienne", "✨"), Triple("Enlil", "Mythologie mésopotamienne", "🌪️"), Triple("Enki", "Mythologie mésopotamienne", "🌊"),
        Triple("Inanna", "Mythologie mésopotamienne", "⭐"), Triple("Ereshkigal", "Mythologie mésopotamienne", "💀"), Triple("Nanna", "Mythologie mésopotamienne", "🌙"),
        Triple("Utu", "Mythologie mésopotamienne", "☀️"), Triple("Ninhursag", "Mythologie mésopotamienne", "🌿"), Triple("Nergal", "Mythologie mésopotamienne", "🔥"),
        Triple("Marduk", "Mythologie mésopotamienne", "🐉"), Triple("Tiamat", "Mythologie mésopotamienne", "🌊"), Triple("Ashur", "Mythologie mésopotamienne", "🦅")
    )),
    MythicTower("maya", "Tour des cités mayas", "Mythologie maya", "mesoamerican", "🌞", listOf(
        Triple("Itzamna", "Mythologie maya", "🐍"), Triple("Kukulkan", "Mythologie maya", "🐉"), Triple("Chaac", "Mythologie maya", "🌧️"),
        Triple("Ix Chel", "Mythologie maya", "🌙"), Triple("Ah Puch", "Mythologie maya", "💀"), Triple("Kinich Ahau", "Mythologie maya", "☀️"),
        Triple("Hun Hunahpu", "Mythologie maya", "🌽"), Triple("Ixbalanque", "Mythologie maya", "🐆"), Triple("Hunahpu", "Mythologie maya", "🏹"),
        Triple("Yum Kaax", "Mythologie maya", "🌽"), Triple("Ek Chuah", "Mythologie maya", "🦂"), Triple("Huracan", "Mythologie maya", "🌪️")
    )),
    MythicTower("yoruba", "Tour des Orishas", "Mythologie yoruba", "african", "🪘", listOf(
        Triple("Olodumare", "Mythologie yoruba", "✨"), Triple("Obatala", "Mythologie yoruba", "⚪"), Triple("Ogun", "Mythologie yoruba", "⚒️"),
        Triple("Shango", "Mythologie yoruba", "⚡"), Triple("Yemoja", "Mythologie yoruba", "🌊"), Triple("Oshun", "Mythologie yoruba", "🌻"),
        Triple("Oya", "Mythologie yoruba", "🌪️"), Triple("Eshu", "Mythologie yoruba", "🗝️"), Triple("Orunmila", "Mythologie yoruba", "📜"),
        Triple("Osanyin", "Mythologie yoruba", "🌿"), Triple("Babalu-Aye", "Mythologie yoruba", "🩹"), Triple("Olokun", "Mythologie yoruba", "🐚")
    )),
    MythicTower("polynesia", "Tour des océans primordiaux", "Mythologie polynésienne", "tropical", "🌊", listOf(
        Triple("Tangaroa", "Mythologie polynésienne", "🌊"), Triple("Tane", "Mythologie polynésienne", "🌳"), Triple("Tu", "Mythologie polynésienne", "⚔️"),
        Triple("Rongo", "Mythologie polynésienne", "🌾"), Triple("Haumia", "Mythologie polynésienne", "🌿"), Triple("Tawhirimatea", "Mythologie polynésienne", "🌬️"),
        Triple("Ruaumoko", "Mythologie polynésienne", "🌋"), Triple("Hina", "Mythologie polynésienne", "🌙"), Triple("Pele", "Mythologie hawaïenne", "🔥"),
        Triple("Kanaloa", "Mythologie hawaïenne", "🐙"), Triple("Lono", "Mythologie hawaïenne", "🌧️"), Triple("Maui", "Mythologie polynésienne", "🪝")
    ))
)

internal fun divineSealIds(serialized: String): Set<String> =
    serialized.split("|").filter { it.isNotBlank() }.toSet()

internal fun divineSealDamageBonus(serialized: String): Float =
    divineSealIds(serialized).count { it in setOf("greek", "japan", "slavic", "mesopotamia", "yoruba") } * 0.02f

internal fun divineSealVitalityBonus(serialized: String): Int =
    divineSealIds(serialized).count { it in setOf("egypt", "china", "hindu", "polynesia") } * 3

internal fun divineSealGuardBonus(serialized: String): Float =
    divineSealIds(serialized).count { it in setOf("norse", "celtic", "maya") } * 0.02f

internal fun divineSealPassive(towerId: String): String = when (towerId) {
    "greek" -> "Ferveur de l'Olympe • dégâts +2 %"
    "egypt" -> "Souffle de Rê • vitalité +3 PV"
    "norse" -> "Rugissement d'Asgard • dégâts subis -2 %"
    "japan" -> "Grâce des Kami • dégâts +2 %"
    "china" -> "Mandat céleste • vitalité +3 PV"
    "celtic" -> "Bénédiction des menhirs • dégâts subis -2 %"
    "slavic" -> "Foudre de Perun • dégâts +2 %"
    "hindu" -> "Éveil du mont Meru • vitalité +3 PV"
    "mesopotamia" -> "Sagesse de Babylone • dégâts +2 %"
    "maya" -> "Protection des anciens • dégâts subis -2 %"
    "yoruba" -> "Force des Orishas • dégâts +2 %"
    "polynesia" -> "Vigueur des océans • vitalité +3 PV"
    else -> "Sceau divin"
}

internal fun towerWins(serialized: String, towerId: String, floor: Int): Int =
    serialized.split("|").firstOrNull { it.substringBefore("=") == "$towerId:$floor" }
        ?.substringAfter("=")?.toIntOrNull()?.coerceAtLeast(0) ?: 0

internal fun towerClearedFloors(serialized: String, towerId: String): Int =
    (1..12).count { floor -> towerWins(serialized, towerId, floor) > 0 }

internal fun relicMasteryPoints(serialized: String, relic: String): Int =
    if (relic.isBlank()) 0 else serialized.split("|").firstOrNull { it.substringBefore("=") == relic }
        ?.substringAfter("=")?.toIntOrNull()?.coerceAtLeast(0) ?: 0

internal fun relicMasteryLevel(points: Int): Int = when {
    points >= 9 -> 4
    points >= 5 -> 3
    points >= 2 -> 2
    else -> 1
}

internal fun relicMasteryProgress(points: Int): Float = when {
    points >= 9 -> 1f
    points >= 5 -> (points - 5) / 4f
    points >= 2 -> (points - 2) / 3f
    else -> points / 2f
}

internal fun relicMasteryLabel(points: Int): String {
    val roman = listOf("I", "II", "III", "IV")[relicMasteryLevel(points) - 1]
    return "MAÎTRISE $roman • $points victoire(s) de boss"
}

internal fun relicPassiveDescription(relic: String, mastery: Int = 1): String {
    val rank = mastery.coerceIn(1, 4)
    return when (relic) {
    "Cœur solaire d'Amon" -> "+${18 + (rank - 1) * 4} PV maximum • survivabilité solaire"
    "Perle du dragon céleste" -> "+${"%.2f".format(0.35f + rank * 0.10f)} m de portée d'esquive"
    "Rune éternelle d'Yggdrasil" -> "−${4 + rank} dégâts reçus à chaque impact"
    "Serment des anciens menhirs" -> "+${6 + rank * 2} PV supplémentaires lors d'une parade parfaite"
    "Disque du soleil jaguar" -> "Les combos gagnent ${5 + rank} % de dégâts supplémentaires par frappe"
    "Sceau astral de Babylone" -> "+${15 + rank * 3} % de dégâts avec le pouvoir éveillé"
    "Lotus immortel de Vishnu" -> "Le pouvoir restaure aussi ${22 + rank * 3} % des dégâts infligés en PV"
    "Écaille sacrée du Bakunawa" -> "Les attaques de base rendent ${10 + rank * 2} % des dégâts en PV"
    "Masque ancestral des esprits" -> "+${6 + rank * 2} PV restaurés lors d'une esquive"
    "Lauriers d'or de l'Olympe" -> "+${8 + rank * 2} % de dégâts contre les boss"
    else -> "Aucun pouvoir passif identifié"
    }
}
