package xtr.compound

import org.junit.Assert.*
import org.junit.Test

class DesktopWindowStateTest {
    @Test fun densityMultiplierUsesBaseDpiAndClampsToSupportedRange() {
        assertEquals(420, DisplayDensity.dpi(420, 1.0f))
        assertEquals(42, DisplayDensity.dpi(420, 0.1f))
        assertEquals(1680, DisplayDensity.dpi(420, 4.0f))
        assertEquals(1, DisplayDensity.dpi(0, 0.1f))
        assertEquals(1680, DisplayDensity.dpi(420, 10f))
    }

    @Test fun densityMultipliersAreQuantizedToTenths() {
        assertEquals(1.0f, AppearanceSettings.quantizeDensityMultiplier(1.04f), 0f)
        assertEquals(1.1f, AppearanceSettings.quantizeDensityMultiplier(1.06f), 0f)
        assertEquals(0.1f, AppearanceSettings.quantizeDensityMultiplier(0f), 0f)
        assertEquals(4.0f, AppearanceSettings.quantizeDensityMultiplier(8f), 0f)
    }

    @Test fun taskbarDensityIsCappedToPreserveMinimumWorkspace() {
        assertEquals(240, LauncherMenuGeometry.capTaskbarHeight(
            requestedHeightPx = 240,
            rootHeightPx = 800,
            fallbackRootHeightPx = 600,
            baseDensity = 1f
        ))
        assertEquals(20, LauncherMenuGeometry.capTaskbarHeight(
            requestedHeightPx = 240,
            rootHeightPx = 300,
            fallbackRootHeightPx = 600,
            baseDensity = 1f
        ))
    }

    @Test fun taskbarHeightUsesMeasuredFallbackAndNeverBecomesInvalid() {
        assertEquals(240, LauncherMenuGeometry.capTaskbarHeight(
            requestedHeightPx = 240,
            rootHeightPx = 0,
            fallbackRootHeightPx = 600,
            baseDensity = 1f
        ))
        assertEquals(1, LauncherMenuGeometry.capTaskbarHeight(
            requestedHeightPx = 0,
            rootHeightPx = 0,
            fallbackRootHeightPx = 0,
            baseDensity = 1f
        ))
    }

    @Test fun largeLauncherDensityLetsStartMenuOverlapTaskbarToKeepRoomForControls() {
        val bounds = LauncherMenuGeometry.calculate(
            rootHeightPx = 360,
            workspaceHeightPx = 120,
            baseDensity = 1f,
            densityScale = 4f,
            requestedHeightDp = 580
        )

        assertTrue(bounds.overlapsTaskbar)
        assertEquals(350, bounds.heightPx)
        assertEquals(10, bounds.bottomMarginPx)
    }

    @Test fun normalLauncherDensityKeepsStartMenuAboveTaskbar() {
        val bounds = LauncherMenuGeometry.calculate(
            rootHeightPx = 800,
            workspaceHeightPx = 740,
            baseDensity = 1f,
            densityScale = 1f,
            requestedHeightDp = 580
        )

        assertFalse(bounds.overlapsTaskbar)
        assertEquals(580, bounds.heightPx)
        assertEquals(10, bounds.bottomMarginPx)
    }

    @Test fun bottomRightCornerResizeChangesBothDimensionsWithinDesktop() {
        val bounds = WindowResizeGeometry.resize(
            TouchToResizeListener.BOTTOM_RIGHT,
            startX = 100f, startY = 80f, startWidth = 300, startHeight = 200,
            dx = 700, dy = 500, parentWidth = 800, parentHeight = 600, minSize = 160
        )
        assertEquals(WindowResizeGeometry.Bounds(100, 80, 700, 520), bounds)
    }

    @Test fun bottomLeftCornerResizeKeepsRightEdgeAndRespectsMinimum() {
        val bounds = WindowResizeGeometry.resize(
            TouchToResizeListener.BOTTOM_LEFT,
            startX = 100f, startY = 80f, startWidth = 300, startHeight = 200,
            dx = 250, dy = 40, parentWidth = 800, parentHeight = 600, minSize = 160
        )
        assertEquals(WindowResizeGeometry.Bounds(240, 80, 160, 240), bounds)
    }

