package com.example.lab5v2024_2025

import android.content.Context
import android.graphics.BitmapFactory
import android.opengl.GLSurfaceView
import android.opengl.GLUtils
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import android.opengl.GLU
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.max
import kotlin.math.sin

class MyRenderer : GLSurfaceView.Renderer {

    interface HitListener {
        fun onWallHit(hitCount: Int)
    }

    private var listener: HitListener? = null
    fun setHitListener(hitListener: HitListener?) {
        listener = hitListener
    }

    private lateinit var appContext: Context
    fun setContext(context: Context) {
        appContext = context
    }

    private var ballPosition = 0f
    private var ballVelocity = 0f
    private var currentAcceleration = 0f

    private var ballSize = 0.1f
    private var previousTimestamp: Long = System.currentTimeMillis()

    private val accelerationFactor = 0.2f
    private val maxVelocity = 1.0f

    private val circleSegments = 60

    private var hitCount = 0
    private var touchingWall = false

    private var fieldTextureId = 0
    private var ballTextureId = 0

    private lateinit var bgVertices: FloatBuffer
    private lateinit var bgTexCoords: FloatBuffer

    private var worldLeft = -1f
    private var worldRight = 1f
    private var worldBottom = -1f
    private var worldTop = 1f

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        gl?.glClearColor(0f, 0f, 0f, 1.0f)
        gl?.glDisable(GL10.GL_DEPTH_TEST)
        gl?.glEnable(GL10.GL_TEXTURE_2D)

        if (gl != null && ::appContext.isInitialized) {
            fieldTextureId = loadTexture(gl, R.drawable.tekstura_murawa)
            ballTextureId = loadTexture(gl, R.drawable.tekstura_pilka)
        }
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        gl?.glViewport(0, 0, width, height)
        gl?.glMatrixMode(GL10.GL_PROJECTION)
        gl?.glLoadIdentity()

        val aspectRatio = width.toFloat() / height.toFloat()
        worldLeft = -1.0f
        worldRight = 1.0f
        worldBottom = -1.0f / aspectRatio
        worldTop = 1.0f / aspectRatio

        if (gl != null) {
            GLU.gluOrtho2D(gl, worldLeft, worldRight, worldBottom, worldTop)
        }

        gl?.glMatrixMode(GL10.GL_MODELVIEW)
        gl?.glLoadIdentity()

        val longerEdge = max(width, height).toFloat()
        ballSize = 0.1f * longerEdge / min(width, height)

        ballPosition = 0f
        ballVelocity = 0f
        currentAcceleration = 0f
        previousTimestamp = System.currentTimeMillis()

        hitCount = 0
        touchingWall = false

