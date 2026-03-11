package sh.recompile.spuro.extensions

import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import java.security.SecureRandom
import java.security.spec.InvalidKeySpecException
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import kotlin.text.Charsets.UTF_8


object Alice {

    const val PBKDF2_ALGORITHM: String = "PBKDF2WithHmacSHA1"

    // The following constants may be changed without breaking existing hashes.
    const val SALT_BYTES: Int = 24
    const val HASH_BYTES: Int = 24
    const val PBKDF2_ITERATIONS: Int = 8096

    const val ITERATION_INDEX: Int = 0
    const val SALT_INDEX: Int = 1
    const val PBKDF2_INDEX: Int = 2


    @OptIn(ExperimentalStdlibApi::class)
    fun generateRandomHex(size: Int): String {
        val random = SecureRandom()
        val bytes = ByteArray(size) // 256-bit key
        random.nextBytes(bytes)
        return bytes.toHexString(format = HexFormat.Default)
    }

    fun getMd5Digest(str: String): ByteArray = MessageDigest.getInstance("MD5").digest(str.toByteArray(UTF_8))

    /**
     * Returns a salted PBKDF2 hash of the password.
     *
     * @param plainText the api key to hash
     * @return a salted PBKDF2 hash of the api key
     */
    @OptIn(ExperimentalStdlibApi::class)
    @Throws(NoSuchAlgorithmException::class, InvalidKeySpecException::class)
    fun calculateHash(plainText: String): String {

        // Generate a random salt
        val random = SecureRandom()
        val salt = ByteArray(SALT_BYTES)
        random.nextBytes(salt)

        // Hash the password
        val hash = pbkdf2(plainText.toCharArray(), salt, PBKDF2_ITERATIONS, HASH_BYTES)
        // format iterations:salt:hash
        return PBKDF2_ITERATIONS.toString() + ":" + salt.toHexString(format = HexFormat.Default) + ":" + hash.toHexString(format = HexFormat.Default)
    }

    @JvmName(name = "string_calculateHash")
    fun String.calculateHash(): String {
        return calculateHash(this)
    }

    /**
     * Validates a password using a hash.
     *
     * @param plainText plain text to check
     * @param goodHash the hash of the valid plain text
     * @return true if the plain text is correct, false if not
     */
    @OptIn(ExperimentalStdlibApi::class)
    @Throws(NoSuchAlgorithmException::class, InvalidKeySpecException::class)
    fun validateHash(plainText: String, goodHash: String): Boolean {
        // Decode the hash into its parameters
        val params = goodHash.split(":".toRegex()).dropLastWhile { it.isEmpty() }
        val iterations = params[ITERATION_INDEX].toInt()
        val salt = params[SALT_INDEX].hexToByteArray(format = HexFormat.Default)
        val hash = params[PBKDF2_INDEX].hexToByteArray(format = HexFormat.Default)
        // Compute the hash of the provided password, using the same salt,
        // iteration count, and hash length
        val testHash = pbkdf2(plainText.toCharArray(), salt, iterations, hash.size)
        // Compare the hashes in constant time. The password is correct if
        // both hashes match.
        return slowEquals(hash, testHash)
    }

    private fun slowEquals(a: ByteArray, b: ByteArray): Boolean {
        var diff = a.size xor b.size
        var i = 0
        while (i < a.size && i < b.size) {
            diff = diff or (a[i].toInt() xor b[i].toInt())
            i++
        }
        return diff == 0
    }

    /**
     * Computes the PBKDF2 hash of a password.
     *
     * @param plainText the password to hash.
     * @param salt the salt
     * @param iterations the iteration count (slowness factor)
     * @param bytes the length of the hash to compute in bytes
     * @return the PBDKF2 hash of the plainText
     */
    @Throws(NoSuchAlgorithmException::class, InvalidKeySpecException::class)
    private fun pbkdf2(plainText: CharArray?, salt: ByteArray, iterations: Int, bytes: Int): ByteArray {
        val spec = PBEKeySpec(plainText, salt, iterations, bytes * 8)
        val skf = SecretKeyFactory.getInstance(PBKDF2_ALGORITHM)
        return skf.generateSecret(spec).encoded
    }
}
