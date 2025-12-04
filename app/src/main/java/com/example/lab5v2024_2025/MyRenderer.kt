package com.example.lab5v2024_2025

import android.opengl.GLSurfaceView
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

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        gl?.glClearColor(0f, 1f, 0f, 1.0f)
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        gl?.glViewport(0, 0, width, height)
        gl?.glMatrixMode(GL10.GL_PROJECTION)
        gl?.glLoadIdentity()

        val aspectRatio = width.toFloat() / height.toFloat()
        val left = -1.0f
        val right = 1.0f
        val bottom = -1.0f / aspectRatio
        val top = 1.0f / aspectRatio
        if (gl != null) {
            GLU.gluOrtho2D(gl, left, right, bottom, top)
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
    }

    override fun onDrawFrame(gl: GL10?) {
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
            ballVelocity = 0f
            contactNow = true
        } else if (ballPosition < leftBoundary) {
            ballPosition = leftBoundary
            ballVelocity = 0f
            contactNow = true
        }

        if (contactNow && !touchingWall) {
            hitCount++
            listener?.onWallHit(hitCount)
        }

        touchingWall = contactNow

        gl?.glClear(GL10.GL_COLOR_BUFFER_BIT)

        val circleVertices = FloatArray((circleSegments + 2) * 2)
        circleVertices[0] = 0f
        circleVertices[1] = 0f

        for (i in 0..circleSegments) {
            val angle = (2.0 * Math.PI * i / circleSegments).toFloat()
            circleVertices[(i + 1) * 2] =
                ballSize * cos(angle.toDouble()).toFloat()
            circleVertices[(i + 1) * 2 + 1] =
                ballSize * sin(angle.toDouble()).toFloat()
        }

        val byteBuffer =
            ByteBuffer.allocateDirect(circleVertices.size * 4)
                .order(ByteOrder.nativeOrder())
        val vertexBuffer: FloatBuffer = byteBuffer.asFloatBuffer()
        vertexBuffer.put(circleVertices)
        vertexBuffer.position(0)

        gl?.glColor4f(0f, 0f, 1f, 1f)
        gl?.glLoadIdentity()
        gl?.glTranslatef(ballPosition, 0f, 0f)

        gl?.glEnableClientState(GL10.GL_VERTEX_ARRAY)
        gl?.glVertexPointer(2, GL10.GL_FLOAT, 0, vertexBuffer)
        gl?.glDrawArrays(GL10.GL_TRIANGLE_FAN, 0, circleSegments + 2)
        gl?.glDisableClientState(GL10.GL_VERTEX_ARRAY)
    }

    fun updateAcceleration(horizontalTilt: Float) {
        currentAcceleration = -horizontalTilt
    }
}