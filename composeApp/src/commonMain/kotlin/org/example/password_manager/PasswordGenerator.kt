package org.example.password_manager

import kotlin.random.Random

/**
 * Генератор надёжных паролей
 */
class PasswordGenerator {

    companion object {
        const val LOWERCASE = "abcdefghijklmnopqrstuvwxyz"
        const val UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
        const val DIGITS = "0123456789"
        const val SPECIAL = "!@#\$%^&*()_+-=[]{}|;:,.<>?"
    }

    /**
     * Генерирует случайный пароль заданной длины из указанного алфавита
     *
     * @param length длина пароля
     * @param alphabet алфавит символов
     * @return сгенерированный пароль
     */
    fun generate(length: Int, alphabet: String): String {
        require(length > 0) { "Длина пароля должна быть больше 0" }
        require(alphabet.isNotEmpty()) { "Алфавит не может быть пустым" }

        return buildString {
            repeat(length) {
                val randomIndex = Random.nextInt(alphabet.length)
                append(alphabet[randomIndex])
            }
        }
    }

    /**
     * Генерирует пароль с гарантированным включением символов из каждой группы
     *
     * @param length длина пароля
     * @param useLowercase использовать строчные буквы
     * @param useUppercase использовать заглавные буквы
     * @param useDigits использовать цифры
     * @param useSpecial использовать специальные символы
     * @return сгенерированный пароль
     */
    fun generateSecure(
        length: Int,
        useLowercase: Boolean = true,
        useUppercase: Boolean = true,
        useDigits: Boolean = true,
        useSpecial: Boolean = true
    ): String {
        require(length > 0) { "Длина пароля должна быть больше 0" }

        val charGroups = mutableListOf<String>()
        if (useLowercase) charGroups.add(LOWERCASE)
        if (useUppercase) charGroups.add(UPPERCASE)
        if (useDigits) charGroups.add(DIGITS)
        if (useSpecial) charGroups.add(SPECIAL)

        require(charGroups.isNotEmpty()) { "Необходимо выбрать хотя бы один тип символов" }
        require(length >= charGroups.size) {
            "Длина пароля должна быть не меньше количества типов символов (${charGroups.size})"
        }

        val password = mutableListOf<Char>()

        // Добавляем по одному символу из каждой группы для гарантии
        charGroups.forEach { group ->
            password.add(group[Random.nextInt(group.length)])
        }

        // Заполняем остаток пароля случайными символами
        val allChars = charGroups.joinToString("")
        repeat(length - charGroups.size) {
            password.add(allChars[Random.nextInt(allChars.length)])
        }

        // Перемешиваем символы
        password.shuffle(Random)

        return password.joinToString("")
    }

    /**
     * Генерирует пароль для заданного типа алфавита
     */
    fun generateForAlphabetType(length: Int, alphabetType: AlphabetType): String {
        val alphabet = when (alphabetType) {
            AlphabetType.LOWERCASE -> LOWERCASE
            AlphabetType.UPPERCASE -> UPPERCASE
            AlphabetType.MIXED_CASE -> LOWERCASE + UPPERCASE
            AlphabetType.LETTERS_DIGITS -> LOWERCASE + UPPERCASE + DIGITS
            AlphabetType.PRINTABLE_ASCII -> LOWERCASE + UPPERCASE + DIGITS + SPECIAL
        }
        return generate(length, alphabet)
    }

    /**
     * Вычисляет мощность алфавита на основе выбранных типов символов
     */
    fun calculateAlphabetSize(
        useLowercase: Boolean,
        useUppercase: Boolean,
        useDigits: Boolean,
        useSpecial: Boolean
    ): Int {
        var size = 0
        if (useLowercase) size += LOWERCASE.length
        if (useUppercase) size += UPPERCASE.length
        if (useDigits) size += DIGITS.length
        if (useSpecial) size += SPECIAL.length
        return size
    }
}
