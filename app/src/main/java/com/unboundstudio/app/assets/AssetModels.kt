package com.unboundstudio.app.assets

import org.json.JSONArray
import org.json.JSONObject

enum class AssetSource(val id: String, val label: String) {
    POLY_HAVEN("polyhaven", "Poly Haven"),
    AMBIENT_CG("ambientcg", "ambientCG"),
    COLLECTION("collection", "Mi colección");

    companion object {
        fun fromId(id: String?): AssetSource =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: POLY_HAVEN
    }
}

enum class AssetKind(val id: String, val label: String) {
    ALL("all", "Todos"),
    MODEL_3D("model", "Modelos 3D"),
    PBR_MATERIAL("material", "Texturas PBR"),
    HDRI_SKY("hdri", "Cielos HDRI");

    companion object {
        fun fromId(id: String?): AssetKind =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: ALL
    }
}

object AssetLicensePolicy {
    fun isAllowed(license: String?): Boolean {
        val norm = license?.trim()?.uppercase().orEmpty()
        if (norm.isEmpty()) return false
        if (norm.contains("NC") || norm.contains("ND") || norm.contains("PERSONAL") || norm.contains("PROPRIETARY")) {
            return false
        }
        return norm.contains("CC0") || norm.contains("CC-BY") || norm.contains("CC BY")
    }
}

data class AssetDownloadFile(
    val relativePath: String,
    val url: String,
    val role: String = "primary",
    val isZipArchive: Boolean = false,
    val sizeBytes: Long = 0L,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("relative_path", relativePath)
        .put("url", url)
        .put("role", role)
        .put("is_zip", isZipArchive)
        .put("size_bytes", sizeBytes)

    companion object {
        fun fromJson(json: JSONObject?): AssetDownloadFile? {
            if (json == null) return null
            val rel = json.optString("relative_path", "").trim()
            val url = json.optString("url", "").trim()
            if (rel.isEmpty() || url.isEmpty()) return null
            return AssetDownloadFile(
                relativePath = rel,
                url = url,
                role = json.optString("role", "primary"),
                isZipArchive = json.optBoolean("is_zip", false),
                sizeBytes = json.optLong("size_bytes", 0L),
            )
        }
    }
}

