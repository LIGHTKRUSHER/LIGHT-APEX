package com.lightapex.omni

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/**
 * Apply & Verify engine with crash-safe snapshots.
 *
 * - Every settings/prop write in a command batch is snapshotted before it runs (first-write-wins),
 *   so the stored value is always the original stock value.
 * - Writes are read back afterwards and compared with the intended value; the report says
 *   "applied & verified" only when the read-back matches, otherwise "had no effect".
 * - The snapshot survives process death and reboots; a pending apply that never finished is
 *   auto-restored on the next app start, and an ongoing snapshot can be rolled back anytime
 *   through the restore guard notification or RESTORE DEFAULT SYSTEM.
 */
object ApexTx {

    const val PREFS_NAME = "light_apex_snapshot_v1"
    private const val KEY_DATA = "snapshot"
    private const val NOT_READY =
        "ERR: Shizuku/Root is not active! Tap the SHIZUKU badge at the top to connect."

    data class Target(val namespace: String, val key: String, val expected: String?) {
        val id: String get() = "$namespace:$key"
    }

    private data class Snap(val namespace: String, val key: String, val value: String?)

    data class Verification(
        val target: Target,
        val actual: String?,
        val passed: Boolean
    )

    private data class Store(
        val entries: LinkedHashMap<String, Snap> = LinkedHashMap(),
        val pkgs: LinkedHashSet<String> = LinkedHashSet(),
        var pending: Boolean = false
    )

    @Volatile
    private var inFlight = 0

    fun isInFlight(): Boolean = inFlight > 0

