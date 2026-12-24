package com.awakening.calisthenics

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import io.github.sceneview.SceneView
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberMainLightNode
import io.github.sceneview.rememberMaterialLoader
import io.github.sceneview.rememberModelLoader
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.math.Position
import io.github.sceneview.math.Direction
import io.github.sceneview.math.Size
import io.github.sceneview.node.ModelNode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject

private data class BestiaryDeity(
    val name: String,
    val mythology: String,
    val towerId: String,
    val towerName: String,
    val emblem: String,
    val asset: String,
    val bodyPlan: String,
    val silhouette: String,
    val materials: String,
    val signatureProp: String,
    val signaturePose: String,
    val animationProfile: String,
    val visualIdentity: String,
    val combatIdentity: String,
    val signatureAbilities: List<AbilityProfile>
)

private data class AbilityProfile(val name: String, val role: String, val effect: String, val phase: Int, val cooldownSeconds: Int, val energyCost: Int)

private data class BestiaryTower(val id: String, val name: String, val culture: String)

private suspend fun readBestiaryManifest(context: android.content.Context): Pair<List<BestiaryTower>, List<BestiaryDeity>> =
    withContext(Dispatchers.IO) {
        val root = context.assets.open("models/mythic_model_manifest.json").bufferedReader().use { JSONObject(it.readText()) }
        val towersJson = root.getJSONArray("towers")
        val towers = (0 until towersJson.length()).map { i ->
            val item = towersJson.getJSONObject(i)
            BestiaryTower(item.getString("id"), item.getString("name"), item.getString("culture"))
        }
        val deitiesJson = root.getJSONArray("deities")
        val deities = (0 until deitiesJson.length()).map { i ->
            val item = deitiesJson.getJSONObject(i)
            BestiaryDeity(
                item.getString("deity"), item.getString("mythology"), item.getString("towerId"),
                item.getString("towerName"), item.optString("emblem", "✦"), item.getString("asset"),
                item.optString("bodyPlan"), item.optString("silhouetteBrief"),
                item.optJSONArray("materialPalette")?.let { palette -> (0 until palette.length()).joinToString(" • ") { palette.optString(it) } }.orEmpty(),
                item.optString("signatureProp"), item.optString("signaturePose"),
                item.optString("animationProfile"), item.optString("visualIdentity"), item.optString("combatIdentity"),
                item.optJSONArray("abilityProfiles")?.let { profiles -> (0 until profiles.length()).map { index ->
                    val profile = profiles.getJSONObject(index)
                    AbilityProfile(profile.optString("name"), profile.optString("role", "ASSAUT"), profile.optString("effect"), profile.optInt("phase", index + 1), profile.optInt("cooldownSeconds"), profile.optInt("energyCost"))
                } }.orEmpty()
            )
        }
        towers to deities
    }

