package com.example.data.model

enum class UserRole {
    ADMIN,
    MEMBER
}

data class AuthSession(
    val role: UserRole,
    val flatNumber: String? = null,
    val block: String? = null,
    val displayName: String
) {
    val isAdmin: Boolean get() = role == UserRole.ADMIN
    val isMember: Boolean get() = role == UserRole.MEMBER
}

object SocietyDirectory {
    val BLOCKS = listOf("A", "B", "C")

    /**
     * Generates all 140 flats:
     * - Block A: 101 to 106 up to 706 (7 floors * 6 = 42 flats)
     * - Block B: 101 to 107 up to 707 (7 floors * 7 = 49 flats)
     * - Block C: 101 to 107 up to 707 (7 floors * 7 = 49 flats)
     * Total = 42 + 49 + 49 = 140 flats
     */
    val ALL_FLATS: List<String> = buildList {
        // Block A: 101 to 106 up to 706
        for (floor in 1..7) {
            for (unit in 1..6) {
                add("A-$floor%02d".format(unit))
            }
        }
        // Block B: 101 to 107 up to 707
        for (floor in 1..7) {
            for (unit in 1..7) {
                add("B-$floor%02d".format(unit))
            }
        }
        // Block C: 101 to 107 up to 707
        for (floor in 1..7) {
            for (unit in 1..7) {
                add("C-$floor%02d".format(unit))
            }
        }
    }

    val BLOCK_A_FLATS: List<String> = ALL_FLATS.filter { it.startsWith("A-") } // 42 flats
    val BLOCK_B_FLATS: List<String> = ALL_FLATS.filter { it.startsWith("B-") } // 49 flats
    val BLOCK_C_FLATS: List<String> = ALL_FLATS.filter { it.startsWith("C-") } // 49 flats

    const val ADMIN_USERNAME = "admin"
    const val ADMIN_DEFAULT_PASSWORD = "admin"
    const val MEMBER_DEFAULT_PIN = "1234"

    fun getFlatsForBlock(block: String): List<String> {
        return when (block.uppercase()) {
            "A" -> BLOCK_A_FLATS
            "B" -> BLOCK_B_FLATS
            "C" -> BLOCK_C_FLATS
            else -> emptyList()
        }
    }

    fun isValidFlat(flat: String): Boolean {
        val formatted = flat.trim().uppercase().replace("FLAT ", "").replace("FLAT-", "")
        return ALL_FLATS.any { it.equals(formatted, ignoreCase = true) }
    }
}
