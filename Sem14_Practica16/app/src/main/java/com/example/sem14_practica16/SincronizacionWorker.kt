
package com.example.sem14_practica16

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import kotlinx.coroutines.delay

class SincronizacionWorker(
    context: Context,
    parametros: WorkerParameters
) : CoroutineWorker(context, parametros) {

    override suspend fun doWork(): Result {

        return try {

            // Simulación de sincronización de datos.
            for (paso in 1..10) {

                if (isStopped) {
                    return Result.failure()
                }

                delay(1000)

                val progreso = paso * 10

                setProgress(
                    workDataOf("progreso" to progreso)
                )
            }

            Result.success(
                workDataOf(
                    "resultado" to
                            "Sincronización completada correctamente"
                )
            )

        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e

        } catch (e: Exception) {
            Result.failure(
                workDataOf(
                    "resultado" to "Error: ${e.message}"
                )
            )
        }
    }
}
