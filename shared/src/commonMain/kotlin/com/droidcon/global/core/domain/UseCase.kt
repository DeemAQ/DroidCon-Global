package com.droidcon.global.core.domain

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

interface UseCase<in P, out D, out E : Error> {
    suspend operator fun invoke(parameters: P): Result<D, E>
}

class UseCaseDelegate<in P, out D, out E : Error>(
    private val dispatcher: CoroutineDispatcher,
    private val execute: suspend (P) -> Result<D, E>
) : UseCase<P, D, E> {
    override suspend fun invoke(parameters: P): Result<D, E> =
        withContext(dispatcher) {
            execute(parameters)
        }
}
