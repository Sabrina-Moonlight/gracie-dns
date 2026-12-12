package com.eyalm.adns.data.provider

/**
 * Reglas de la lista de DNS personalizados guardados, sin tocar el almacenamiento
 * (así se pueden probar con tests normales).
 */
data class SavedCustomDnsList(
    val hostnames: List<String> = emptyList(),
    val names: Map<String, String> = emptyMap(),
) {
    /** Añade el host al final si no estaba. Un nombre no vacío se guarda (o reemplaza al anterior). */
    fun add(hostname: String, name: String? = null): SavedCustomDnsList {
        val cleanName = name?.trim()?.takeIf { it.isNotEmpty() }
        val newNames = if (cleanName != null) names + (hostname to cleanName) else names
        val newHostnames = if (hostname in hostnames) hostnames else hostnames + hostname
        return SavedCustomDnsList(newHostnames, newNames)
    }

    /** Quita el host y también su nombre. */
    fun remove(hostname: String): SavedCustomDnsList =
        SavedCustomDnsList(hostnames.filterNot { it == hostname }, names - hostname)

    fun entries(): List<SavedCustomDns> = hostnames.map { SavedCustomDns(it, names[it]) }
}
