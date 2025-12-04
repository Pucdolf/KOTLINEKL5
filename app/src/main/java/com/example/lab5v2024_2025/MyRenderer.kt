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

    // Pozycja piłki
    private var ballX = 0.0f    // środek ekranu (oś pozioma)
    private val ballY = 0.0f    // tor przechodzący przez środek (oś pionowa)

    // Promień w "układzie świata" (przyjmujemy 10% długości dłuższej krawędzi,
    // a ponieważ blokujemy landscape, dłuższa krawędź to pozioma [-1,1] = długość 2)
    // 10% z 2 to 0.2
    private var ballRadius = 0.2f

    // Prędkość piłki (wektor prędkości na osi X)
    private var vx = 0.02f      // dodatni = w prawo, ujemny = w lewo

    // Bufor wierzchołków koła (piłki) – jednostkowe koło (promień = 1), skalujemy macierzą
    private lateinit var circleVertices: FloatBuffer
    private val segments = 40   // im więcej, tym bardziej okrągłe koło

    override fun onSurfaceCreated(gl: GL10?, config: EGLConfig?) {
        // Kolor tła – zielony (murawa)
        gl?.glClearColor(0f, 1f, 0f, 1f)

        // Wyłączamy test głębokości – rysujemy 2D
        gl?.glDisable(GL10.GL_DEPTH_TEST)

        // Przygotowujemy wierzchołki koła (jednostkowego)
        prepareCircle()
    }

    override fun onSurfaceChanged(gl: GL10?, width: Int, height: Int) {
        gl?.glViewport(0, 0, width, height)

        // Ustawiamy rzutowanie ortograficzne – 2D
        gl?.glMatrixMode(GL10.GL_PROJECTION)
        gl?.glLoadIdentity()

        val aspect = width.toFloat() / height.toFloat()

        // Pilnujemy, żeby koło było okrągłe mimo innego aspect ratio
        if (width >= height) {
            // szerzej niż wyżej – poziomy zakres [-1,1], pionowy skalowany
            GLU.gluOrtho2D(gl, -1f, 1f, -1f / aspect, 1f / aspect)
        } else {
            // wyżej niż szerzej – pionowy zakres [-1,1], poziomy skalowany
            GLU.gluOrtho2D(gl, -1f * aspect, 1f * aspect, -1f, 1f)
        }

        gl?.glMatrixMode(GL10.GL_MODELVIEW)
        gl?.glLoadIdentity()

        // Na starcie piłka jest na środku i leci w prawo (już ustawione wyżej)
        ballX = 0f
        // ballY = 0f // stałe
        vx = 0.02f
    }

    override fun onDrawFrame(gl: GL10?) {
        // Czyścimy ekran (tylko kolor)
        gl?.glClear(GL10.GL_COLOR_BUFFER_BIT)

        // --- AKTUALIZACJA FIZYKI (ruch) ---

        // ruch jednostajny po prostej
        ballX += vx

        // Odbicie od krawędzi: jeżeli wyszlibyśmy poza [-1 + r, 1 - r], zmieniamy znak prędkości
        if (ballX + ballRadius > 1f || ballX - ballRadius < -1f) {
            vx = -vx
        }

        // --- RYSOWANIE PIŁKI ---

        gl?.glLoadIdentity()

        // Przeniesienie układu do pozycji piłki
        gl?.glTranslatef(ballX, ballY, 0f)

        // Skalujemy jednostkowe koło do naszego promienia
        gl?.glScalef(ballRadius, ballRadius, 1f)

        // Kolor piłki – niebieski
        gl?.glColor4f(0f, 0f, 1f, 1f)

        // Tryb przekazywania wierzchołków
        gl?.glEnableClientState(GL10.GL_VERTEX_ARRAY)
        gl?.glVertexPointer(3, GL10.GL_FLOAT, 0, circleVertices)

        // Rysujemy koło jako "triangle fan"
        gl?.glDrawArrays(GL10.GL_TRIANGLE_FAN, 0, segments + 2)

        gl?.glDisableClientState(GL10.GL_VERTEX_ARRAY)
    }

    // Przygotowanie wierzchołków jednostkowego koła (0,0) o promieniu 1
    private fun prepareCircle() {
        val coords = FloatArray((segments + 2) * 3) // center + (segments+1) punktów na obwodzie

        // Punkt centralny (środek koła)
        coords[0] = 0f
        coords[1] = 0f
        coords[2] = 0f

        // Punkty na okręgu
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