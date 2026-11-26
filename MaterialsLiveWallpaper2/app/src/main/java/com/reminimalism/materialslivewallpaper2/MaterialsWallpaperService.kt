package com.reminimalism.materialslivewallpaper2

import android.app.ActivityManager
import android.app.WallpaperColors
import android.content.Context
import android.opengl.GLSurfaceView
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder

class MaterialsWallpaperService : WallpaperService()
{
    override fun onCreateEngine(): Engine
    {
        return MaterialsWallpaperEngine()
    }

    inner class MaterialsWallpaperEngine : Engine()
    {
        inner class WallpaperGLSurfaceView(context: Context) : GLSurfaceView(context)
        {
            override fun getHolder(): SurfaceHolder
            {
                return surfaceHolder
            }

            fun onDestroy()
            {
                onDetachedFromWindow()
            }
        }

        private var glSurfaceView: WallpaperGLSurfaceView? = null
        private var renderer: MaterialsWallpaperRenderer? = null

        override fun onComputeColors(): WallpaperColors?
        {
            return renderer?.getWallpaperColors()
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?)
        {
            super.onCreate(surfaceHolder)

            glSurfaceView = WallpaperGLSurfaceView(this@MaterialsWallpaperService)

            val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
            val configurationInfo = activityManager.deviceConfigurationInfo
            val supportsESVersion = configurationInfo.reqGlEsVersion >= GLVersion

            if (!supportsESVersion)
                return

            glSurfaceView?.setEGLContextClientVersion(GLVersionMajor)
            glSurfaceView?.preserveEGLContextOnPause = true
            renderer = MaterialsWallpaperRenderer(
                this@MaterialsWallpaperService, this
            )
            glSurfaceView?.setRenderer(renderer)
        }

        override fun onVisibilityChanged(visible: Boolean)
        {
            super.onVisibilityChanged(visible)

            if (visible)
            {
                glSurfaceView?.onResume()
                renderer?.onResume()
            }
            else
            {
                glSurfaceView?.onPause()
                renderer?.onPause()
            }
        }

        override fun onDestroy()
        {
            // TODO: Debug: Where's the GL error coming from when closing the wallpaper preview?
            // Logcat error: call to OpenGL ES API with no current context (logged once per thread).
            // When: 1. Go to the app, 2. Click 'Set Wallpaper', 3. Go back => Here it happens.
            // Find out: Where to destroy these?
            renderer?.onDestroy()
            glSurfaceView?.onDestroy()

            super.onDestroy()
        }
    }
}