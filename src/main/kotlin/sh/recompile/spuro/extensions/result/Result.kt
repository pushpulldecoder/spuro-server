package sh.recompile.spuro.extensions.result

import sh.recompile.spuro.extensions.result.Result.Ok
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract


sealed class Result<out S, out E> {
    data class Ok<S>(val value: S) : Result<S, Nothing>()
    data class Error<E>(val error: E) : Result<Nothing, E>()

    companion object {
        fun <S> success(value: S): Result<S, Nothing> = Ok(value)
        fun <E> failure(error: E): Result<Nothing, E> = Error(error)
    }
}

@OptIn(ExperimentalContracts::class)
fun <S, E> Result<S, E>.isSuccess(): Boolean {
    contract {
        returns(true) implies (this@isSuccess is Ok<S>)
        returns(false) implies (this@isSuccess is Result.Error<E>)
    }

    return this is Ok<S>
}