        prepareBackgroundBuffers()
    }

    override fun onDrawFrame(gl: GL10?) {
        gl?.glClear(GL10.GL_COLOR_BUFFER_BIT)

        val currentTime = System.currentTimeMillis()
        var deltaSeconds = (currentTime - previousTimestamp) / 1000f
        previousTimestamp = currentTime
        if (deltaSeconds > 0.05f) deltaSeconds = 0.05f

        ballVelocity += currentAcceleration * accelerationFactor * deltaSeconds
        ballVelocity = max(-maxVelocity, min(maxVelocity, ballVelocity))

        ballPosition += ballVelocity * deltaSeconds

        val rightBoundary = 1f - ballSize
        val leftBoundary = -1f + ballSize

        var contactNow = false

        if (ballPosition > rightBoundary) {
            ballPosition = rightBoundary
            ballVelocity = -ballVelocity * 0.5f
            contactNow = true
        } else if (ballPosition < leftBoundary) {
            ballPosition = leftBoundary
            ballVelocity = -ballVelocity * 0.5f
            contactNow = true
        }

        if (contactNow && !touchingWall) {
            hitCount++
            listener?.onWallHit(hitCount)
        }
        touchingWall = contactNow

        if (gl != null) {
            drawField(gl)
            drawBall(gl)
        }
    }

    fun updateAcceleration(horizontalTilt: Float) {
        currentAcceleration = -horizontalTilt
    }

    private fun prepareBackgroundBuffers() {
        val vertices = floatArrayOf(
            worldLeft,  worldBottom,
            worldRight, worldBottom,
            worldLeft,  worldTop,
            worldRight, worldTop
        )

        val texCoords = floatArrayOf(
            0f, 1f,
            1f, 1f,
            0f, 0f,
            1f, 0f
        )

        val vb = ByteBuffer.allocateDirect(vertices.size * 4)
            .order(ByteOrder.nativeOrder())
        bgVertices = vb.asFloatBuffer()
        bgVertices.put(vertices)
        bgVertices.position(0)

        val tb = ByteBuffer.allocateDirect(texCoords.size * 4)
            .order(ByteOrder.nativeOrder())
        bgTexCoords = tb.asFloatBuffer()
        bgTexCoords.put(texCoords)
        bgTexCoords.position(0)
    }

    private fun drawField(gl: GL10) {
        gl.glLoadIdentity()
        gl.glBindTexture(GL10.GL_TEXTURE_2D, fieldTextureId)

        gl.glEnableClientState(GL10.GL_VERTEX_ARRAY)
        gl.glEnableClientState(GL10.GL_TEXTURE_COORD_ARRAY)

        gl.glVertexPointer(2, GL10.GL_FLOAT, 0, bgVertices)
        gl.glTexCoordPointer(2, GL10.GL_FLOAT, 0, bgTexCoords)

        gl.glDrawArrays(GL10.GL_TRIANGLE_STRIP, 0, 4)

        gl.glDisableClientState(GL10.GL_TEXTURE_COORD_ARRAY)
        gl.glDisableClientState(GL10.GL_VERTEX_ARRAY)
    }

    private fun drawBall(gl: GL10) {
        val circleVertices = FloatArray((circleSegments + 2) * 2)
        val circleTexCoords = FloatArray((circleSegments + 2) * 2)

        circleVertices[0] = 0f
        circleVertices[1] = 0f
        circleTexCoords[0] = 0.5f
        circleTexCoords[1] = 0.5f

        for (i in 0..circleSegments) {
            val angle = (2.0 * Math.PI * i / circleSegments).toFloat()
            val cx = ballSize * cos(angle.toDouble()).toFloat()
            val cy = ballSize * sin(angle.toDouble()).toFloat()

            val vi = (i + 1) * 2
            circleVertices[vi] = cx
            circleVertices[vi + 1] = cy

            val tx = 0.5f + 0.5f * cos(angle.toDouble()).toFloat()
            val ty = 0.5f + 0.5f * sin(angle.toDouble()).toFloat()
            circleTexCoords[vi] = tx
            circleTexCoords[vi + 1] = ty
        }

        val vb = ByteBuffer.allocateDirect(circleVertices.size * 4)
            .order(ByteOrder.nativeOrder())
        val vertexBuffer = vb.asFloatBuffer()
        vertexBuffer.put(circleVertices)
        vertexBuffer.position(0)

        val tb = ByteBuffer.allocateDirect(circleTexCoords.size * 4)
            .order(ByteOrder.nativeOrder())
        val texBuffer = tb.asFloatBuffer()
        texBuffer.put(circleTexCoords)
        texBuffer.position(0)

        gl.glLoadIdentity()
        gl.glTranslatef(ballPosition, 0f, 0f)
        gl.glBindTexture(GL10.GL_TEXTURE_2D, ballTextureId)

        gl.glColor4f(1f, 1f, 1f, 1f)

        gl.glEnableClientState(GL10.GL_VERTEX_ARRAY)
        gl.glEnableClientState(GL10.GL_TEXTURE_COORD_ARRAY)

        gl.glVertexPointer(2, GL10.GL_FLOAT, 0, vertexBuffer)
        gl.glTexCoordPointer(2, GL10.GL_FLOAT, 0, texBuffer)

        gl.glDrawArrays(GL10.GL_TRIANGLE_FAN, 0, circleSegments + 2)

        gl.glDisableClientState(GL10.GL_TEXTURE_COORD_ARRAY)
        gl.glDisableClientState(GL10.GL_VERTEX_ARRAY)
    }

    private fun loadTexture(gl: GL10, resId: Int): Int {
        val options = BitmapFactory.Options()
        options.inScaled = false
        val bitmap = BitmapFactory.decodeResource(appContext.resources, resId, options)

        val textures = IntArray(1)
        gl.glGenTextures(1, textures, 0)
        gl.glBindTexture(GL10.GL_TEXTURE_2D, textures[0])

        gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_MIN_FILTER, GL10.GL_LINEAR.toFloat())
        gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_MAG_FILTER, GL10.GL_LINEAR.toFloat())
        gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_WRAP_S, GL10.GL_CLAMP_TO_EDGE.toFloat())
        gl.glTexParameterf(GL10.GL_TEXTURE_2D, GL10.GL_TEXTURE_WRAP_T, GL10.GL_CLAMP_TO_EDGE.toFloat())

        GLUtils.texImage2D(GL10.GL_TEXTURE_2D, 0, bitmap, 0)
        bitmap.recycle()

        return textures[0]
    }
}