data class CatalogAsset(
    val id: String,
    val slug: String,
    val source: AssetSource,
    val kind: AssetKind,
    val title: String,
    val author: String,
    val license: String,
    val sourceUrl: String,
    val thumbnailUrl: String = "",
    val categories: List<String> = emptyList(),
    val tags: List<String> = emptyList(),
    val hasLods: Boolean = false,
    val triangleEstimate: Int? = null,
    val resolution: String = "1k",
    val downloadFiles: List<AssetDownloadFile> = emptyList(),
    val godotEntryPath: String = "",
    val godotPbrMaps: Map<String, String> = emptyMap(),
    val isCached: Boolean = false,
    val isFavorite: Boolean = false,
    val cachedSizeBytes: Long = 0L,
) {
    fun safeFolderName(): String =
        id.replace(Regex("[^a-zA-Z0-9._-]"), "_")

    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("slug", slug)
        .put("source", source.id)
        .put("kind", kind.id)
        .put("title", title)
        .put("author", author)
        .put("license", license)
        .put("source_url", sourceUrl)
        .put("thumbnail_url", thumbnailUrl)
        .put("categories", JSONArray(categories))
        .put("tags", JSONArray(tags))
        .put("has_lods", hasLods)
        .put("triangle_estimate", triangleEstimate ?: JSONObject.NULL)
        .put("resolution", resolution)
        .put("download_files", JSONArray().apply { downloadFiles.forEach { put(it.toJson()) } })
        .put("godot_entry_path", godotEntryPath)
        .put("godot_pbr_maps", JSONObject(godotPbrMaps))
        .put("is_cached", isCached)
        .put("is_favorite", isFavorite)
        .put("cached_size_bytes", cachedSizeBytes)

    companion object {
        fun fromJson(json: JSONObject?): CatalogAsset? {
            if (json == null) return null
            val id = json.optString("id", "").trim()
            if (id.isEmpty()) return null
            val mapsObj = json.optJSONObject("godot_pbr_maps")
            val maps = buildMap {
                if (mapsObj != null) {
                    mapsObj.keys().forEach { k ->
                        mapsObj.optString(k).takeIf { it.isNotBlank() }?.let { put(k, it) }
                    }
                }
            }
            val filesArr = json.optJSONArray("download_files")
            val files = buildList {
                if (filesArr != null) {
                    for (i in 0 until filesArr.length()) {
                        AssetDownloadFile.fromJson(filesArr.optJSONObject(i))?.let { add(it) }
                    }
                }
            }
            return CatalogAsset(
                id = id,
                slug = json.optString("slug", id),
                source = AssetSource.fromId(json.optString("source")),
                kind = AssetKind.fromId(json.optString("kind")),
                title = json.optString("title", id),
                author = json.optString("author", "CC0 Author"),
                license = json.optString("license", "CC0"),
                sourceUrl = json.optString("source_url", ""),
                thumbnailUrl = json.optString("thumbnail_url", ""),
                categories = jsonArrayToList(json.optJSONArray("categories")),
                tags = jsonArrayToList(json.optJSONArray("tags")),
                hasLods = json.optBoolean("has_lods", false),
                triangleEstimate = if (json.isNull("triangle_estimate")) null else json.optInt("triangle_estimate"),
                resolution = json.optString("resolution", "1k"),
                downloadFiles = files,
                godotEntryPath = json.optString("godot_entry_path", ""),
                godotPbrMaps = maps,
                isCached = json.optBoolean("is_cached", false),
                isFavorite = json.optBoolean("is_favorite", false),
                cachedSizeBytes = json.optLong("cached_size_bytes", 0L),
            )
        }

        private fun jsonArrayToList(arr: JSONArray?): List<String> {
            if (arr == null) return emptyList()
            return buildList {
                for (i in 0 until arr.length()) {
                    arr.optString(i).trim().takeIf { it.isNotEmpty() }?.let { add(it) }
                }
            }
        }
    }
}

data class AssetLicenseRecord(
    val id: String,
    val title: String,
    val source: String,
    val author: String,
    val license: String,
    val sourceUrl: String,
    val kind: String,
    val godotPath: String,
    val resolution: String = "1k",
    val triangleCount: Int? = null,
    val attachedProjectIds: List<String> = emptyList(),
    val updatedAtMs: Long = 0L,
) {
    fun toJson(): JSONObject = JSONObject()
        .put("id", id)
        .put("title", title)
        .put("source", source)
        .put("author", author)
        .put("license", license)
        .put("url", sourceUrl)
        .put("kind", kind)
        .put("godot_path", godotPath)
        .put("resolution", resolution)
        .put("triangle_count", triangleCount ?: JSONObject.NULL)
        .put("attached_project_ids", JSONArray(attachedProjectIds))
        .put("updated_at_ms", updatedAtMs)

    companion object {
        fun fromJson(json: JSONObject?): AssetLicenseRecord? {
            if (json == null) return null
            val id = json.optString("id", "").trim()
            if (id.isEmpty()) return null
            val projArr = json.optJSONArray("attached_project_ids")
            val projs = buildList {
                if (projArr != null) {
                    for (i in 0 until projArr.length()) {
                        projArr.optString(i).trim().takeIf { it.isNotEmpty() }?.let { add(it) }
                    }
                }
            }
            return AssetLicenseRecord(
                id = id,
                title = json.optString("title", id),
                source = json.optString("source", "polyhaven"),
                author = json.optString("author", "Unknown"),
                license = json.optString("license", "CC0"),
                sourceUrl = json.optString("url", ""),
                kind = json.optString("kind", "model"),
                godotPath = json.optString("godot_path", ""),
                resolution = json.optString("resolution", "1k"),
                triangleCount = if (json.isNull("triangle_count")) null else json.optInt("triangle_count"),
                attachedProjectIds = projs,
                updatedAtMs = json.optLong("updated_at_ms", 0L),
            )
        }
    }
}
