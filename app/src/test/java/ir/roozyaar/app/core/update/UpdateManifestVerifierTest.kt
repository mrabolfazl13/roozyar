package ir.roozyaar.app.core.update

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.Signature
import java.security.spec.X509EncodedKeySpec
import java.util.Base64

class UpdateManifestVerifierTest {
    private val keyPair = KeyPairGenerator.getInstance("RSA").apply { initialize(2048) }.generateKeyPair()
    private val verifier = UpdateManifestVerifier(keyPair.public)

    private fun payload(
        downloadUrl: String = "https://cafebazaar.ir/app/ir.roozyaar.app",
        versionCode: Long? = 2L,
        releaseNotes: String = "بهبود تجربه روزمره"
    ) = buildJsonObject {
        put("product_id", "roozyar")
        put("platform", "android")
        put("latest_version", "1.1.0")
        put("minimum_supported_version", "1.0.0")
        put("force_update", false)
        put("update_policy", "optional")
        put("release_channel", "stable")
        put("download_url", downloadUrl)
        put("sha256", "a".repeat(64))
        put("release_notes", releaseNotes)
        put("published_at", "2026-11-28T10:00:00Z")
        if (versionCode != null) put("version_code", versionCode)
    }

    private fun signed(payload: JsonObject): String {
        val data = CanonicalJson.encode(payload).toByteArray(Charsets.UTF_8)
        val signature = Signature.getInstance("SHA256withRSA").run {
            initSign(keyPair.private)
            update(data)
            sign()
        }
        val root = buildJsonObject {
            put("payload", payload)
            put("manifest_signature", JsonPrimitive(Base64.getEncoder().encodeToString(signature)))
        }
        return root.toString()
    }

    private fun verify(raw: String, product: String = "roozyar", channel: String = "stable") =
        verifier.verify(raw, product, "android", channel, "ir.roozyaar.app")

    @Test
    fun acceptsValidlySignedManifest() {
        val manifest = verify(signed(payload()))
        assertEquals("1.1.0", manifest.latestVersion)
        assertEquals(2L, manifest.versionCode)
    }

    @Test
    fun rejectsTamperedPayload() {
        val signedManifest = signed(payload())
        val tampered = signedManifest.replace("بهبود تجربه روزمره", "متن دست‌کاری‌شده")
        assertThrows(UpdateManifestException::class.java) { verify(tampered) }
    }

    @Test
    fun rejectsWrongProductOrChannel() {
        val raw = signed(payload())
        assertThrows(UpdateManifestException::class.java) { verify(raw, product = "ashpazyar") }
        assertThrows(UpdateManifestException::class.java) { verify(raw, channel = "beta") }
    }

    @Test
    fun rejectsNonBazaarAndroidDownload() {
        val raw = signed(payload(downloadUrl = "https://github.com/example/app.apk"))
        assertThrows(UpdateManifestException::class.java) { verify(raw) }
    }

    @Test
    fun acceptsManifestSignedByPublisherTool() {
        val raw = requireNotNull(javaClass.getResourceAsStream("/update/stable-1.1.0.json"))
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val publicPem = requireNotNull(javaClass.getResourceAsStream("/update/update_public_key.pem"))
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val body = publicPem
            .replace("-----BEGIN PUBLIC KEY-----", "")
            .replace("-----END PUBLIC KEY-----", "")
            .replace(Regex("\\s"), "")
        val publicKey = KeyFactory.getInstance("RSA").generatePublic(
            X509EncodedKeySpec(Base64.getDecoder().decode(body))
        )

        val manifest = UpdateManifestVerifier(publicKey).verify(
            raw = raw,
            expectedProduct = "roozyar",
            expectedPlatform = "android",
            expectedChannel = "stable",
            appPackage = "ir.roozyaar.app"
        )
        assertEquals("1.1.0", manifest.latestVersion)
        assertEquals(2L, manifest.versionCode)
        assertEquals("بهبود پایداری و تجربه روزمره", manifest.releaseNotes)
    }

    @Test
    fun rejectsMissingVersionCodeForAndroid() {
        val raw = signed(payload(versionCode = null))
        assertThrows(UpdateManifestException::class.java) { verify(raw) }
    }
}