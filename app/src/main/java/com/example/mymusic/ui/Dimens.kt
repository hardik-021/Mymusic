package com.example.mymusic.ui

import androidx.compose.ui.unit.dp

object Dimens {
    // Spacing scale
    val Space2 = 2.dp
    val Space4 = 4.dp
    val Space6 = 6.dp
    val Space8 = 8.dp
    val Space10 = 10.dp
    val Space12 = 12.dp
    val Space14 = 14.dp
    val Space16 = 16.dp
    val Space18 = 18.dp
    val Space20 = 20.dp
    val Space24 = 24.dp
    val Space32 = 32.dp

    // Corner radii
    val CornerLarge = 28.dp
    val CornerSmall = 16.dp
    val ProgressRadius = 4.dp
    val ProgressSmallRadius = 3.dp
    val CircleClipRadius = 400.dp

    // Screen & section spacing
    val ScreenHorizontal = Space16
    val PlayerHorizontal = Space20
    val EmptyPadding = Space32
    val TopBarHeight = 56.dp
    val TopBarHorizontal = Space4
    val TabEdgePadding = Space8
    val ListBottomPadding = Space16
    val ScreenBottomPadding = Space24
    val SettingsBottomPadding = Space32

    // Row & card spacing
    val RowHorizontal = Space16
    val RowVertical = Space6
    val RowEndPadding = Space4
    val SettingRowVertical = Space14
    val CardPadding = Space20
    val CardPaddingMedium = Space18
    val CardPaddingCompact = Space16
    val SmallCardPadding = Space14
    val QrInnerPadding = Space10

    // Elevations & borders
    val ElevationNone = 0.dp
    val ElevationLow = 2.dp
    val MiniPlayerElevation = 4.dp
    val BottomNavElevation = 6.dp
    val BorderHairline = 1.dp
    val BorderSelected = 3.dp
    val ProgressStroke = 2.dp
    val BlurRadius = 28.dp

    // Floating app shell & gesture metrics
    val BottomDockPadding = Space12
    val BottomDockGap = Space8
    val BottomNavHeight = 64.dp
    val BottomNavInnerPadding = Space6
    val BottomNavIndicatorWidth = 52.dp
    val BottomNavIndicatorHeight = 28.dp
    val BottomNavIconSize = 20.dp
    val MiniPlayerHorizontal = Space12
    val MiniPlayerVertical = Space10
    val MiniPlayerProgressHeight = 3.dp
    val MiniPlayerHeight = 76.dp
    val MiniPlayerTopProgressHeight = 2.dp
    val MiniPlayerDockedArt = 56.dp
    val SongRowLargeHeight = 72.dp
    val SongRowArtLarge = 64.dp
    val SongRowArtCorner = 12.dp
    val SongsPillHeight = 56.dp
    val TabUnderlineWidth = 28.dp
    val TabUnderlineHeight = 3.dp
    val BadgeDotSize = 8.dp
    val FastScrollerWidth = 24.dp
    val FastScrollerBubbleSize = 52.dp
    const val DrawerWidthFraction = 0.85f
    const val TabInactiveAlpha = 0.55f
    val SliderTouchHeight = 48.dp
    val SliderTrackHeight = 4.dp
    val SliderThumbSize = 18.dp
    val SliderHaloRestingSize = 34.dp
    val SliderHaloDraggingSize = 42.dp
    val SliderTickSize = 3.dp
    val SliderBubbleOffsetY = (-34).dp
    const val SliderTrackInactiveAlpha = 0.18f
    const val SliderHaloAlpha = 0.24f
    val DragHandleWidth = 36.dp
    val DragHandleHeight = 4.dp
    val DragHandleTouchSize = 48.dp
    val GridMinCellWidth = 156.dp
    const val PressScaleDown = 0.96f
    val SwipeDismissThreshold = 110.dp
    const val SwipeDismissVelocityPx = 650f
    const val SwipeDampFactor = 1f
    const val AlphaDragHandle = 0.30f