    private fun prefs(ctx: Context) =
        ctx.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private fun load(ctx: Context): Store {
        val raw = prefs(ctx).getString(KEY_DATA, null) ?: return Store()
        return try {
            val root = JSONObject(raw)
            val entries = LinkedHashMap<String, Snap>()
            val arr = root.optJSONArray("entries") ?: JSONArray()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val ns = o.optString("ns", "")
                val key = o.optString("key", "")
                if (ns.isBlank() || key.isBlank()) continue
                val value = if (o.has("value") && !o.isNull("value")) {
                    o.optString("value", "")
                } else {
                    null
                }
                entries["$ns:$key"] = Snap(ns, key, value)
            }
            val pkgs = LinkedHashSet<String>()
            val pArr = root.optJSONArray("pkgs") ?: JSONArray()
            for (i in 0 until pArr.length()) {
                val p = pArr.optString(i, "")
                if (p.isNotBlank()) pkgs.add(p)
            }
            Store(entries, pkgs, root.optBoolean("pending", false))
        } catch (_: Throwable) {
            Store()
        }
    }

    private fun save(ctx: Context, store: Store) {
        if (store.entries.isEmpty() && store.pkgs.isEmpty()) {
            prefs(ctx).edit().remove(KEY_DATA).apply()
            return
        }
        val root = JSONObject()
        val arr = JSONArray()
        for (s in store.entries.values) {
            val o = JSONObject()
            o.put("ns", s.namespace)
            o.put("key", s.key)
            if (s.value != null) o.put("value", s.value) else o.put("value", JSONObject.NULL)
            arr.put(o)
        }
        root.put("entries", arr)
        val pArr = JSONArray()
        for (p in store.pkgs) pArr.put(p)
        root.put("pkgs", pArr)
        root.put("pending", store.pending)
        prefs(ctx).edit().putString(KEY_DATA, root.toString()).apply()
    }

    fun count(ctx: Context): Int {
        val store = load(ctx)
        return store.entries.size + store.pkgs.size
    }

    fun hasSnapshot(ctx: Context): Boolean = count(ctx) > 0

    fun isPending(ctx: Context): Boolean = load(ctx).pending

    fun clear(ctx: Context) {
        prefs(ctx).edit().remove(KEY_DATA).apply()
    }

    /** Tuner active marks live in the app prefs; clear them after a successful restore. */
    fun clearTunerMarks(ctx: Context) {
        val appPrefs = ctx.applicationContext
            .getSharedPreferences(ApexProfiles.PREFS_NAME, Context.MODE_PRIVATE)
        val keys = appPrefs.all.keys.filter { it.startsWith("tuner_active::") }
        if (keys.isEmpty()) return
        val editor = appPrefs.edit()
        for (k in keys) editor.remove(k)
        editor.apply()
    }

    /**
     * Parses shell commands for settings put/delete and setprop writes.
     * The last write for a key in the batch wins, matching shell execution order.
     */
    fun parseWrites(commands: List<String>): List<Target> {
        val out = LinkedHashMap<String, Target>()
        val putRx = Regex(
            "^settings\\s+put\\s+(system|secure|global)\\s+(\\S+)\\s+(.+)$",
            RegexOption.IGNORE_CASE
        )
        val delRx = Regex(
            "^settings\\s+delete\\s+(system|secure|global)\\s+(\\S+)$",
            RegexOption.IGNORE_CASE
        )
        val propRx = Regex("^setprop\\s+(\\S+)\\s+(.+)$", RegexOption.IGNORE_CASE)
        for (raw in commands) {
            for (part in raw.split(";")) {
                val seg = part.trim()
                if (seg.isEmpty()) continue
                val put = putRx.matchEntire(seg)
                if (put != null) {
                    val value = unquote(put.groupValues[3].trim())
                    val t = Target(put.groupValues[1].lowercase(), put.groupValues[2], value.ifEmpty { null })
                    out[t.id] = t
                    continue
                }
                val del = delRx.matchEntire(seg)
                if (del != null) {
                    val t = Target(del.groupValues[1].lowercase(), del.groupValues[2], null)
                    out[t.id] = t
                    continue
                }
                val prop = propRx.matchEntire(seg)
                if (prop != null) {
                    val value = unquote(prop.groupValues[2].trim())
                    val t = Target("prop", prop.groupValues[1], value.ifEmpty { null })
                    out[t.id] = t
                }
            }
        }
        return out.values.toList()
    }

    private fun unquote(v: String): String {
        if (v.length >= 2) {
            val first = v.first()
            val last = v.last()
            if ((first == '"' && last == '"') || (first == '\'' && last == '\'')) {
                return v.substring(1, v.length - 1)
            }
        }
        return v
    }

    private fun readTargets(targets: List<Target>): Map<String, String?>? {
        if (targets.isEmpty()) return emptyMap()
        val marker = "__APEX_TX__"
        val cmd = targets.joinToString("; echo $marker; ") { t ->
            if (t.namespace == "prop") {
                "getprop ${t.key} 2>/dev/null"
            } else {
                "settings get ${t.namespace} ${t.key} 2>/dev/null"
            }
        }
        val out = ShellExecutor.exec(cmd).trim()
        if (out.startsWith("ERR")) return null
        val parts = out.split(marker)
        if (parts.size != targets.size) {
            val result = HashMap<String, String?>()
            for (t in targets) {
                val single = ShellExecutor.exec(
                    if (t.namespace == "prop") "getprop ${t.key} 2>/dev/null"
                    else "settings get ${t.namespace} ${t.key} 2>/dev/null"
                ).trim()
                if (single.startsWith("ERR")) return null
                result[t.id] = normalizeActual(single)
            }
            return result
        }
        val result = HashMap<String, String?>()
        targets.forEachIndexed { i, t ->
            result[t.id] = normalizeActual(parts[i])
        }
        return result
    }

    private fun normalizeActual(raw: String): String? {
        val v = raw.trim().lines().lastOrNull()?.trim() ?: ""
        if (v.isEmpty() || v == "null") return null
        return v
    }

    private fun matches(expected: String?, actual: String?): Boolean {
        val e = expected?.trim().orEmpty()
        val a = actual?.trim().orEmpty()
        if (e.isEmpty() || e.equals("null", true)) return a.isEmpty() || a.equals("null", true)
        if (e.equals("true", true)) return a == "1" || a.equals("true", true)
        if (e.equals("false", true)) return a == "0" || a.equals("false", true)
        val ed = e.toDoubleOrNull()
        val ad = a.toDoubleOrNull()
        if (ed != null && ad != null) return ed == ad
        return e.equals(a, ignoreCase = true)
    }

    private fun verify(targets: List<Target>): List<Verification> {
        if (targets.isEmpty()) return emptyList()
        val actual = readTargets(targets) ?: return targets.map { Verification(it, null, false) }
        return targets.map { t ->
            val a = actual[t.id]
            Verification(t, a, matches(t.expected, a))
        }
    }

    private fun capture(ctx: Context, targets: List<Target>, pkgs: List<String>): Boolean {
        val store = load(ctx)
        val newTargets = targets.filter { !store.entries.containsKey(it.id) }
        val values = if (newTargets.isEmpty()) {
            emptyMap()
        } else {
            readTargets(newTargets) ?: return false
        }
        var changed = false
        for (t in newTargets) {
            store.entries[t.id] = Snap(t.namespace, t.key, values[t.id])
            changed = true
        }
        for (p in pkgs) {
            if (p.isNotBlank() && p != "all" && store.pkgs.add(p)) changed = true
        }
        if (changed || store.entries.isNotEmpty() || store.pkgs.isNotEmpty()) {
            store.pending = true
            save(ctx, store)
        }
        return true
    }

    private fun markDone(ctx: Context) {
        val store = load(ctx)
        if ((store.entries.isEmpty() && store.pkgs.isEmpty()) || !store.pending) return
        store.pending = false
        save(ctx, store)
    }

    /**
     * Snapshots any new targets, executes the command batch, reads the targets back and returns
     * a verification report. Headline starts with OK (all verified / command sent) or WARN
     * (one or more writes had no effect) or ERR (shell not ready / snapshot failed).
     */
    fun apply(ctx: Context, label: String, commands: List<String>, pkg: String? = null): String {
        val effective = commands.map { it.trim() }.filter { it.isNotEmpty() }
        if (effective.isEmpty()) return "OK [$label]: Nothing to apply."
        if (!ShellExecutor.isShellReady()) return NOT_READY
        val targets = parseWrites(effective)
        val pkgs = if (!pkg.isNullOrBlank() && pkg != "all" && effective.any { it.contains(pkg) }) {
            listOf(pkg)
        } else {
            emptyList()
        }
        inFlight++
        var captured = false
        try {
            if (!capture(ctx, targets, pkgs)) {
                return "ERR [$label]: Could not snapshot original values; nothing applied."
            }
            captured = true
            val raw = ShellExecutor.exec(effective.joinToString("; ")).trim()
            val verifications = verify(targets)
            return formatApply(label, raw, verifications)
        } finally {
            if (captured) markDone(ctx)
            inFlight--
            RestoreNotifier.update(ctx)
        }
    }

    private fun formatApply(label: String, raw: String, verifications: List<Verification>): String {
        val lines = mutableListOf<String>()
        val meaningfulRaw = raw.isNotBlank() && raw != "OK: Executed successfully."
        if (verifications.isEmpty()) {
            if (raw.startsWith("ERR")) return raw
            lines += "OK [$label]: Command sent."
            if (meaningfulRaw) lines += raw
            return lines.joinToString("\n")
        }
        val failed = verifications.count { !it.passed }
        val passed = verifications.size - failed
        lines += if (failed == 0) {
            "OK [$label]: $passed/${verifications.size} settings applied & verified."
        } else {
            "WARN [$label]: $failed of ${verifications.size} settings had no effect."
        }
        if (meaningfulRaw) lines += raw
        for (v in verifications) {
            if (v.passed) {
                lines += "[VERIFY OK] ${v.target.id} = ${v.actual ?: "deleted"}"
            } else {
                lines += "[VERIFY FAIL] ${v.target.id}: expected ${v.target.expected ?: "deleted"}, read back ${v.actual ?: "empty"}"
            }
        }
        if (failed > 0) {
            lines += "Snapshot saved — use RESTORE ALL (notification) or RESTORE DEFAULT SYSTEM to roll back."
        }
        return lines.joinToString("\n")
    }

    /**
     * Restores every snapshotted value to its original stock value, resets power/thermal/game
     * overlay flags, verifies read-back and clears the snapshot on full success.
     */
    fun restoreAll(ctx: Context, currentPkg: String? = null): String {
        if (!ShellExecutor.isShellReady()) return NOT_READY
        val store = load(ctx)
        val pkgs = LinkedHashSet<String>()
        pkgs.addAll(store.pkgs)
        if (!currentPkg.isNullOrBlank() && currentPkg != "all") pkgs.add(currentPkg)
        val entries = store.entries.values.toList()

        val cmds = mutableListOf<String>()
        cmds += "cmd power set-fixed-performance-mode-enabled false"
        cmds += "cmd thermalservice reset"
        for (p in pkgs) {
            cmds += "cmd game mode standard $p"
            cmds += "cmd game reset $p"
            cmds += "cmd device_config delete game_overlay $p"
        }
        for (s in entries) {
            if (s.namespace == "prop") {
                if (s.value == null) cmds += "setprop ${s.key} \"\""
                else cmds += "setprop ${s.key} ${shellQuote(s.value)}"
            } else {
                if (s.value == null) cmds += "settings delete ${s.namespace} ${s.key}"
                else cmds += "settings put ${s.namespace} ${s.key} ${shellQuote(s.value)}"
            }
        }

        inFlight++
        try {
            val raw = ShellExecutor.exec(cmds.joinToString("; ")).trim()
            val targets = entries.map { Target(it.namespace, it.key, it.value) }
            val verifications = if (targets.isEmpty()) emptyList() else verify(targets)
            val failed = verifications.count { !it.passed }
            val lines = mutableListOf<String>()
            if (failed > 0) {
                lines += "WARN [RESTORE ALL]: $failed of ${verifications.size} settings could not be restored."
            } else if (verifications.isEmpty()) {
                lines += if (raw.startsWith("ERR")) {
                    raw
                } else {
                    "OK [RESTORE ALL]: Game mode, thermal & power flags reset to stock."
                }
            } else {
                lines += "OK [RESTORE ALL]: ${verifications.size} settings restored to original values" +
                    if (pkgs.isEmpty()) " + power/thermal flags reset." else " + game/thermal reset."
            }
            val firstIsRawError = lines.isNotEmpty() && lines.first().startsWith("ERR")
            if (raw.isNotBlank() && raw != "OK: Executed successfully." && !firstIsRawError) {
                lines += raw
            }
            for (v in verifications) {
                if (v.passed) {
                    lines += "[VERIFY OK] ${v.target.id} = ${v.actual ?: "deleted"}"
                } else {
                    lines += "[VERIFY FAIL] ${v.target.id}: expected ${v.target.expected ?: "deleted"}, read back ${v.actual ?: "empty"}"
                }
            }
            if (failed == 0) {
                clear(ctx)
                clearTunerMarks(ctx)
            } else {
                lines += "Snapshot kept — fix access and tap RESTORE ALL again."
            }
            return lines.joinToString("\n")
        } finally {
            inFlight--
            RestoreNotifier.update(ctx)
        }
    }

    private fun shellQuote(value: String): String = "'" + value.replace("'", "'\\''") + "'"
}
