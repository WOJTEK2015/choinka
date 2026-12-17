package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

data class FestiveAdItem(
    val id: Int,
    val sponsor: String,
    val headline: String,
    val subtitle: String,
    val ctaLabel: String,
    val detailText: String,
    val accentColor: Color,
    val icon: ImageVector
)

private val DefaultFestiveAds = listOf(
    FestiveAdItem(
        id = 1,
        sponsor = "SzkłoArt Kraków",
        headline = "Ręcznie malowane bombki szklane",
        subtitle = "Zimowa kolekcja limitowana -20%",
        ctaLabel = "Sprawdź",
        detailText = "Odkryj tradycyjne polskie bombki dmuchane ustnie i zdobione prawdziwym złotem płatkowym.",
        accentColor = Color(0xFFD63B49),
        icon = Icons.Default.Redeem
    ),
    FestiveAdItem(
        id = 2,
        sponsor = "Piernikowa Chatka",
        headline = "Aromatyczne pierniki z Torunia",
        subtitle = "Zestawy prezentowe pod choinkę",
        ctaLabel = "Zobacz",
        detailText = "Korzenne pierniczki na naturalnym miodzie w świątecznych puszkach – idealne na prezent dla bliskich.",
        accentColor = Color(0xFFE09132),
        icon = Icons.Default.Cookie
    ),
    FestiveAdItem(
        id = 3,
        sponsor = "Kolędy FM",
        headline = "Świąteczne radio bez przerw",
        subtitle = "Najpiękniejsze polskie kolędy 24/7",
        ctaLabel = "Słuchaj",
        detailText = "Włącz nastrojową muzykę świąteczną w tle podczas wspólnego ubierania choinki z rodziną.",
        accentColor = Color(0xFF39A276),
        icon = Icons.Default.MusicNote
    ),
    FestiveAdItem(
        id = 4,
        sponsor = "Zimowy Jarmark",
        headline = "Grzane kakao i rękodzieło",
        subtitle = "Stoiska świąteczne w Twoim mieście",
        ctaLabel = "Więcej",
        detailText = "Odwiedź lokalny jarmark bożonarodzeniowy i znajdź naturalne stroiki, świece woskowe oraz prezenty.",
        accentColor = Color(0xFF4EB8E5),
        icon = Icons.Default.Storefront
    ),
    FestiveAdItem(
        id = 5,
        sponsor = "Kawa pod Choinkę",
        headline = "Zimowa mieszanka z cynamonem",
        subtitle = "Świeżo palone ziarna na chłodne wieczory",
        ctaLabel = "Odkryj",
        detailText = "Wyjątkowa kawa o nutach czekolady, pomarańczy i cynamonu na długie grudniowe poranki.",
        accentColor = Color(0xFFB56733),
        icon = Icons.Default.LocalCafe
    ),
    FestiveAdItem(
        id = 6,
        sponsor = "Poczta Mikołaja",
        headline = "Spersonalizowane listy od Mikołaja",
        subtitle = "Wyślij magiczną niespodziankę dzieciom",
        ctaLabel = "Zamów",
        detailText = "Pięknie ilustrowany list z pieczęcią lakową i imieniem Twojego dziecka dostarczony przed Wigilią.",
        accentColor = Color(0xFFF4C152),
        icon = Icons.Default.CardGiftcard
    )
)

const val AD_ROTATION_INTERVAL_MS = 30_000L

@Composable
fun RotatingAdBanner(
    modifier: Modifier = Modifier,
    initialOffset: Int = 0,
    testTag: String = "rotating_ad_banner"
) {
    val ads = remember { DefaultFestiveAds }
    var currentIndex by remember(initialOffset) {
        mutableIntStateOf(((initialOffset % ads.size) + ads.size) % ads.size)
    }
    var inspectedAd by remember { mutableStateOf<FestiveAdItem?>(null) }
    val progressAnim = remember { Animatable(0f) }

    LaunchedEffect(initialOffset) {
        while (true) {
            progressAnim.snapTo(0f)
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(
                    durationMillis = AD_ROTATION_INTERVAL_MS.toInt(),
                    easing = LinearEasing
                )
            )
            currentIndex = (currentIndex + 1) % ads.size
        }
    }

    val currentAd = ads[currentIndex]
    val progress = progressAnim.value

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { inspectedAd = currentAd }
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            AnimatedContent(
                targetState = currentAd,
                transitionSpec = {
                    (slideInVertically { it / 2 } + fadeIn(tween(300))) togetherWith
                        (slideOutVertically { -it / 2 } + fadeOut(tween(250)))
                },
                label = "ad_banner_transition"
            ) { ad ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(ad.accentColor.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ad.icon,
                            contentDescription = null,
                            tint = ad.accentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                            ) {
                                Text(
                                    text = "Reklama",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                )
                            }
                            Text(
                                text = ad.headline,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${ad.sponsor} • ${ad.subtitle}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ad.accentColor.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, ad.accentColor.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = ad.ctaLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Subtle 30s countdown indicator bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction = progress.coerceIn(0f, 1f))
                        .height(2.dp)
                        .background(currentAd.accentColor.copy(alpha = 0.75f))
                )
            }
        }
    }

    inspectedAd?.let { ad ->
        AlertDialog(
            onDismissRequest = { inspectedAd = null },
            icon = {
                Icon(
                    imageVector = ad.icon,
                    contentDescription = null,
                    tint = ad.accentColor,
                    modifier = Modifier.size(32.dp)
                )
            },
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = ad.sponsor,
                        style = MaterialTheme.typography.labelMedium,
                        color = ad.accentColor
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = ad.headline,
                        style = MaterialTheme.typography.titleLarge
                    )
                }
            },
            text = {
                Text(
                    text = ad.detailText,
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(onClick = { inspectedAd = null }) {
                    Text("Zamknij")
                }
            }
        )
    }
}
