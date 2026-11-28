package com.droidcon.global.core.data.network

import com.droidcon.global.core.domain.DataError
import com.droidcon.global.core.domain.Result
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.serialization.ContentConvertException
import io.ktor.util.network.UnresolvedAddressException
import kotlinx.coroutines.CancellationException
import kotlinx.io.IOException
import kotlinx.serialization.SerializationException

suspend fun <T> safeCall(execute: suspend () -> T): Result<T, DataError> {
    return try {
        Result.Success(execute())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.Error(e.toDataError())
    }
}

private fun Exception.toDataError(): DataError {
    return when (this) {
        is HttpRequestTimeoutException,
        is ConnectTimeoutException,
        is SocketTimeoutException -> DataError.RequestTimeout

        is ServerResponseException -> DataError.ServerError
        is SerializationException, is ContentConvertException -> DataError.Serialization
        is UnresolvedAddressException, is IOException -> DataError.NoInternet
        else -> DataError.Unknown
    }
}
