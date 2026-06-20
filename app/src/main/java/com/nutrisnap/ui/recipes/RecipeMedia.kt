package com.nutrisnap.ui.recipes

// Small food emoji per ingredient — first keyword that the name contains wins,
// generic salad as fallback. ponytail: a lookup table beats any cleverness here.
private val EMOJI = listOf(
    "chicken" to "🍗", "turkey" to "🍗", "beef" to "🥩", "steak" to "🥩", "pork" to "🥓",
    "bacon" to "🥓", "lamb" to "🍖", "ham" to "🍖", "fish" to "🐟", "salmon" to "🐟",
    "tuna" to "🐟", "shrimp" to "🦐", "prawn" to "🦐", "egg" to "🥚", "rice" to "🍚",
    "pasta" to "🍝", "noodle" to "🍜", "spaghetti" to "🍝", "bread" to "🍞", "flour" to "🌾",
    "oat" to "🌾", "tomato" to "🍅", "potato" to "🥔", "broccoli" to "🥦", "carrot" to "🥕",
    "onion" to "🧅", "garlic" to "🧄", "pepper" to "🌶️", "chili" to "🌶️", "corn" to "🌽",
    "mushroom" to "🍄", "avocado" to "🥑", "cucumber" to "🥒", "lettuce" to "🥬",
    "spinach" to "🥬", "cheese" to "🧀", "milk" to "🥛", "butter" to "🧈", "yogurt" to "🥛",
    "apple" to "🍎", "banana" to "🍌", "lemon" to "🍋", "lime" to "🍋", "orange" to "🍊",
    "strawberry" to "🍓", "berry" to "🫐", "grape" to "🍇", "honey" to "🍯", "oil" to "🫒",
    "olive" to "🫒", "bean" to "🫘", "chickpea" to "🫘", "lentil" to "🫘", "nut" to "🥜",
    "peanut" to "🥜", "chocolate" to "🍫", "sugar" to "🍬", "salt" to "🧂",
)

fun ingredientEmoji(name: String): String {
    val n = name.lowercase()
    return EMOJI.firstOrNull { (k, _) -> n.contains(k) }?.second ?: "🥗"
}
