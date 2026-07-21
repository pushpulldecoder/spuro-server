package sh.recompile.spuro.extensions.sError

import arrow.core.Either
import arrow.core.raise.context.Raise
import arrow.core.raise.context.withError
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.contract


open class SError(
    open val message: String? = null,
    open val exception: Exception? = null


) {
    override fun hashCode(): Int {
        var result = message.hashCode()
        result = 31 * result + exception.hashCode()
        return result
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as SError

        if (message != other.message) return false
        if (exception != other.exception) return false

        return true
    }
}

context(raise: Raise<Error>)
inline fun <Error, OtherError, A> withErrorAndLog(
    block: context(Raise<OtherError>) () -> A,
    log: (OtherError) -> Unit,
    transform: (OtherError) -> Error,
): A = withError(
    block = block,
    transform = {
        log(it)
        transform(it)
    },
)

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