    // Component sizes
    val MiniPlayerArt = 44.dp
    val SearchThumbSize = 48.dp
    val SongRowArt = 56.dp
    val RecapSongArt = 46.dp
    val RecapIconBox = 44.dp
    val RecapAlbumBox = 40.dp
    val BadgeIconBox = 48.dp
    val BadgeRingSize = 60.dp
    val BadgeRingStroke = 5.dp
    val PlaylistCardArt = 64.dp
    val DetailArt = 96.dp
    val CoverPreviewSize = 112.dp
    val RecapRingSize = 52.dp
    val RecapRingStroke = 5.dp
    val ArtistAvatarSize = 96.dp
    val CarouselArt = 120.dp
    val DetailHeroArt = 192.dp
    val CollageGap = Space2
    val QrCodeSize = 216.dp
    val LyricsPaneHeight = 340.dp
    val LyricsEditorHeight = 260.dp
    val ThemeSwatchSize = 56.dp
    val ThemeSwatchInner = 24.dp
    val RankColumnWidth = 30.dp
    val ProgressHeight = 8.dp
    val ProgressSmallHeight = 6.dp

    // Button & icon sizes
    val PlayButtonSize = 64.dp
    val PlayButtonCompactSize = 56.dp
    val PlayButtonIcon = 34.dp
    val PlayButtonCompactIcon = 30.dp
    val VinylDiscSize = 236.dp
    val VinylLabelSize = 132.dp
    val RingArtSize = 198.dp
    val RingTrackSize = 256.dp
    val LightArtSize = 230.dp
    val ThemeCardWidth = 260.dp
    val ThemeCardHeight = 470.dp
    val ThemeCardCorner = 26.dp
    val ThemeNeighborOffset = 260.dp
    const val ThemeNeighborScale = 0.84f
    const val ThemeNeighborAlpha = 0.72f
    val PlayRingPadding = 7.dp
    val PlayRingCompactPadding = 6.dp
    val SkipButtonIcon = 34.dp
    val HeroIconSize = 34.dp
    val BannerIconSize = 28.dp
    val BadgeIconSize = 26.dp
    val ArtPlaceholderIcon = 24.dp
    val ArtPlaceholderLargeIcon = 56.dp
    val MediumIconSize = 20.dp
    val SmallIconSize = 18.dp
    val FavoriteIconSize = 16.dp
    val EqualizerBarWidth = 3.dp
    val EqualizerBarMaxHeight = 14.dp
    val EqualizerBarGap = 2.dp
    val NoPermissionIconBox = 72.dp
    val NoPermissionIconSize = 36.dp
    val SeekTrackHeight = 4.dp
    val SeekThumbSize = 12.dp
    val SeekThumbDraggingSize = 16.dp
    val NowPlayingTopBarHeight = 44.dp
    val ArtSwipeThreshold = 64.dp
    const val PlayRingFillAlpha = 0.18f
    const val PlayRingBorderAlpha = 0.34f

    // Vinyl geometry & opacities
    const val VinylOuterScale = 0.92f
    const val VinylCenterArtScale = 0.46f
    const val VinylGrooveStartFactor = 0.54f
    const val VinylGrooveEndFactor = 0.97f
    const val VinylGrooveStepFactor = 0.05f
    const val VinylGrooveStrokePx = 1.5f
    const val VinylArmPivotX = 0.93f
    const val VinylArmPivotY = 0.07f
    const val VinylArmTipX = 0.66f
    const val VinylArmTipY = 0.50f
    const val VinylArmStrokePx = 8f
    const val VinylPivotRadiusPx = 20f
    const val VinylStylusRadiusPx = 12f
    const val VinylPlayAngleDeg = 0f
    const val VinylRestAngleDeg = -26f

    // Semantic alphas
    const val AlphaSecondary = 0.60f
    const val AlphaMuted = 0.72f
    const val AlphaOverlay = 0.55f
    const val AlphaSubtleTint = 0.12f
    const val AlphaChipSelected = 0.18f
    const val AlphaBusyDim = 0.55f
    const val MinBackdropDim = 0.2f
    const val MaxBackdropDim = 0.85f
}
