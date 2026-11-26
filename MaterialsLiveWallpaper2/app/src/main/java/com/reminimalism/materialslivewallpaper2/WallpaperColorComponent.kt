package com.reminimalism.materialslivewallpaper2

import android.app.WallpaperColors
import android.graphics.Color
import android.os.Build
import android.service.wallpaper.WallpaperService
import com.reminimalism.materialslivewallpaper2.PreferencesComponent.Companion.getBool

class WallpaperColorComponent(private val engine: WallpaperService.Engine) : Component()
{
    private var preferencesComponent: PreferencesComponent? = null

    private fun notifyEngine()
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1)
        {
            engine.notifyColorsChanged()
        }
    }

    fun getWallpaperColors(): WallpaperColors?
    {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1)
        {
            // TODO: Implement primary color calculation from settings?
            //       AND list all the preference keys in registerListener call.
            val primaryColor = Color.valueOf(1.0f, 1.0f, 1.0f)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
            {
                val darkTextEnabled = preferencesComponent.getBool(
                    DARK_TEXT_SUPPORT, DARK_TEXT_SUPPORT_DEFAULT
                )

                val hints = if (darkTextEnabled) WallpaperColors.HINT_SUPPORTS_DARK_TEXT else 0
                return WallpaperColors(
                    primaryColor, null, null, hints
                )
            }
            return WallpaperColors(primaryColor, null, null)
        }
        return null
    }

    override fun initialize()
    {
        preferencesComponent = getComponent()
    }

    override fun start()
    {
        notifyEngine()

        preferencesComponent?.registerListener(
            this, arrayListOf(DARK_TEXT_SUPPORT)
        ) {
            notifyEngine()
        }
    }

    override fun update()
    {
    }

    override fun stop()
    {
    }
}