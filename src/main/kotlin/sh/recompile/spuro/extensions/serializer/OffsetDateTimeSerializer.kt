package sh.recompile.spuro.extensions.serializer

import kotlinx.serialization.KSerializer
import kotlinx.serialization.descriptors.PrimitiveKind
import kotlinx.serialization.descriptors.PrimitiveSerialDescriptor
import kotlinx.serialization.descriptors.SerialDescriptor
import kotlinx.serialization.encoding.Decoder
import kotlinx.serialization.encoding.Encoder
import java.time.OffsetDateTime


object OffsetDateTimeSerializer : KSerializer<OffsetDateTime> {
    override val descriptor: SerialDescriptor = PrimitiveSerialDescriptor(serialName = "ISO8601", kind = PrimitiveKind.STRING)

    override fun serialize(encoder: Encoder, value: OffsetDateTime) {
        val iso8601 = value.toString()
        encoder.encodeString(value = iso8601)
    }

    override fun deserialize(decoder: Decoder): OffsetDateTime {
        val iso8601 = decoder.decodeString()
        return OffsetDateTime.parse(iso8601)
    }
}
