package com.farmacia.app.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * Transformação visual para campos de data com 8 dígitos (DDMMAAAA),
 * inserindo as barras "/" sem deslocar incorretamente a posição do cursor.
 */
class DateVisualTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed = if (text.text.length >= 8) text.text.substring(0..7) else text.text
        var out = ""
        for (i in trimmed.indices) {
            out += trimmed[i]
            if (i == 1 || i == 3) {
                out += "/"
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 1) return minOf(offset, out.length)
                if (offset <= 3) return minOf(offset + 1, out.length)
                if (offset <= 8) return minOf(offset + 2, out.length)
                return out.length
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 2) return minOf(offset, trimmed.length)
                if (offset <= 5) return minOf(maxOf(0, offset - 1), trimmed.length)
                if (offset <= 10) return minOf(maxOf(0, offset - 2), trimmed.length)
                return trimmed.length
            }
        }

        return TransformedText(AnnotatedString(out), offsetMapping)
    }
}

/**
 * Campo de seleção de data híbrido:
 * - Permite digitação rápida via teclado numérico com máscara visual DD/MM/AAAA.
 * - Oferece ícone de calendário para seleção gráfica via DatePickerDialog do Material 3.
 *
 * @param valorDigitos String com até 8 dígitos numéricos puros (DDMMAAAA).
 * @param onValorAlterado Callback invocado ao alterar a data, recebendo os dígitos puros (até 8 dígitos).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoSeletorData(
    valorDigitos: String,
    onValorAlterado: (String) -> Unit,
    label: String = "Data (DD/MM/AAAA)",
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    var mostrarPicker by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valorDigitos,
        onValueChange = { novoValor ->
            val digitos = novoValor.filter(Char::isDigit).take(8)
            onValorAlterado(digitos)
        },
        label = { Text(label) },
        placeholder = { Text("DD/MM/AAAA") },
        visualTransformation = DateVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        trailingIcon = {
            IconButton(onClick = { mostrarPicker = true }) {
                Icon(
                    imageVector = Icons.Default.CalendarToday,
                    contentDescription = "Selecionar data"
                )
            }
        },
        singleLine = true,
        modifier = modifier
    )

    if (mostrarPicker) {
        val milisIniciais: Long? = remember(valorDigitos) {
            if (valorDigitos.length == 8) {
                try {
                    val dia = valorDigitos.substring(0, 2).toInt()
                    val mes = valorDigitos.substring(2, 4).toInt()
                    val ano = valorDigitos.substring(4, 8).toInt()
                    LocalDate.of(ano, mes, dia)
                        .atStartOfDay(ZoneId.of("UTC"))
                        .toInstant()
                        .toEpochMilli()
                } catch (e: Exception) {
                    null
                }
            } else null
        }

        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = milisIniciais ?: System.currentTimeMillis()
        )

        DatePickerDialog(
            onDismissRequest = { mostrarPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val data = Instant.ofEpochMilli(millis)
                            .atZone(ZoneId.of("UTC"))
                            .toLocalDate()
                        val digitos = "%02d%02d%04d".format(
                            data.dayOfMonth,
                            data.monthValue,
                            data.year
                        )
                        onValorAlterado(digitos)
                    }
                    mostrarPicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarPicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

/**
 * Campo de seleção de horário híbrido:
 * - Permite digitação direta no formato HH:mm.
 * - Oferece ícone de relógio para seleção gráfica via TimePicker do Material 3.
 *
 * @param valor String com o horário (ex: "08:00").
 * @param onValorAlterado Callback invocado ao alterar o horário, recebendo a string formatada.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CampoSeletorHora(
    valor: String,
    onValorAlterado: (String) -> Unit,
    label: String = "Hora (HH:mm)",
    modifier: Modifier = Modifier.fillMaxWidth()
) {
    var mostrarPicker by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = valor,
        onValueChange = { novoValor ->
            val filtrado = novoValor.filter { it.isDigit() || it == ':' }.take(5)
            onValorAlterado(filtrado)
        },
        label = { Text(label) },
        placeholder = { Text("08:00") },
        trailingIcon = {
            IconButton(onClick = { mostrarPicker = true }) {
                Icon(
                    imageVector = Icons.Default.Schedule,
                    contentDescription = "Selecionar horário"
                )
            }
        },
        singleLine = true,
        modifier = modifier
    )

    if (mostrarPicker) {
        val (horaInicial, minutoInicial) = remember(valor) {
            try {
                val t = LocalTime.parse(valor, DateTimeFormatter.ofPattern("HH:mm"))
                Pair(t.hour, t.minute)
            } catch (e: Exception) {
                Pair(8, 0)
            }
        }

        val timePickerState = rememberTimePickerState(
            initialHour = horaInicial,
            initialMinute = minutoInicial,
            is24Hour = true
        )

        AlertDialog(
            onDismissRequest = { mostrarPicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val formatada = "%02d:%02d".format(
                            timePickerState.hour,
                            timePickerState.minute
                        )
                        onValorAlterado(formatada)
                        mostrarPicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarPicker = false }) {
                    Text("Cancelar")
                }
            },
            text = {
                TimePicker(state = timePickerState)
            }
        )
    }
}
