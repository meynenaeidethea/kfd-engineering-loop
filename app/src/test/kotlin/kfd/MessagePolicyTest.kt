package kfd

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class MessagePolicyTest {
    @Test
    fun acceptsShortMessage() {
        assertTrue(canSendMessage("Привет"))
    }

    @Test
    fun rejectsMissingMessage() {
        assertFalse(canSendMessage(null))
    }

    @Test
    fun rejectsEmptyMessage() {
        assertFalse(canSendMessage(""))
    }

    @Test
    fun acceptsWhitespaceOnlyMessage() {
        assertTrue(canSendMessage("   "))
    }

    @Test
    fun acceptsMessageBelowLimit() {
        assertTrue(canSendMessage(text = "Да", maxLength = 3))
    }

    @Test
    fun acceptsMessageAtLimit() {
        assertTrue(canSendMessage(text = "Кот", maxLength = 3))
    }

    @Test
    fun rejectsMessageAboveLimit() {
        assertFalse(canSendMessage(text = "Коты", maxLength = 3))
    }

    @Test
    fun acceptsMessageAtDefaultLimit() {
        assertTrue(canSendMessage("А".repeat(140)))
    }

    @Test
    fun rejectsMessageAboveDefaultLimit() {
        assertFalse(canSendMessage("А".repeat(141)))
    }

    @Test
    fun rejectsMessageWithZeroLimit() {
        assertFalse(canSendMessage(text = "Да", maxLength = 0))
    }

    @Test
    fun rejectsMessageWithNegativeLimit() {
        assertFalse(canSendMessage(text = "Да", maxLength = -1))
    }
}
