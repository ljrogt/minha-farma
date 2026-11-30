package com.farmacia.app.control

import android.content.Context
import com.farmacia.app.data.FarmaciaDatabase
import com.farmacia.app.model.Dose
import com.farmacia.app.model.Lembrete
import com.farmacia.app.service.ServicoNotificacao
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class ControleInicializacao(context: Context) {
    private val servicoNotificacao = ServicoNotificacao(context.applicationContext)

    suspend fun restaurarAlarmes() {
        val db = FarmaciaDatabase.instance()
        val dosesPendentes = db.doseDao().listarPendentesEAdiada()
        val lembretesAtivos = db.lembreteDao().listarAtivos()
        val dosesVinculadas = mutableSetOf<Int>()

        // Recria primeiro os alarmes associados a lembretes, mantendo os IDs persistidos.
        for (lembrete in lembretesAtivos) {
            val dose = encontrarDoseDoLembrete(lembrete, dosesPendentes, dosesVinculadas)
            val dataHoraDose = dose?.let { parseDataHora(it.dataHoraPrevista) }
            if (dose != null && dataHoraDose != null) {
                servicoNotificacao.agendarNovoAlarme(
                    idDose = dose.id,
                    novaDataHora = dataHoraDose,
                    idLembrete = lembrete.id
                )
                dosesVinculadas.add(dose.id)
            } else {
                val proximaOcorrencia = calcularProximaOcorrencia(lembrete) ?: continue
                servicoNotificacao.agendarNovoAlarme(
                    idDose = 0,
                    novaDataHora = proximaOcorrencia,
                    idLembrete = lembrete.id
                )
            }
        }

        // Doses avulsas e adiadas também voltam a disparar, mesmo sem lembrete ativo.
        for (dose in dosesPendentes) {
            if (dose.id in dosesVinculadas) continue
            val dataHora = parseDataHora(dose.dataHoraPrevista) ?: continue
            servicoNotificacao.agendarNovoAlarme(
                idDose = dose.id,
                novaDataHora = dataHora
            )
        }
    }

    private fun encontrarDoseDoLembrete(
        lembrete: Lembrete,
        doses: List<Dose>,
        idsJaVinculados: Set<Int>
    ): Dose? {
        val dosesDoRemedio = doses.filter {
            it.id !in idsJaVinculados && it.remedioId == lembrete.remedioId
        }

        return dosesDoRemedio.firstOrNull { it.horaPrevistaInput() == lembrete.horario }
            ?: dosesDoRemedio.firstOrNull()
    }

    private fun calcularProximaOcorrencia(lembrete: Lembrete): LocalDateTime? {
        val horario = try {
            LocalTime.parse(lembrete.horario, DateTimeFormatter.ofPattern("HH:mm"))
        } catch (_: Exception) {
            return null
        }

        val agora = LocalDateTime.now()
        var proxima = agora.toLocalDate().atTime(horario)
        if (proxima.isBefore(agora)) proxima = proxima.plusDays(1)

        val inicio = parseDataHora(lembrete.dataInicio)
        if (inicio != null && proxima.isBefore(inicio)) {
            proxima = inicio.toLocalDate().atTime(horario)
            if (proxima.isBefore(inicio)) proxima = proxima.plusDays(1)
        }

        val fim = parseDataHora(lembrete.dataFim)
        if (fim != null && proxima.isAfter(fim)) return null
        return proxima
    }

    private fun parseDataHora(valor: String): LocalDateTime? = try {
        LocalDateTime.parse(valor)
    } catch (_: Exception) {
        null
    }
}
