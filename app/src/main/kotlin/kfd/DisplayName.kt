package kfd

fun displayName(name: String?): String {
    if (name == null || name.trim().isEmpty()) {
        return "Гость"
    }
    return name.trim()
}
