package org.example.password_manager

import kotlin.math.pow

/**
 * Калькулятор стойкости пароля на основе формулы P = (V * T) / A^L
 */
class PasswordStrengthCalculator {

    /**
     * Вычисляет вероятность подбора пароля
     *
     * @param alphabetSize A - мощность алфавита (число символов)
     * @param passwordLength L - длина пароля
     * @param attackSpeed V - скорость подбора (паролей в секунду)
     * @param timeSeconds T - время действия пароля (секунды)
     * @return вероятность успешного подбора (P)
     */
    fun calculateProbability(
        alphabetSize: Int,
        passwordLength: Int,
        attackSpeed: Double,
        timeSeconds: Double
    ): Double {
        val passwordSpace = alphabetSize.toDouble().pow(passwordLength)
        return (attackSpeed * timeSeconds) / passwordSpace
    }

    /**
     * Вычисляет минимальную длину пароля для заданной вероятности
     *
     * @param alphabetSize A - мощность алфавита
     * @param attackSpeed V - скорость подбора (паролей в секунду)
     * @param timeSeconds T - время действия пароля (секунды)
     * @param targetProbability P - допустимая вероятность подбора
     * @return минимальная длина пароля L
     */
    fun calculateMinLength(
        alphabetSize: Int,
        attackSpeed: Double,
        timeSeconds: Double,
        targetProbability: Double
    ): Int {
        val requiredSpace = (attackSpeed * timeSeconds) / targetProbability
        val minLength = kotlin.math.log(requiredSpace, alphabetSize.toDouble())
        return kotlin.math.ceil(minLength).toInt()
    }

    /**
     * Вычисляет мощность пространства паролей S = A^L
     */
    fun calculatePasswordSpace(alphabetSize: Int, passwordLength: Int): Double {
        return alphabetSize.toDouble().pow(passwordLength)
    }

    /**
     * Преобразует скорость подбора из паролей/минуту в паролей/секунду
     */
    fun convertPerMinuteToPerSecond(ratePerMinute: Double): Double {
        return ratePerMinute / 60.0
    }

    /**
     * Преобразует время в секунды
     */
    fun convertTimeToSeconds(value: Double, unit: TimeUnit): Double {
        return when (unit) {
            TimeUnit.SECONDS -> value
            TimeUnit.MINUTES -> value * 60
            TimeUnit.HOURS -> value * 60 * 60
            TimeUnit.DAYS -> value * 60 * 60 * 24
            TimeUnit.WEEKS -> value * 60 * 60 * 24 * 7
            TimeUnit.MONTHS -> value * 60 * 60 * 24 * 30
            TimeUnit.YEARS -> value * 60 * 60 * 24 * 365
        }
    }

    enum class TimeUnit {
        SECONDS, MINUTES, HOURS, DAYS, WEEKS, MONTHS, YEARS
    }
}

/**
 * Типы алфавитов для паролей
 */
enum class AlphabetType(val size: Int, val description: String) {
    LOWERCASE(26, "Только строчные буквы (a-z)"),
    UPPERCASE(26, "Только заглавные буквы (A-Z)"),
    MIXED_CASE(52, "Строчные + заглавные буквы (a-z, A-Z)"),
    LETTERS_DIGITS(62, "Буквы + цифры (a-z, A-Z, 0-9)"),
    PRINTABLE_ASCII(95, "Все печатаемые ASCII символы")
}