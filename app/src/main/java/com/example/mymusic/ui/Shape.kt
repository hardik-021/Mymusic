package com.example.mymusic.ui

import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes

object AppShapes {
    val Art = RoundedCornerShape(Dimens.CornerLarge)
    val ArtCompact = RoundedCornerShape(Dimens.CornerSmall)
    val Card = RoundedCornerShape(Dimens.CornerLarge)
    val SmallCard = RoundedCornerShape(Dimens.CornerSmall)
    val BottomSheet = RoundedCornerShape(topStart = Dimens.CornerLarge, topEnd = Dimens.CornerLarge)
    val Pill = CircleShape
    val ProgressTrack = RoundedCornerShape(Dimens.ProgressRadius)
    val ProgressTrackSmall = RoundedCornerShape(Dimens.ProgressSmallRadius)
}

val MyMusicShapes = Shapes(
    extraSmall = AppShapes.SmallCard,
    small = AppShapes.SmallCard,
    medium = AppShapes.Card,
    large = AppShapes.Card,
    extraLarge = AppShapes.Card,
)
