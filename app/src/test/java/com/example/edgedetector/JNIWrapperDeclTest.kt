package com.example.edgedetector

import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * This test verifies that JNI method declarations exist without triggering static initialization
 * (so it doesn't attempt to load the native library on the JVM).
 */
class JNIWrapperDeclTest {
    @Test
    fun nativeMethodsDeclared() {
        val clazz = Class.forName("com.example.edgedetector.JNIWrapper", /* initialize = */ false, this::class.java.classLoader)
        val methodNames = clazz.declaredMethods.map { it.name }.toSet()
        assertTrue(methodNames.contains("processFrame"))
        assertTrue(methodNames.contains("processFrameRGB"))
    }
}
