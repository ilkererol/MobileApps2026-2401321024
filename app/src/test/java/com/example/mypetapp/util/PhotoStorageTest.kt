package com.example.mypetapp.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class PhotoStorageTest {
    @Test
    fun smallImageIsNotScaledDown() {
        assertEquals(1, PhotoStorage.calculateSampleSize(400, 300))
    }

    @Test
    fun largeImageIsScaledByPowerOfTwo() {
        assertEquals(4, PhotoStorage.calculateSampleSize(4000, 3000))
    }
}