    @Test fun topRightCornerResizeChangesBothDimensionsAndKeepsBottomEdge() {
        val bounds = WindowResizeGeometry.resize(
            TouchToResizeListener.TOP_RIGHT,
            startX = 100f, startY = 80f, startWidth = 300, startHeight = 200,
            dx = 100, dy = -30, parentWidth = 800, parentHeight = 600, minSize = 160
        )
        assertEquals(WindowResizeGeometry.Bounds(100, 50, 400, 230), bounds)
        assertEquals(280, bounds.y + bounds.height)
    }

    @Test fun topLeftCornerResizeKeepsBottomAndRightEdgesAndClampsToMinimum() {
        val bounds = WindowResizeGeometry.resize(
            TouchToResizeListener.TOP_LEFT,
            startX = 100f, startY = 80f, startWidth = 300, startHeight = 200,
            dx = 250, dy = 300, parentWidth = 800, parentHeight = 600, minSize = 160
        )
        assertEquals(WindowResizeGeometry.Bounds(240, 120, 160, 160), bounds)
        assertEquals(400, bounds.x + bounds.width)
        assertEquals(280, bounds.y + bounds.height)
    }

    @Test fun minimizeKeepsWindowStateAndRestoreShowsIt() {
        val state = DesktopWindowState(400, 600, 20, 30)
        state.minimize()
        assertTrue(state.minimized)
        assertFalse(state.closed)
        state.restore()
        assertFalse(state.minimized)
    }

    @Test fun maximizeAndRestoreRecoverBoundsClampedToDesktop() {
        val state = DesktopWindowState(400, 500, 40, 50)
        state.toggleMaximized(1000, 800)
        assertTrue(state.maximized)
        assertEquals(1000, state.width)
        assertEquals(800, state.height)
        state.toggleMaximized(700, 600)
        assertFalse(state.maximized)
        assertEquals(400, state.width)
        assertEquals(500, state.height)
        assertEquals(40, state.x)
        assertEquals(50, state.y)
    }

    @Test fun repeatedMinimizeAndCloseAreIdempotent() {
        val state = DesktopWindowState(400, 600)
        state.minimize()
        state.minimize()
        state.close()
        state.close()
        state.restore()
        assertTrue(state.closed)
        assertTrue(state.minimized)
    }

    @Test fun moveAndResizeStayInsideDesktopAndRespectMinimum() {
        val state = DesktopWindowState(400, 600)
        state.moveTo(900, 700, 1000, 800)
        assertEquals(600, state.x)
        assertEquals(200, state.y)
        state.resizeTo(20, 2000, 1000, 800)
        assertEquals(160, state.width)
        assertEquals(800, state.height)
        assertTrue(state.x <= 1000 - state.width)
    }

    @Test fun fullscreenFromNormalWindowRestoresNormalBounds() {
        val state = DesktopWindowState(420, 540, 60, 70)
        state.enterFullscreen(1920, 1080)
        assertTrue(state.fullscreen)
        assertFalse(state.maximized)
        assertEquals(1920, state.width)
        assertEquals(1080, state.height)
        state.moveTo(200, 200, 1920, 1080)
        state.resizeTo(300, 300, 1920, 1080)
        assertEquals(0, state.x)
        assertEquals(0, state.y)
        state.exitFullscreen(1920, 1020)
        assertFalse(state.fullscreen)
        assertFalse(state.maximized)
        assertEquals(420, state.width)
        assertEquals(540, state.height)
        assertEquals(60, state.x)
        assertEquals(70, state.y)
    }

    @Test fun fullscreenFromMaximizedWindowRestoresMaximizedAndThenNormalBounds() {
        val state = DesktopWindowState(400, 500, 50, 40)
        state.toggleMaximized(1280, 720)
        assertTrue(state.maximized)
        state.enterFullscreen(1280, 800)
        assertTrue(state.fullscreen)
        state.exitFullscreen(1280, 720)
        assertFalse(state.fullscreen)
        assertTrue(state.maximized)
        assertEquals(1280, state.width)
        assertEquals(720, state.height)
        state.toggleMaximized(1280, 720)
        assertFalse(state.maximized)
        assertEquals(400, state.width)
        assertEquals(500, state.height)
        assertEquals(50, state.x)
        assertEquals(40, state.y)
    }

    @Test fun closeClearsFullscreenFlag() {
        val state = DesktopWindowState(400, 600)
        state.enterFullscreen(1280, 800)
        state.close()
        assertTrue(state.closed)
        assertFalse(state.fullscreen)
    }
}
