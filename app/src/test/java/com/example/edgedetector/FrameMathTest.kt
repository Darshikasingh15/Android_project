package com.example.edgedetector

import org.junit.Assert.assertEquals
import org.junit.Test

class FrameMathTest {
    private fun nv21Size(w: Int, h: Int) = w * h * 3 / 2
    private fun graySize(w: Int, h: Int) = w * h
    private fun rgbaSize(w: Int, h: Int) = w * h * 4

    @Test fun sizesAreCorrect_640x480() {
        val w = 640; val h = 480
        assertEquals(460800, nv21Size(w, h))
        assertEquals(307200, graySize(w, h))
        assertEquals(1228800, rgbaSize(w, h))
    }

    @Test fun sizesAreCorrect_1280x720() {
        val w = 1280; val h = 720
        assertEquals(1382400, nv21Size(w, h))
        assertEquals(921600, graySize(w, h))
        assertEquals(3686400, rgbaSize(w, h))
    }
}
