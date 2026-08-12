package com.abri.app.sync

/**
 * Normalise un numéro pour la comparaison lors de la fusion (étape validée le 09/08) :
 * retire espaces/tirets/points, harmonise vers le format international +226XXXXXXXX.
 *
 * TODO : généraliser au-delà du Burkina Faso si l'app s'étend à d'autres pays
 * (actuellement l'indicatif +226 est supposé par défaut si aucun indicatif n'est présent).
 */
object PhoneNormalizer {

    private const val DEFAULT_COUNTRY_CODE = "+226"

    fun normalize(raw: String): String {
        var cleaned = raw.trim().replace(Regex("[\\s\\-.()]"), "")

        if (cleaned.startsWith("00")) {
            cleaned = "+" + cleaned.substring(2)
        }

        return when {
            cleaned.startsWith("+") -> cleaned
            cleaned.startsWith("226") -> "+$cleaned"
            cleaned.length == 8 -> "$DEFAULT_COUNTRY_CODE$cleaned" // numéro local sans indicatif
            else -> cleaned // format non reconnu : on le garde tel quel plutôt que de le fausser
        }
    }
}
