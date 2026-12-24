package com.zaie.cufukaifai.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateCheckerTest {

    @Test
    fun `isVersiLebihBaru mengesan versi semantik dan versionCode lebih baharu`() {
        assertTrue(AppUpdateChecker.isVersiLebihBaru("v1.10.1(1)", "1.10.0", 1))
        assertTrue(AppUpdateChecker.isVersiLebihBaru("v1.10.0(2)", "1.10.0", 1))
        assertTrue(AppUpdateChecker.isVersiLebihBaru("v2.0.0", "1.10.0", 5))
    }

    @Test
    fun `isVersiLebihBaru pulangkan false jika versi sama atau lebih lama`() {
        assertFalse(AppUpdateChecker.isVersiLebihBaru("v1.10.0(1)", "1.10.0", 1))
        assertFalse(AppUpdateChecker.isVersiLebihBaru("v1.9.9(9)", "1.10.0", 1))
        assertFalse(AppUpdateChecker.isVersiLebihBaru("invalid", "1.10.0", 1))
    }
}