@Composable
fun MythicBestiaryDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    var towers by remember { mutableStateOf<List<BestiaryTower>>(emptyList()) }
    var deities by remember { mutableStateOf<List<BestiaryDeity>>(emptyList()) }
    var selectedTower by rememberSaveable { mutableStateOf("greek") }
    var selectedAsset by rememberSaveable { mutableStateOf("models/deities/greek/zeus.glb") }
    var manifestError by remember { mutableStateOf(false) }
    var previewYaw by rememberSaveable { mutableFloatStateOf(0f) }
    var previewZoom by rememberSaveable { mutableFloatStateOf(1f) }

    LaunchedEffect(context) {
        runCatching { readBestiaryManifest(context) }
            .onSuccess { (loadedTowers, loadedDeities) ->
                towers = loadedTowers
                deities = loadedDeities
                if (loadedDeities.isNotEmpty()) selectedAsset = loadedDeities.first().asset
            }
            .onFailure { manifestError = true }
    }

    val towerDeities = remember(deities, selectedTower) { deities.filter { it.towerId == selectedTower } }
    val selectedDeity = remember(deities, selectedAsset) { deities.firstOrNull { it.asset == selectedAsset } }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Column(
            Modifier.fillMaxSize().background(Color(0xFF080B12)).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("BESTIAIRE MYTHOLOGIQUE", color = Color(0xFFE2C18A), fontSize = 17.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                    Text("144 divinités • 12 panthéons • aperçu 3D individuel", color = Color(0xFF9BAAC0), fontSize = 10.sp)
                }
                TextButton(onClick = onDismiss) { Text("FERMER", color = Color(0xFFE2C18A)) }
            }

            if (manifestError) {
                Text("Impossible de lire le catalogue mythologique.", color = Color(0xFFFF8B80))
            } else if (towers.isEmpty()) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFE2C18A))
                }
            } else {
                Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    towers.forEach { tower ->
                        FilterChip(
                            selected = selectedTower == tower.id,
                            onClick = {
                                selectedTower = tower.id
                                deities.firstOrNull { it.towerId == tower.id }?.let { selectedAsset = it.asset }
                                previewYaw = 0f
                                previewZoom = 1f
                            },
                            label = { Text(tower.culture.removePrefix("Mythologie "), fontSize = 10.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF4A3828),
                                selectedLabelColor = Color(0xFFFFDDA8),
                                labelColor = Color(0xFFB7C0D0)
                            )
                        )
                    }
                }

                Card(
                    Modifier.fillMaxWidth().weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF111827))
                ) {
                    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            Modifier.fillMaxWidth().weight(1f).background(Color(0xFF080D17))
                                .pointerInput(selectedAsset) {
                                    detectTransformGestures { _, pan, zoomChange, _ ->
                                        previewYaw = (previewYaw + pan.x * 0.7f) % 360f
                                        previewZoom = (previewZoom * zoomChange).coerceIn(0.65f, 1.8f)
                                    }
                                }
                        ) {
                            val engine = rememberEngine()
                            val modelLoader = rememberModelLoader(engine)
                            val materialLoader = rememberMaterialLoader(engine)
                            val cameraNode = rememberCameraNode(engine)
                            val model = rememberModelInstance(modelLoader, selectedAsset)
                            SceneView(
                                modifier = Modifier.fillMaxSize(),
                                engine = engine,
                                modelLoader = modelLoader,
                                materialLoader = materialLoader,
                                cameraNode = cameraNode,
                                cameraManipulator = null,
                                onFrame = {
                                    cameraNode.lookAt(
                                        eye = Position(0f, 2.45f, 6.4f),
                                        center = Position(0f, 1.05f, 0f),
                                        up = Direction(0f, 1f, 0f)
                                    )
                                },
                                mainLightNode = rememberMainLightNode(engine) { intensity = 28_000f }
                            ) {
                                model?.let {
                                    ModelNode(
                                        modelInstance = it,
                                        scaleToUnits = 2.65f * previewZoom,
                                        position = Position(0f, 0f, 0f),
                                        autoAnimate = true,
                                        apply = { rotation = io.github.sceneview.math.Rotation(y = previewYaw) }
                                    )
                                }
                            }
                            Row(
                                Modifier.align(Alignment.TopCenter).padding(top = 7.dp)
                                    .background(Color(0xAA080B12), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Text("GLISSER : ROTATION • PINCER : ZOOM", color = Color(0xFFCBD3E0), fontSize = 8.sp)
                                TextButton(onClick = { previewZoom = (previewZoom - 0.15f).coerceAtLeast(0.65f) }) { Text("−", color = Color(0xFFE2C18A)) }
                                Text("${(previewZoom * 100).toInt()}%", color = Color(0xFFE2C18A), fontSize = 9.sp)
                                TextButton(onClick = { previewZoom = (previewZoom + 0.15f).coerceAtMost(1.8f) }) { Text("+", color = Color(0xFFE2C18A)) }
                                TextButton(onClick = { previewYaw = 0f; previewZoom = 1f }) { Text("RESET", color = Color(0xFFE2C18A), fontSize = 8.sp) }
                            }
                            if (model == null) {
                                Text("CHARGEMENT DU MODÈLE…", color = Color(0xFFE2C18A), fontSize = 11.sp,
                                    modifier = Modifier.align(Alignment.BottomCenter).padding(12.dp))
                            }
                        }
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(selectedDeity?.emblem.orEmpty() + "  " + (selectedDeity?.name ?: "Sélectionne une divinité"), color = Color(0xFFFFDDA8), fontSize = 18.sp, fontWeight = FontWeight.Black)
                            Text(selectedDeity?.mythology.orEmpty(), color = Color(0xFF9BAAC0), fontSize = 10.sp)
                            selectedDeity?.let { deity ->
                                if (deity.bodyPlan.isNotBlank()) {
                                    Text("FORME : ${deity.bodyPlan.replace('_', ' ').uppercase()}", color = Color(0xFFE2C18A), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                                if (deity.silhouette.isNotBlank()) Text(deity.silhouette, color = Color(0xFFD0D7E2), fontSize = 9.sp)
                                if (deity.signatureProp.isNotBlank()) Text("ATTRIBUT : ${deity.signatureProp}", color = Color(0xFFE8D3AF), fontSize = 9.sp)
                                if (deity.signaturePose.isNotBlank()) Text("POSE : ${deity.signaturePose}", color = Color(0xFFB7C0D0), fontSize = 9.sp)
                                if (deity.materials.isNotBlank()) Text("MATÉRIAUX : ${deity.materials}", color = Color(0xFFB7C0D0), fontSize = 9.sp)
                                if (deity.animationProfile.isNotBlank()) Text("ANIMATION : ${deity.animationProfile}", color = Color(0xFFB7C0D0), fontSize = 9.sp)
                                val combatPhases = deity.animationProfile.split("/").map { it.trim() }.filter { it.isNotBlank() }.take(3)
                                if (combatPhases.isNotEmpty()) {
                                    Text("PHASES DE COMBAT", color = Color(0xFFE2C18A), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                    Row(
                                        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        combatPhases.forEachIndexed { index, phase ->
                                            Column(
                                                Modifier.widthIn(min = 92.dp, max = 145.dp)
                                                    .background(Color(0xFF202B3B), RoundedCornerShape(9.dp))
                                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Text(
                                                    when (index) {
                                                        0 -> "I • POSTURE"
                                                        1 -> "II • ASSAUT"
                                                        else -> "III • APOGÉE"
                                                    },
                                                    color = Color(0xFFE2C18A),
                                                    fontSize = 8.sp,
                                                    fontWeight = FontWeight.Black
                                                )
                                                Text(phase, color = Color(0xFFD0D7E2), fontSize = 9.sp, lineHeight = 12.sp)
                                            }
                                        }
                                    }
                                }
                                if (deity.combatIdentity.isNotBlank()) Text(deity.combatIdentity, color = Color(0xFFFFDDA8), fontSize = 9.sp)
                                if (deity.signatureAbilities.isNotEmpty()) {
                                    Text("CAPACITÉS SIGNATURE", color = Color(0xFFE2C18A), fontSize = 9.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        deity.signatureAbilities.forEach { ability ->
                                            Column(
                                                Modifier.fillMaxWidth().background(Color(0xFF202B3B), RoundedCornerShape(8.dp))
                                                    .padding(horizontal = 9.dp, vertical = 7.dp),
                                                verticalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    Text("${ability.phase.toString().padStart(2, '0')}  •  ${ability.name}", color = Color(0xFFFFDDA8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                                    Spacer(Modifier.weight(1f))
                                                    Text(ability.role, color = Color(0xFFE2C18A), fontSize = 8.sp, fontWeight = FontWeight.Black)
                                                }
                                                Text(ability.effect, color = Color(0xFFD0D7E2), fontSize = 8.sp, lineHeight = 11.sp)
                                                Text("Recharge ${ability.cooldownSeconds}s  •  Énergie ${ability.energyCost}", color = Color(0xFF9BAAC0), fontSize = 8.sp)
                                            }
                                        }
                                    }
                                }
                                else if (deity.visualIdentity.isNotBlank()) Text(deity.visualIdentity, color = Color(0xFFB7C0D0), fontSize = 9.sp)
                            }
val deityIndex = towerDeities.indexOfFirst { it.asset == selectedAsset }
                            Row(
                                Modifier.fillMaxWidth().padding(top = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TextButton(
                                    enabled = deityIndex > 0,
                                    onClick = {
                                        selectedAsset = towerDeities[deityIndex - 1].asset
                                        previewYaw = 0f
                                        previewZoom = 1f
                                    }
                                ) { Text("‹ PRÉCÉDENTE", color = if (deityIndex > 0) Color(0xFFE2C18A) else Color(0xFF596273), fontSize = 9.sp) }
                                Text((deityIndex + 1).toString() + " / " + towerDeities.size, color = Color(0xFF9BAAC0), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                TextButton(
                                    enabled = deityIndex >= 0 && deityIndex < towerDeities.lastIndex,
                                    onClick = {
                                        selectedAsset = towerDeities[deityIndex + 1].asset
                                        previewYaw = 0f
                                        previewZoom = 1f
                                    }
                                ) { Text("SUIVANTE ›", color = if (deityIndex >= 0 && deityIndex < towerDeities.lastIndex) Color(0xFFE2C18A) else Color(0xFF596273), fontSize = 9.sp) }
                            }
                            Text(selectedDeity?.asset.orEmpty(), color = Color(0xFF6F829F), fontSize = 8.sp)
                        }
                    }
                }

                Text("DIVINITÉS • ${towerDeities.size}/12", color = Color(0xFFE2C18A), fontSize = 10.sp, fontWeight = FontWeight.Black, letterSpacing = 1.sp)
                LazyColumn(
                    Modifier.fillMaxWidth().heightIn(max = 190.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    items(towerDeities, key = { it.asset }) { deity ->
                        val active = deity.asset == selectedAsset
                        Row(
                            Modifier.fillMaxWidth().background(
                                if (active) Color(0xFF3B3025) else Color(0xFF151D2B),
                                RoundedCornerShape(10.dp)
                            ).clickable {
                                selectedAsset = deity.asset
                                previewYaw = 0f
                                previewZoom = 1f
                            }.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(deity.emblem, fontSize = 17.sp)
                            Spacer(Modifier.width(10.dp))
                            Text(deity.name, color = if (active) Color(0xFFFFDDA8) else Color(0xFFE1E5EC), fontSize = 12.sp, fontWeight = if (active) FontWeight.Bold else FontWeight.Medium, modifier = Modifier.weight(1f))
                            if (active) Text("APERÇU", color = Color(0xFFFFDDA8), fontSize = 8.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }
    }
}
