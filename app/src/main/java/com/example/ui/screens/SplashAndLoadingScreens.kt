package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.Sheru3DLogo
import com.example.ui.components.SheruLionAvatar
import com.example.ui.theme.SheruBorder
import com.example.ui.theme.SheruBrightGold
import com.example.ui.theme.SheruElectricBlue
import com.example.ui.theme.SheruObsidian
import com.example.ui.theme.SheruRoyalGold
import com.example.ui.theme.SheruSurface
import com.example.ui.theme.SheruTextMuted
import com.example.ui.theme.SheruTextPrimary
import com.example.ui.theme.SheruTextSecondary
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
  val scale = remember { Animatable(0.84f) }
  val alpha = remember { Animatable(0f) }

  LaunchedEffect(Unit) {
    alpha.animateTo(1f, animationSpec = tween(550))
    scale.animateTo(1f, animationSpec = tween(650, easing = FastOutSlowInEasing))
    delay(1100)
    onFinished()
  }

  Box(
    contentAlignment = Alignment.Center,
    modifier =
      Modifier.fillMaxSize()
        .background(
          Brush.radialGradient(
            colors = listOf(Color(0xFF0E1B36), SheruObsidian, Color.Black),
            radius = 1200f,
          )
        )
        .clickable { onFinished() },
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier.padding(24.dp).scale(scale.value).alpha(alpha.value),
    ) {
      SheruLionAvatar(size = 172.dp, cornerRadius = 28.dp)
      Spacer(modifier = Modifier.height(26.dp))
      Sheru3DLogo(compact = false)
      Spacer(modifier = Modifier.height(34.dp))
      Text(
        text = "OPEN WORLD 3D SIMULATOR",
        color = SheruElectricBlue,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 3.sp,
      )
    }
  }
}

@Composable
fun LoadingScreen(onLoaded: () -> Unit) {
  val progress = remember { Animatable(0f) }
  val tips = remember {
    listOf(
      "Walk up to any supercar or superbike in Downtown to enter and drive.",
      "Park on glowing blue Fuel Pads in the city to recharge Fuel and Nitro.",
      "Switch between Daylight and Night Neon themes anytime from Pause or Settings.",
      "Customize Sheru's royal crown, shades, gold chains, and outfits in Character Select.",
    )
  }
  var tipIndex by remember { mutableIntStateOf(0) }

  LaunchedEffect(Unit) {
    progress.animateTo(
      targetValue = 1f,
      animationSpec = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
    )
    delay(200)
    onLoaded()
  }

  LaunchedEffect(Unit) {
    while (true) {
      delay(950)
      tipIndex = (tipIndex + 1) % tips.size
    }
  }

  Box(modifier = Modifier.fillMaxSize().background(SheruObsidian)) {
    Image(
      painter = painterResource(id = R.drawable.sheru_city_backdrop_1796412533689),
      contentDescription = null,
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize().alpha(0.38f),
    )
    Box(
      modifier =
        Modifier.fillMaxSize()
          .background(
            Brush.verticalGradient(
              listOf(SheruObsidian.copy(alpha = 0.85f), SheruObsidian.copy(alpha = 0.55f), SheruObsidian)
            )
          )
    )

    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxSize().padding(horizontal = 28.dp, vertical = 48.dp),
    ) {
      Spacer(modifier = Modifier.height(12.dp))

      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        SheruLionAvatar(size = 116.dp, cornerRadius = 22.dp)
        Spacer(modifier = Modifier.height(18.dp))
        Sheru3DLogo(compact = false)
      }

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth(),
      ) {
        Row(
          horizontalArrangement = Arrangement.SpaceBetween,
          modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        ) {
          Text(
            text = "LOADING OPEN WORLD ASSETS",
            color = SheruTextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.6.sp,
          )
          Text(
            text = "${(progress.value * 100).toInt()}%",
            color = SheruRoyalGold,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
          )
        }
        Box(
          modifier =
            Modifier.fillMaxWidth()
              .height(10.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(SheruSurface)
              .border(1.dp, SheruBorder, RoundedCornerShape(6.dp))
        ) {
          Box(
            modifier =
              Modifier.fillMaxWidth(progress.value.coerceIn(0.02f, 1f))
                .fillMaxHeight()
                .background(Brush.horizontalGradient(listOf(SheruElectricBlue, SheruBrightGold, SheruRoyalGold)))
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = tips[tipIndex],
          color = SheruTextPrimary.copy(alpha = 0.85f),
          fontSize = 13.sp,
          textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = "LOW-POLY OPTIMIZED ENGINE",
          color = SheruTextMuted,
          fontSize = 10.sp,
          letterSpacing = 1.8.sp,
        )
      }
    }
  }
}
