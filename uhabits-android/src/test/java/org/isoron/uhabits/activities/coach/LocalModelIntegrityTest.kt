package org.isoron.uhabits.activities.coach

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class LocalModelIntegrityTest {
    @Test fun computesKnownSha256Digest() {
        val file = File.createTempFile("ro_yesh_hash", ".txt")
        try {
            file.writeText("abc")
            assertEquals(
                "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
                LocalModelIntegrity.sha256(file)
            )
        } finally {
            file.delete()
        }
    }

    @Test fun changedContentProducesDifferentDigest() {
        val file = File.createTempFile("ro_yesh_hash", ".txt")
        try {
            file.writeText("model")
            val first = LocalModelIntegrity.sha256(file)
            file.writeText("changed")
            assertNotEquals(first, LocalModelIntegrity.sha256(file))
        } finally {
            file.delete()
        }
    }
}
