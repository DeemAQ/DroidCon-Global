package com.droidcon.global.core.domain

sealed interface DataError : Error {
    data object NoInternet : DataError
    data object RequestTimeout : DataError
    data object ServerError : DataError
    data object Serialization : DataError
    data object Unknown : DataError
}

val DataError.isRetryable: Boolean
    get() = this == DataError.NoInternet ||
            this == DataError.RequestTimeout ||
            this == DataError.ServerError
