package sh.recompile.spuro.extensions.result

import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract


sealed class Result<out S, out E : Error> {
    data class Success<S>(val value: S) : Result<S, Nothing>()
    data class Failure<E : Error>(val error: E) : Result<Nothing, E>()

    companion object {
        fun <S> success(value: S): Result<S, Nothing> = Success(value)
        fun <E : Error> failure(error: E): Result<Nothing, E> = Failure(error)
    }
}

@OptIn(ExperimentalContracts::class)
fun <S, E : Error> Result<S, E>.isSuccess(): Boolean {
    contract {
        returns(true) implies (this@isSuccess is Result.Success<S>)
        returns(false) implies (this@isSuccess is Result.Failure<E>)
    }

    return this is Result.Success<S>
}

@OptIn(ExperimentalContracts::class)
fun <S, E : Error> Result<S, E>.isFailure(): Boolean {
    contract {
        returns(true) implies (this@isFailure is Result.Failure<E>)
        returns(false) implies (this@isFailure is Result.Success<S>)
    }

    return this is Result.Failure<E>
}

fun <S, E : Error> Result<S, E>.getOrNull(): S? {
    return if (isSuccess()) this.value
    else null
}

@OptIn(ExperimentalContracts::class)
fun <S, E : Error> Result<S, E>.onSuccess(block: (Result<S, Nothing>) -> Unit): Result<S, E> {
    contract {
        callsInPlace(block, InvocationKind.AT_MOST_ONCE)
    }
    if (isSuccess()) block(this)
    return this
}

@OptIn(ExperimentalContracts::class)
fun <S, E : Error> Result<S, E>.onFailure(block: (Result<Nothing, E>) -> Unit): Result<S, E> {
    contract {
        callsInPlace(block, InvocationKind.AT_MOST_ONCE)
    }
    if (isFailure()) block(this)
    return this
}

@OptIn(ExperimentalContracts::class)
fun <S, E : Error> fold(
    block: () -> Result<S, E>,
    onSuccess: (S) -> Unit,
    onFailure: (E) -> Unit,
) {
    contract {
        callsInPlace(block, InvocationKind.AT_MOST_ONCE)
        callsInPlace(onSuccess, InvocationKind.AT_MOST_ONCE)
        callsInPlace(onFailure, InvocationKind.AT_MOST_ONCE)
    }

    val result = block()
    if (result.isSuccess()) onSuccess(result.value)
    else onFailure(result.error)
}

@OptIn(ExperimentalContracts::class)
fun <SI, EI : Error, SO, EO : Error> Result<SI, EI>.chainOper(
    onFailure: (EI) -> EO,
    onSuccess: (SI) -> Result<SO, EO>,
): Result<SO, EO> {
    contract {
        callsInPlace(onSuccess, InvocationKind.AT_MOST_ONCE)
        callsInPlace(onFailure, InvocationKind.AT_MOST_ONCE)
    }

    return if (this.isSuccess()) onSuccess(this.value)
    else Result.failure(onFailure(this.error))
}

@OptIn(ExperimentalContracts::class)
fun <SI, EI : Error, SO, EO : Error> foldChainOper(
    block: () -> Result<SI, EI>,
    onFailure: (EI) -> EO,
    onSuccess: (SI) -> Result<SO, EO>,
): Result<SO, EO> {
    contract {
        callsInPlace(block, InvocationKind.AT_MOST_ONCE)
        callsInPlace(onSuccess, InvocationKind.AT_MOST_ONCE)
        callsInPlace(onFailure, InvocationKind.AT_MOST_ONCE)
    }

    val result = block()

    return if (result.isSuccess()) onSuccess(result.value)
    else Result.failure(onFailure(result.error))
}

@OptIn(ExperimentalContracts::class)
fun <S, E : Error> fold(
    block: () -> Result<S, E>,
    onSuccess: (S) -> Unit,
    onFailure: (E) -> Unit,
    onException: (Exception) -> Unit,
) {
    contract {
        callsInPlace(block, InvocationKind.AT_MOST_ONCE)
        callsInPlace(onSuccess, InvocationKind.AT_MOST_ONCE)
        callsInPlace(onFailure, InvocationKind.AT_MOST_ONCE)
        callsInPlace(onException, InvocationKind.AT_MOST_ONCE)
    }

    try {
        val result = block()
        if (result.isSuccess()) onSuccess(result.value)
        else onFailure(result.error)
    } catch (e: Exception) {
        onException(e)
    }
}

