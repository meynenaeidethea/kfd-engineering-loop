package kfd

fun canSendMessage(
    text: String?,
    maxLength: Int = 140
): Boolean {
    if (text == null || maxLength <= 0) return false

    return text.isNotEmpty() && text.length <= maxLength
}
