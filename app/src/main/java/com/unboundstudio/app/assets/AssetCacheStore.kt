package com.unboundstudio.app.assets

import android.content.Context
import java.io.File
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import org.json.JSONArray
import org.json.JSONObject

interface AssetCacheRepository {
    val cachedAssetsFlow: StateFlow<List<CatalogAsset>>
    val licenseRecordsFlow: StateFlow<List<AssetLicenseRecord>>

    fun assetDirectoryFor(asset: CatalogAsset): File
    suspend fun saveCachedAsset(asset: CatalogAsset, attachedProjectId: String? = null)
    suspend fun toggleFavorite(assetId: String)
    suspend fun attachToProject(assetId: String, projectId: String)
    suspend fun removeCachedAsset(assetId: String)
}

class FileAssetCacheStore(context: Context) : AssetCacheRepository {

    private val storeDir = File(context.filesDir, "vertil_assets").apply { mkdirs() }
    private val godotAssetsDir = File(context.filesDir, "unbound/assets").apply { mkdirs() }
    private val cacheFile = File(storeDir, "catalog_cache.json")
    private val godotLicensesFile = File(godotAssetsDir, "licenses.json")
    private val mutex = Mutex()

    private val _cachedAssetsFlow = MutableStateFlow<List<CatalogAsset>>(emptyList())
    override val cachedAssetsFlow: StateFlow<List<CatalogAsset>> = _cachedAssetsFlow.asStateFlow()

    private val _licenseRecordsFlow = MutableStateFlow<List<AssetLicenseRecord>>(emptyList())
    override val licenseRecordsFlow: StateFlow<List<AssetLicenseRecord>> = _licenseRecordsFlow.asStateFlow()

    init {
        loadFromDisk()
    }

    override fun assetDirectoryFor(asset: CatalogAsset): File =
        File(godotAssetsDir, asset.safeFolderName()).apply { mkdirs() }

    private fun loadFromDisk() {
        if (!cacheFile.exists()) return
        runCatching {
            val root = JSONObject(cacheFile.readText())
            val assetsArr = root.optJSONArray("assets")
            val loadedAssets = buildList {
                if (assetsArr != null) {
                    for (i in 0 until assetsArr.length()) {
                        CatalogAsset.fromJson(assetsArr.optJSONObject(i))?.let { add(it) }
                    }
                }
            }
            val licArr = root.optJSONArray("licenses")
            val loadedLicenses = buildList {
                if (licArr != null) {
                    for (i in 0 until licArr.length()) {
                        AssetLicenseRecord.fromJson(licArr.optJSONObject(i))?.let { add(it) }
                    }
                }
            }
            _cachedAssetsFlow.value = loadedAssets
            _licenseRecordsFlow.value = loadedLicenses
        }
    }

    private fun persistLocked() {
        val root = JSONObject()
            .put("version", 1)
            .put("assets", JSONArray().apply { _cachedAssetsFlow.value.forEach { put(it.toJson()) } })
            .put("licenses", JSONArray().apply { _licenseRecordsFlow.value.forEach { put(it.toJson()) } })
        val tmp = File(storeDir, "catalog_cache.json.tmp")
        tmp.writeText(root.toString())
        if (!tmp.renameTo(cacheFile)) {
            cacheFile.writeText(root.toString())
            tmp.delete()
        }

        // Espejo del manifiesto para GodotBridgeAssets (user://unbound/assets/licenses.json)
        val godotMap = JSONObject()
        _licenseRecordsFlow.value.forEach { rec ->
            godotMap.put(rec.id, rec.toJson())
        }
        godotLicensesFile.parentFile?.mkdirs()
        godotLicensesFile.writeText(godotMap.toString(2))
    }

    override suspend fun saveCachedAsset(asset: CatalogAsset, attachedProjectId: String?) {
        if (!AssetLicensePolicy.isAllowed(asset.license)) return
        mutex.withLock {
            val existing = _cachedAssetsFlow.value.firstOrNull { it.id == asset.id }
            val saved = asset.copy(
                isCached = asset.godotEntryPath.isNotBlank() || asset.godotPbrMaps.isNotEmpty() || asset.isCached,
                isFavorite = existing?.isFavorite ?: asset.isFavorite,
            )
            _cachedAssetsFlow.value = listOf(saved) + _cachedAssetsFlow.value.filterNot { it.id == saved.id }

            val existingRec = _licenseRecordsFlow.value.firstOrNull { it.id == asset.id }
            val nextProjects = if (!attachedProjectId.isNullOrBlank()) {
                ((existingRec?.attachedProjectIds ?: emptyList()) + attachedProjectId).distinct()
            } else {
                existingRec?.attachedProjectIds ?: emptyList()
            }
            val rec = AssetLicenseRecord(
                id = saved.id,
                title = saved.title,
                source = saved.source.id,
                author = saved.author,
                license = saved.license,
                sourceUrl = saved.sourceUrl,
                kind = saved.kind.id,
                godotPath = saved.godotEntryPath.ifBlank { saved.godotPbrMaps.values.firstOrNull().orEmpty() },
                resolution = saved.resolution,
                triangleCount = saved.triangleEstimate,
                attachedProjectIds = nextProjects,
                updatedAtMs = System.currentTimeMillis(),
            )
            _licenseRecordsFlow.value = listOf(rec) + _licenseRecordsFlow.value.filterNot { it.id == rec.id }
            persistLocked()
        }
    }

    override suspend fun toggleFavorite(assetId: String) {
        mutex.withLock {
            _cachedAssetsFlow.value = _cachedAssetsFlow.value.map { item ->
                if (item.id == assetId) item.copy(isFavorite = !item.isFavorite) else item
            }
            persistLocked()
        }
    }

    override suspend fun attachToProject(assetId: String, projectId: String) {
        mutex.withLock {
            _licenseRecordsFlow.value = _licenseRecordsFlow.value.map { rec ->
                if (rec.id == assetId) {
                    rec.copy(
                        attachedProjectIds = (rec.attachedProjectIds + projectId).distinct(),
                        updatedAtMs = System.currentTimeMillis(),
                    )
                } else {
                    rec
                }
            }
            persistLocked()
        }
    }

    override suspend fun removeCachedAsset(assetId: String) {
        mutex.withLock {
            val target = _cachedAssetsFlow.value.firstOrNull { it.id == assetId }
            if (target != null) {
                File(godotAssetsDir, target.safeFolderName()).deleteRecursively()
            }
            _cachedAssetsFlow.value = _cachedAssetsFlow.value.filterNot { it.id == assetId }
            _licenseRecordsFlow.value = _licenseRecordsFlow.value.filterNot { it.id == assetId }
            persistLocked()
        }
    }
}
