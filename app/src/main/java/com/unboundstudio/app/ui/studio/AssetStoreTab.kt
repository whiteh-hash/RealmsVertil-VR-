package com.unboundstudio.app.ui.studio

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.unboundstudio.app.assets.AssetKind
import com.unboundstudio.app.assets.AssetLicenseRecord
import com.unboundstudio.app.assets.AssetSource
import com.unboundstudio.app.assets.CatalogAsset
import com.unboundstudio.app.ui.theme.JetBrainsMonoFontFamily

@Composable
fun AssetStoreTab(state: StudioUiState, vm: StudioViewModel) {
    LaunchedEffect(state.assetSource) {
        if (state.assetSource != AssetSource.COLLECTION &&
            state.assetResults.none { it.source == state.assetSource } &&
            !state.assetSearching &&
            state.assetStoreError == null
        ) {
            vm.buscarAssets()
        }
    }

    val displayedItems = if (state.assetSource == AssetSource.COLLECTION) {
        state.cachedAssets.filter { item ->
            (state.assetKind == AssetKind.ALL || item.kind == state.assetKind) &&
                (state.assetQuery.isBlank() ||
                    item.title.contains(state.assetQuery, ignoreCase = true) ||
                    item.author.contains(state.assetQuery, ignoreCase = true))
        }.sortedByDescending { it.isFavorite }
    } else {
        state.assetResults.filter { it.source == state.assetSource }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 640.dp)
                .testTag("asset_store_list"),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tienda CC0 y Colección",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = state.activeProject?.let {
                                "Proyecto activo: ${it.sheet.nombre} (${it.assetIds.size} assets)"
                            } ?: "Poly Haven, ambientCG y caché local verificada CC0/CC-BY",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        onClick = { vm.selectTab(StudioTab.ESTUDIO) },
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.primaryContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = "Volver al viewport 3D",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = "Viewport 3D",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    AssetSource.entries.forEach { src ->
                        val label = if (src == AssetSource.COLLECTION) {
                            "${src.label} (${state.cachedAssets.size})"
                        } else {
                            src.label
                        }
                        FilterChip(
                            selected = state.assetSource == src,
                            onClick = { vm.setAssetSource(src) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("asset_source_${src.id}"),
                            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedTextField(
                        value = state.assetQuery,
                        onValueChange = { vm.updateAssetQuery(it) },
                        singleLine = true,
                        placeholder = {
                            Text(
                                "Buscar roca, madera, cielo, ladrillo…",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        },
                        textStyle = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("asset_search_input"),
                    )
                    Button(
                        onClick = { vm.buscarAssets() },
                        enabled = !state.assetSearching && state.assetSource != AssetSource.COLLECTION,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("asset_search_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = "Buscar assets CC0",
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    if (state.assetSource != AssetSource.COLLECTION) {
                        IconButton(
                            onClick = { vm.buscarAssets(forceRefresh = true) },
                            enabled = !state.assetSearching,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("asset_refresh_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Actualizar catálogo CC0",
                            )
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AssetKind.entries.forEach { kind ->
                        FilterChip(
                            selected = state.assetKind == kind,
                            onClick = { vm.setAssetKind(kind) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("asset_kind_${kind.id}"),
                            label = { Text(kind.label, style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                    if (state.assetSource == AssetSource.POLY_HAVEN) {
                        FilterChip(
                            selected = state.assetLodOnly,
                            onClick = { vm.toggleAssetLodOnly() },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("asset_lod_filter"),
                            label = { Text("Solo LODs", style = MaterialTheme.typography.labelMedium) },
                        )
                    }
                }
            }

            state.assetStoreStatus?.let { status ->
                item {
                    Surface(
                        shape = MaterialTheme.shapes.small,
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.testTag("asset_store_status"),
                    ) {
                        Text(
                            text = status,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                        )
                    }
                }
            }

            state.assetStoreError?.let { err ->
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("asset_store_error"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = err,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.weight(1f).padding(end = 8.dp),
                            )
                            OutlinedButton(
                                onClick = { vm.buscarAssets() },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("asset_retry_button"),
                            ) {
                                Text("Reintentar", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (state.assetSearching) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.testTag("asset_loading_card"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "Buscando en ${state.assetSource.label}…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            } else if (displayedItems.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.testTag("asset_empty_card"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text(
                                text = if (state.assetSource == AssetSource.COLLECTION) {
                                    "Tu colección CC0 está vacía"
                                } else {
                                    "Sin resultados para mostrar"
                                },
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = if (state.assetSource == AssetSource.COLLECTION) {
                                    "Descarga modelos, texturas PBR o cielos HDRI desde Poly Haven o ambientCG para usarlos sin conexión."
                                } else {
                                    "Prueba otra palabra clave o cambia de fuente/categoría."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            } else {
                items(displayedItems, key = { it.id }) { asset ->
                    AssetCatalogCard(
                        asset = asset,
                        isDownloading = state.assetDownloadingIds.contains(asset.id),
                        isAttachedToProject = state.activeProject?.assetIds?.contains(asset.id) == true,
                        motorConectado = state.motorConectado,
                        onOpenDetail = { vm.abrirDetalleAsset(asset) },
                        onDownload = { vm.descargarAsset(asset) },
                        onAttachProject = { vm.adjuntarAssetAProyecto(asset) },
                        onImport3D = { vm.importarAssetEnEscena(asset) },
                        onToggleFavorite = { vm.alternarFavoritoAsset(asset.id) },
                        onRemoveCached = if (asset.isCached) {
                            { vm.eliminarAssetCache(asset.id) }
                        } else {
                            null
                        },
                    )
                }
            }

            if (state.assetSource == AssetSource.COLLECTION && state.assetLicenses.isNotEmpty()) {
                item {
                    LicenseManifestCard(licenses = state.assetLicenses)
                }
            }
        }

        BackHandler(enabled = state.selectedAssetForDetail != null) {
            vm.cerrarDetalleAsset()
        }

        state.selectedAssetForDetail?.let { detail ->
            val currentAsset = state.cachedAssets.firstOrNull { it.id == detail.id } ?: detail
            AssetDetailModal(
                asset = currentAsset,
                isDownloading = state.assetDownloadingIds.contains(currentAsset.id),
                isAttached = state.activeProject?.assetIds?.contains(currentAsset.id) == true,
                motorConectado = state.motorConectado,
                onDismiss = { vm.cerrarDetalleAsset() },
                onDownload = { vm.descargarAsset(currentAsset) },
                onAttach = { vm.adjuntarAssetAProyecto(currentAsset) },
                onToggleFavorite = { vm.alternarFavoritoAsset(currentAsset.id) },
                onImport3D = {
                    vm.cerrarDetalleAsset()
                    vm.importarAssetEnEscena(currentAsset)
                },
            )
        }
    }
}

@Composable
private fun AssetCatalogCard(
    asset: CatalogAsset,
    isDownloading: Boolean,
    isAttachedToProject: Boolean,
    motorConectado: Boolean,
    onOpenDetail: () -> Unit,
    onDownload: () -> Unit,
    onAttachProject: () -> Unit,
    onImport3D: () -> Unit,
    onToggleFavorite: () -> Unit,
    onRemoveCached: (() -> Unit)?,
) {
    val kindIcon = when (asset.kind) {
        AssetKind.MODEL_3D, AssetKind.ALL -> Icons.Filled.ViewInAr
        AssetKind.PBR_MATERIAL -> Icons.Filled.Layers
        AssetKind.HDRI_SKY -> Icons.Filled.Landscape
    }

    Card(
        onClick = onOpenDetail,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
        border = BorderStroke(
            1.dp,
            if (isAttachedToProject) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("asset_card_${asset.id}"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                ) {
                    Icon(
                        imageVector = kindIcon,
                        contentDescription = asset.kind.label,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = asset.title,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = "${asset.source.label} · ${asset.author} · ${asset.license}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (asset.isCached) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("asset_fav_${asset.id}"),
                    ) {
                        Icon(
                            imageVector = if (asset.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                            contentDescription = "Favorito",
                            tint = if (asset.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                AssetBadge(text = asset.kind.label)
                AssetBadge(text = asset.license, highlight = true)
                AssetBadge(text = asset.resolution)
                if (asset.hasLods) {
                    AssetBadge(text = "LODs")
                }
                if (asset.isCached) {
                    AssetBadge(text = "En caché", highlight = true)
                }
                if (isAttachedToProject) {
                    AssetBadge(text = "En proyecto", highlight = true)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (!asset.isCached) {
                    OutlinedButton(
                        onClick = onDownload,
                        enabled = !isDownloading,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .testTag("asset_download_${asset.id}"),
                    ) {
                        if (isDownloading) {
                            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(
                                imageVector = Icons.Filled.Download,
                                contentDescription = null,
                                modifier = Modifier.size(14.dp).padding(end = 3.dp),
                            )
                            Text("Descargar", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                        }
                    }
                } else if (onRemoveCached != null) {
                    IconButton(
                        onClick = onRemoveCached,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("asset_delete_${asset.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteOutline,
                            contentDescription = "Borrar caché",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }

                FilledTonalButton(
                    onClick = onAttachProject,
                    enabled = !isDownloading,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("asset_attach_${asset.id}"),
                ) {
                    Icon(
                        imageVector = if (isAttachedToProject) Icons.Filled.CheckCircle else Icons.Filled.AddCircleOutline,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp).padding(end = 3.dp),
                    )
                    Text(
                        if (isAttachedToProject) "En proyecto" else "Al proyecto",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                    )
                }

                Button(
                    onClick = onImport3D,
                    enabled = !isDownloading && motorConectado,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("asset_import_${asset.id}"),
                ) {
                    Text("Importar 3D", style = MaterialTheme.typography.labelMedium, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun AssetBadge(text: String, highlight: Boolean = false) {
    Surface(
        shape = MaterialTheme.shapes.small,
        color = if (highlight) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        border = BorderStroke(
            1.dp,
            if (highlight) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outline,
        ),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontSize = 10.sp,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
        )
    }
}

@Composable
private fun LicenseManifestCard(licenses: List<AssetLicenseRecord>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("asset_license_manifest_card"),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = "Manifiesto de licencias",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Manifiesto de Licencias (${licenses.size})",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            licenses.forEach { rec ->
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = MaterialTheme.colorScheme.background.copy(alpha = 0.7f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "${rec.title} · ${rec.license}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${rec.source} · Autor: ${rec.author}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        if (rec.godotPath.isNotBlank()) {
                            Text(
                                text = rec.godotPath,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AssetDetailModal(
    asset: CatalogAsset,
    isDownloading: Boolean,
    isAttached: Boolean,
    motorConectado: Boolean,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
    onAttach: () -> Unit,
    onToggleFavorite: () -> Unit,
    onImport3D: () -> Unit,
) {
    val sizeBytes = if (asset.cachedSizeBytes > 0L) {
        asset.cachedSizeBytes
    } else {
        asset.downloadFiles.sumOf { it.sizeBytes }
    }
    val sizeLabel = when {
        sizeBytes >= 1_048_576L -> "%.1f MB".format(sizeBytes / 1_048_576.0)
        sizeBytes >= 1024L -> "${sizeBytes / 1024L} KB"
        sizeBytes > 0L -> "$sizeBytes B"
        else -> "Estándar móvil (${asset.resolution})"
    }
    val trisLabel = asset.triangleEstimate?.let { "$it triángulos" } ?: "Presupuesto móvil ≤ 25k"

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.65f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss,
            )
            .padding(16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
                .testTag("asset_detail_dialog"),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = asset.title,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (asset.isCached) {
                        IconButton(
                            onClick = onToggleFavorite,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("asset_detail_favorite_button"),
                        ) {
                            Icon(
                                imageVector = if (asset.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Alternar favorito",
                                tint = if (asset.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                Text(
                    text = "Fuente: ${asset.source.label} · Autor: ${asset.author}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Licencia verificada: ${asset.license} · Tipo: ${asset.kind.label} · Resolución: ${asset.resolution}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.tertiary,
                )
                Text(
                    text = "Tamaño: $sizeLabel · Geometría: $trisLabel",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (asset.categories.isNotEmpty() || asset.tags.isNotEmpty()) {
                    Text(
                        text = (asset.categories + asset.tags).distinct().take(8).joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (asset.godotPbrMaps.isNotEmpty()) {
                    Text(
                        text = "Mapas PBR: ${asset.godotPbrMaps.keys.joinToString(", ")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
                if (asset.godotEntryPath.isNotBlank()) {
                    Text(
                        text = "Ruta Godot: ${asset.godotEntryPath}",
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("asset_detail_close_button"),
                    ) {
                        Text("Cerrar")
                    }
                    if (!asset.isCached) {
                        OutlinedButton(
                            onClick = onDownload,
                            enabled = !isDownloading,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("asset_detail_download_button"),
                        ) {
                            Text("Descargar")
                        }
                    }
                    FilledTonalButton(
                        onClick = onAttach,
                        enabled = !isDownloading,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("asset_detail_attach_button"),
                    ) {
                        Text(if (isAttached) "Vinculado" else "Al proyecto")
                    }
                    Button(
                        onClick = onImport3D,
                        enabled = !isDownloading && motorConectado,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("asset_detail_import_button"),
                    ) {
                        Text("Importar 3D")
                    }
                }
            }
        }
    }
}
