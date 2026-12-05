package com.supernova.launcher.tasker

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.core.graphics.drawable.toDrawable
import com.supernova.launcher.data.LauncherItem
import org.json.JSONObject
import java.io.File

data class SlotOverride(
    val label: String? = null,
    val icon: String? = null,      // "pkg:com.example.app" or "file:/sdcard/Tasker/icon.png"
    val tap: String? = null,       // Package name or Intent URI ("intent:#Intent;...")
    val swipeUp: String? = null,   // Package name or Intent URI
    val swipeDown: String? = null  // Package name or Intent URI
)

object TaskerSlotStore {
    private const val PREFS_NAME = "supernova_tasker_slots"
    private val cache = mutableMapOf<String, SlotOverride>()
    private val iconCache = LruCache<String, Drawable>(32)
    private var loaded = false

    // Any listener registered by LauncherActivity to trigger a live UI refresh
    var onSlotChanged: ((slotKey: String) -> Unit)? = null

    private fun ensureLoaded(context: Context) {
        if (loaded) return
        loaded = true
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.all.forEach { (key, raw) ->
            (raw as? String)?.let { jsonStr ->
                runCatching {
                    val obj = JSONObject(jsonStr)
                    cache[key] = SlotOverride(
                        label = obj.optString("label").takeIf { it.isNotEmpty() },
                        icon = obj.optString("icon").takeIf { it.isNotEmpty() },
                        tap = obj.optString("tap").takeIf { it.isNotEmpty() },
                        swipeUp = obj.optString("swipeUp").takeIf { it.isNotEmpty() },
                        swipeDown = obj.optString("swipeDown").takeIf { it.isNotEmpty() }
                    )
                }
            }
        }
    }

    /** Extracts the slot key if the item's label starts with '%' (e.g., "%weather" -> "weather"). */
    fun slotKeyFor(item: LauncherItem): String? {
        val rawLabel = item.appEdit?.customLabel
            ?: item.shortcutEdit?.customLabel
            ?: item.label
        return rawLabel.takeIf { it.startsWith("%") && it.length > 1 }?.substring(1)?.trim()
    }
    fun get(context: Context, slotKey: String): SlotOverride? {
        ensureLoaded(context)
        return cache[slotKey]
    }

    fun getForItem(context: Context, item: LauncherItem): SlotOverride? =
        slotKeyFor(item)?.let { get(context, it) }

    fun update(
        context: Context,
        slotKey: String,
        label: String? = null,
        icon: String? = null,
        tap: String? = null,
        swipeUp: String? = null,
        swipeDown: String? = null,
        clear: Boolean = false
    ) {
        ensureLoaded(context)
        val appCtx = context.applicationContext
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        if (clear) {
            cache.remove(slotKey)
            iconCache.remove(slotKey)
            prefs.edit().remove(slotKey).apply()
            onSlotChanged?.invoke(slotKey)
            return
        }

        val existing = cache[slotKey] ?: SlotOverride()
        val updated = SlotOverride(
            label = label ?: existing.label,
            icon = icon ?: existing.icon,
            tap = tap ?: existing.tap,
            swipeUp = swipeUp ?: existing.swipeUp,
            swipeDown = swipeDown ?: existing.swipeDown
        )
        cache[slotKey] = updated
        // Inside update(), replace `if (icon != null) iconCache.remove(slotKey)` with:
        if (icon != null) {
            iconCache.snapshot().keys.filter { it.startsWith("$slotKey|") }.forEach { iconCache.remove(it) }
        }

        val json = JSONObject().apply {
            updated.label?.let { put("label", it) }
            updated.icon?.let { put("icon", it) }
            updated.tap?.let { put("tap", it) }
            updated.swipeUp?.let { put("swipeUp", it) }
            updated.swipeDown?.let { put("swipeDown", it) }
        }
        prefs.edit().putString(slotKey, json.toString()).apply()
        onSlotChanged?.invoke(slotKey)
    }

    fun resolveIcon(context: Context, slotKey: String): Drawable? {
        val spec = get(context, slotKey)?.icon ?: return null
        val cacheKey = "$slotKey|$spec"
        iconCache.get(cacheKey)?.let { return it }

        val drawable: Drawable? = when {
            spec.startsWith("pkg:") -> {
                val pkg = spec.removePrefix("pkg:").trim()
                runCatching { context.packageManager.getApplicationIcon(pkg) }.getOrNull()
            }
            spec.startsWith("content://") -> {
                val uri = android.net.Uri.parse(spec.trim())
                runCatching {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream)?.toDrawable(context.resources)
                    }
                }.getOrNull()
            }
            spec.startsWith("file:") -> {
                val path = spec.removePrefix("file:").trim()
                val file = File(path)
                if (file.exists() && file.canRead()) {
                    BitmapFactory.decodeFile(file.absolutePath)?.toDrawable(context.resources)
                } else {
                    android.util.Log.w("TaskerSlotStore", "Cannot read icon file: $path (exists=${file.exists()}, canRead=${file.canRead()})")
                    null
                }
            }
            else -> null
        }
        if (drawable != null) iconCache.put(cacheKey, drawable)
        return drawable
    }
}