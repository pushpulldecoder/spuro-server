package sh.recompile.spuro.extensions.sError

import arrow.core.Either
import arrow.core.raise.RaiseDSL
import arrow.core.raise.context.Raise
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind.AT_MOST_ONCE
import kotlin.contracts.InvocationKind.EXACTLY_ONCE
import kotlin.contracts.contract
import arrow.core.raise.withError as withErrorExt


open class SError(
    open val message: String? = null,
    open val exception: Exception? = null
)

@OptIn(ExperimentalContracts::class)
context(raise: Raise<Error>)
@RaiseDSL
inline fun <Error, OtherError, A> withErrorAndLog(
    block: context(Raise<OtherError>) () -> A,
    log: (OtherError) -> Unit,
    transform: (OtherError) -> Error,
): A {
    contract {
        callsInPlace(block, EXACTLY_ONCE)
        callsInPlace(transform, AT_MOST_ONCE)
    }
    return raise.withErrorExt(transform, block)
}


@OptIn(ExperimentalContracts::class)
fun <L, R> Either<L, R>.isLeft2(): Boolean {
    contract {
        returns(true) implies (this@isLeft2 is Either.Left)
        returns(false) implies (this@isLeft2 is Either.Right)
    }

    return this is Either.Left<L>
}

@OptIn(ExperimentalContracts::class)
fun <L, R> Either<L, R>.isRight2(): Boolean {
    contract {
        returns(true) implies (this@isRight2 is Either.Right)
        returns(false) implies (this@isRight2 is Either.Left)
    }

    return this is Either.Right<R>
}

