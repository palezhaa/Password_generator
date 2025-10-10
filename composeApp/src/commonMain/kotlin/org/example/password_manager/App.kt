package org.example.password_manager

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.math.pow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun App() {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            PasswordManagerApp()
        }
    }
}

@Composable
fun PasswordManagerApp() {
    var selectedTab by remember { mutableStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Заголовок
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primaryContainer,
            tonalElevation = 3.dp
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    text = "Генератор и анализатор паролей",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Лабораторная работа №1: Парольная аутентификация",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                )
            }
        }

        // Вкладки
        TabRow(selectedTabIndex = selectedTab) {
            Tab(
                selected = selectedTab == 0,
                onClick = { selectedTab = 0 },
                text = { Text("Генератор паролей") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = { selectedTab = 1 },
                text = { Text("Оценка стойкости") }
            )
        }

        // Содержимое вкладок
        when (selectedTab) {
            0 -> PasswordGeneratorTab()
            1 -> PasswordStrengthTab()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordGeneratorTab() {
    var passwordLength by remember { mutableStateOf("12") }
    var useLowercase by remember { mutableStateOf(true) }
    var useUppercase by remember { mutableStateOf(true) }
    var useDigits by remember { mutableStateOf(true) }
    var useSpecial by remember { mutableStateOf(true) }
    var generatedPassword by remember { mutableStateOf("") }

    val generator = remember { PasswordGenerator() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Параметры генерации",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        // Длина пароля
        OutlinedTextField(
            value = passwordLength,
            onValueChange = { passwordLength = it },
            label = { Text("Длина пароля") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        // Типы символов
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Типы символов:",
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = useLowercase, onCheckedChange = { useLowercase = it })
                Text("Строчные буквы (a-z)", modifier = Modifier.padding(start = 8.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = useUppercase, onCheckedChange = { useUppercase = it })
                Text("Заглавные буквы (A-Z)", modifier = Modifier.padding(start = 8.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = useDigits, onCheckedChange = { useDigits = it })
                Text("Цифры (0-9)", modifier = Modifier.padding(start = 8.dp))
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(checked = useSpecial, onCheckedChange = { useSpecial = it })
                Text("Специальные символы (!@#\$%...)", modifier = Modifier.padding(start = 8.dp))
            }
        }

        // Информация об алфавите
        val alphabetSize = generator.calculateAlphabetSize(
            useLowercase, useUppercase, useDigits, useSpecial
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Мощность алфавита (A): $alphabetSize",
                    style = MaterialTheme.typography.bodyLarge
                )
                val length = passwordLength.toIntOrNull() ?: 0
                if (length > 0) {
                    val space = alphabetSize.toDouble().pow(length)
                    Text(
                        text = "Пространство паролей (A^L): ${formatLargeNumber(space)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                    )
                }
            }
        }

        // Кнопка генерации
        Button(
            onClick = {
                val length = passwordLength.toIntOrNull() ?: 12
                generatedPassword = try {
                    generator.generateSecure(
                        length = length,
                        useLowercase = useLowercase,
                        useUppercase = useUppercase,
                        useDigits = useDigits,
                        useSpecial = useSpecial
                    )
                } catch (e: Exception) {
                    "Ошибка: ${e.message}"
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = alphabetSize > 0
        ) {
            Text("Сгенерировать пароль")
        }

        // Результат
        if (generatedPassword.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Сгенерированный пароль:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    SelectionContainer {
                        Text(
                            text = generatedPassword,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasswordStrengthTab() {
    var alphabetSize by remember { mutableStateOf("62") }
    var passwordLength by remember { mutableStateOf("8") }
    var attackSpeed by remember { mutableStateOf("10") }
    var attackSpeedUnit by remember { mutableStateOf("минуту") }
    var timeValue by remember { mutableStateOf("7") }
    var timeUnit by remember { mutableStateOf("дней") }
    var targetProbability by remember { mutableStateOf("0.000001") }

    val calculator = remember { PasswordStrengthCalculator() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Расчёт стойкости пароля",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Формула: P = (V × T) / A^L",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.primary
        )

        // Параметры
        OutlinedTextField(
            value = alphabetSize,
            onValueChange = { alphabetSize = it },
            label = { Text("Мощность алфавита (A)") },
            modifier = Modifier.fillMaxWidth(),
            supportingText = { Text("Например: 26 (a-z), 52 (a-z,A-Z), 62 (+цифры), 95 (+символы)") }
        )

        OutlinedTextField(
            value = passwordLength,
            onValueChange = { passwordLength = it },
            label = { Text("Длина пароля (L)") },
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = attackSpeed,
                onValueChange = { attackSpeed = it },
                label = { Text("Скорость атаки (V)") },
                modifier = Modifier.weight(1f)
            )

            var expandedSpeed by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedSpeed,
                onExpandedChange = { expandedSpeed = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = attackSpeedUnit,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Единица") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedSpeed) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                )
                ExposedDropdownMenu(
                    expanded = expandedSpeed,
                    onDismissRequest = { expandedSpeed = false }
                ) {
                    listOf("секунду", "минуту", "час").forEach { unit ->
                        DropdownMenuItem(
                            text = { Text(unit) },
                            onClick = {
                                attackSpeedUnit = unit
                                expandedSpeed = false
                            }
                        )
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = timeValue,
                onValueChange = { timeValue = it },
                label = { Text("Время действия (T)") },
                modifier = Modifier.weight(1f)
            )

            var expandedTime by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = expandedTime,
                onExpandedChange = { expandedTime = it },
                modifier = Modifier.weight(1f)
            ) {
                OutlinedTextField(
                    value = timeUnit,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Единица") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedTime) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                )
                ExposedDropdownMenu(
                    expanded = expandedTime,
                    onDismissRequest = { expandedTime = false }
                ) {
                    listOf("секунд", "минут", "часов", "дней", "недель", "месяцев").forEach { unit ->
                        DropdownMenuItem(
                            text = { Text(unit) },
                            onClick = {
                                timeUnit = unit
                                expandedTime = false
                            }
                        )
                    }
                }
            }
        }

        OutlinedTextField(
            value = targetProbability,
            onValueChange = { targetProbability = it },
            label = { Text("Допустимая вероятность (P)") },
            modifier = Modifier.fillMaxWidth(),
            supportingText = { Text("Например: 0.000001 или 1e-6") }
        )

        // Расчёт
        val A = alphabetSize.toIntOrNull() ?: 0
        val L = passwordLength.toIntOrNull() ?: 0
        val V_input = attackSpeed.toDoubleOrNull() ?: 0.0
        val T_input = timeValue.toDoubleOrNull() ?: 0.0

        if (A > 0 && L > 0 && V_input > 0 && T_input > 0) {
            // Конвертация скорости
            val V = when (attackSpeedUnit) {
                "секунду" -> V_input
                "минуту" -> V_input / 60.0
                "час" -> V_input / 3600.0
                else -> V_input
            }

            // Конвертация времени
            val T = when (timeUnit) {
                "секунд" -> T_input
                "минут" -> T_input * 60
                "часов" -> T_input * 3600
                "дней" -> T_input * 86400
                "недель" -> T_input * 604800
                "месяцев" -> T_input * 2592000
                else -> T_input
            }

            val probability = calculator.calculateProbability(A, L, V, T)
            val passwordSpace = calculator.calculatePasswordSpace(A, L)

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                )
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Результаты расчёта:",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    HorizontalDivider()

                    Text("V × T = ${formatLargeNumber(V * T)} попыток")
                    Text("A^L = ${formatLargeNumber(passwordSpace)} комбинаций")
                    Text(
                        text = "P = ${formatScientific(probability)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (probability < 1e-6) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.error
                    )

                    val targetP = targetProbability.toDoubleOrNull() ?: 1e-6
                    val minLength = calculator.calculateMinLength(A, V, T, targetP)

                    HorizontalDivider()

                    Text(
                        text = "Для вероятности P ≤ ${formatScientific(targetP)}:",
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "Минимальная длина пароля: $minLength символов",
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )

                    if (L < minLength) {
                        Text(
                            text = "⚠ Текущая длина ($L) недостаточна!",
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Text(
                            text = "✓ Текущая длина ($L) достаточна",
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

fun formatLargeNumber(value: Double): String {
    return when {
        value >= 1e100 -> "%.2e".format(value)
        value >= 1e15 -> "%.2e".format(value)
        value >= 1e9 -> "%.2f млрд".format(value / 1e9)
        value >= 1e6 -> "%.2f млн".format(value / 1e6)
        value >= 1e3 -> "%.2f тыс".format(value / 1e3)
        else -> "%.0f".format(value)
    }
}

fun formatScientific(value: Double): String {
    return "%.2e".format(value)
}