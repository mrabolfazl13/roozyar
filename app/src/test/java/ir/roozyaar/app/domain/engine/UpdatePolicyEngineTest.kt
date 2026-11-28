package ir.roozyaar.app.domain.engine

import ir.roozyaar.app.domain.model.UpdateDecision
import ir.roozyaar.app.domain.model.UpdateManifest
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdatePolicyEngineTest {
    private fun manifest(
        latest: String = "1.1.0",
        minimum: String? = "1.0.0",
        policy: String = "optional",
        force: Boolean = false,
        versionCode: Long = 2
    ) = UpdateManifest(
        productId = "roozyar",
        platform = "android",
        latestVersion = latest,
        minimumSupportedVersion = minimum,
        forceUpdate = force,
        updatePolicy = policy,
        releaseChannel = "stable",
        downloadUrl = "https://cafebazaar.ir/app/ir.roozyaar.app",
        sha256 = "a".repeat(64),
        publishedAt = "2026-11-28T10:00:00Z",
        versionCode = versionCode
    )

    private fun available(decision: UpdateDecision): UpdateDecision.Available {
        assertTrue(decision is UpdateDecision.Available)
        return decision as UpdateDecision.Available
    }

    @Test
    fun newOptionalReleaseIsNotMandatory() {
        val decision = available(UpdatePolicyEngine.evaluate(manifest(), "1.0.0", 1))
        assertFalse(decision.mandatory)
    }

    @Test
    fun forcedPolicyBecomesMandatoryOnlyWithForceFlag() {
        val forced = available(UpdatePolicyEngine.evaluate(manifest(policy = "forced", force = true), "1.0.0", 1))
        assertTrue(forced.mandatory)

        val disabled = available(UpdatePolicyEngine.evaluate(manifest(policy = "forced", force = false), "1.0.0", 1))
        assertFalse(disabled.mandatory)
    }

    @Test
    fun minimumPolicyForcesOnlyOlderVersions() {
        val older = available(UpdatePolicyEngine.evaluate(manifest(policy = "minimum_version", force = true), "0.9.9", 1))
        assertTrue(older.mandatory)

        val equal = available(UpdatePolicyEngine.evaluate(manifest(policy = "minimum_version", force = true), "1.0.0", 1))
        assertFalse(equal.mandatory)
    }

    @Test
    fun optionalPolicyNeverForcesEvenIfFlagIsSet() {
        val decision = available(UpdatePolicyEngine.evaluate(manifest(policy = "optional", force = true), "0.9.0", 1))
        assertFalse(decision.mandatory)
    }

    @Test
    fun equalOrLowerVersionIsUpToDate() {
        assertTrue(UpdatePolicyEngine.evaluate(manifest(latest = "1.0.0"), "1.0.0", 1) is UpdateDecision.UpToDate)
        assertTrue(UpdatePolicyEngine.evaluate(manifest(latest = "0.9.5", minimum = null), "1.0.0", 1) is UpdateDecision.UpToDate)
    }

    @Test
    fun versionCodeDowngradeIsRejected() {
        assertTrue(UpdatePolicyEngine.evaluate(manifest(versionCode = 1), "1.0.0", 1) is UpdateDecision.Invalid)
    }

    @Test
    fun invalidMinimumIsRejected() {
        assertTrue(UpdatePolicyEngine.evaluate(manifest(minimum = "2.0.0"), "1.0.0", 1) is UpdateDecision.Invalid)
    }
}