package com.eyalm.adns.data.provider

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Un DNS personalizado guardado: su host y, si lo tiene, un nombre (por ejemplo, el del dispositivo de ControlD). */
data class SavedCustomDns(val hostname: String, val name: String?)

/** Guarda en el teléfono la lista de DNS personalizados que el usuario añadió. Las reglas están en [SavedCustomDnsList]. */
object SavedCustomDnsStore {
    private const val KEY = "saved_custom_dns"
    private const val NAMES_KEY = "saved_custom_dns_names"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences("adns_settings", Context.MODE_PRIVATE)

    fun list(context: Context): List<String> = read(context).hostnames

    /** La lista completa con sus nombres, leída una sola vez (para pintar la pantalla sin releer el disco). */
    fun entries(context: Context): List<SavedCustomDns> = read(context).entries()

    fun add(context: Context, hostname: String, name: String? = null): List<String> =
        read(context).add(hostname, name).also { write(context, it) }.hostnames

    fun remove(context: Context, hostname: String): List<String> =
        read(context).remove(hostname).also { write(context, it) }.hostnames

    /** Nombre opcional de un DNS guardado (por ejemplo, el del dispositivo de ControlD). */
    fun getName(context: Context, hostname: String): String? = read(context).names[hostname]

    private fun read(context: Context): SavedCustomDnsList {
        val prefs = prefs(context)
        val hostnames = runCatching {
            val array = JSONArray(prefs.getString(KEY, null) ?: return@runCatching emptyList())
            (0 until array.length()).map { array.getString(it) }
        }.getOrDefault(emptyList())
        val names = runCatching {
            val obj = JSONObject(prefs.getString(NAMES_KEY, null) ?: return@runCatching emptyMap())
            obj.keys().asSequence()
                .mapNotNull { key -> obj.optString(key, "").takeIf { it.isNotBlank() }?.let { key to it } }
                .toMap()
        }.getOrDefault(emptyMap())
        return SavedCustomDnsList(hostnames, names)
    }

    private fun write(context: Context, list: SavedCustomDnsList) {
        val names = JSONObject().also { obj -> list.names.forEach { (host, name) -> obj.put(host, name) } }
        prefs(context).edit()
            .putString(KEY, JSONArray(list.hostnames).toString())
            .putString(NAMES_KEY, names.toString())
            .apply()
    }
}
