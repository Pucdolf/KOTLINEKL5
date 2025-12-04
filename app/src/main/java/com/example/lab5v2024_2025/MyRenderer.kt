package com.example.lab5v2024_2025

import android.opengl.GLSurfaceView
import javax.microedition.khronos.egl.EGLConfig
import javax.microedition.khronos.opengles.GL10
import android.opengl.GLU
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.FloatBuffer
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.PI

class MyRenderer : GLSurfaceView.Renderer {

    private var ballX = 0.0f
    private val ballY = 0.0f

    private var ballRadius = 0.0f

    private var vx = 0.02f

    private lateinit var circleVertices: FloatBuffer
    private val segments = 40

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        gl?.glClearColor(0f, 1f, 0f, 1f)
        gl?.glDisable(GL10.GL_DEPTH_TEST)
        prepareCircle()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        gl?.glViewport(0, 0, width, height)

        gl?.glMatrixMode(GL10.GL_PROJECTION)
        gl?.glLoadIdentity()

        val aspect = width.toFloat() / height.toFloat()

        if (width >= height) {
            GLU.gluOrtho2D(gl, -1f, 1f, -1f / aspect, 1f / aspect)
        } else {
            GLU.gluOrtho2D(gl, -1f * aspect, 1f * aspect, -1f, 1f)
        }

        gl?.glMatrixMode(GL10.GL_MODELVIEW)
        gl?.glLoadIdentity()

        // dłuższa krawędź w układzie świata ma długość 2 (zakres [-1, 1])
        val longerWorldLength = 2f
        ballRadius = 0.1f * longerWorldLength  // 10% długości dłuższej krawędzi

        ballX = 0f
        vx = 0.02f
    }

    override fun onDrawFrame(gl: GL10?) {
        gl?.glClear(GL10.GL_COLOR_BUFFER_BIT)

        ballX += vx

        if (ballX + ballRadius > 1f || ballX - ballRadius < -1f) {
            vx = -vx
        }

        gl?.glLoadIdentity()
        gl?.glTranslatef(ballX, ballY, 0f)
        gl?.glScalef(ballRadius, ballRadius, 1f)
        gl?.glColor4f(0f, 0f, 1f, 1f)

        gl?.glEnableClientState(GL10.GL_VERTEX_ARRAY)
        gl?.glVertexPointer(3, GL10.GL_FLOAT, 0, circleVertices)
        gl?.glDrawArrays(GL10.GL_TRIANGLE_FAN, 0, segments + 2)
        gl?.glDisableClientState(GL10.GL_VERTEX_ARRAY)
    }

    private fun prepareCircle() {
        val coords = FloatArray((segments + 2) * 3)

        coords[0] = 0f
        coords[1] = 0f
        coords[2] = 0f

        for (i in 0..segments) {
            val angle = (2.0 * PI * i.toDouble() / segments.toDouble())
            val x = cos(angle).toFloat()
            val y = sin(angle).toFloat()
            val index = (i + 1) * 3
            coords[index] = x
            coords[index + 1] = y
            coords[index + 2] = 0f
        }

        val bb = ByteBuffer.allocateDirect(coords.size * 4)
        bb.order(ByteOrder.nativeOrder())
        circleVertices = bb.asFloatBuffer()
        circleVertices.put(coords)
        circleVertices.position(0)
    }
}
