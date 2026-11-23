package com.kacper.portfele

import com.kacper.portfele.domain.model.AppError
import com.kacper.portfele.domain.model.LoadResult
import com.kacper.portfele.domain.model.getOrNull
import com.kacper.portfele.domain.model.isLoading
import com.kacper.portfele.domain.model.map
import com.kacper.portfele.ui.common.toUserMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LoadResultTest {

    @Test
    fun success_mapTransformsData() {
        val result: LoadResult<Int> = LoadResult.Success(21)
        assertEquals(LoadResult.Success(42), result.map { it * 2 })
        assertEquals(21, result.getOrNull())
        assertFalse(result.isLoading)
    }

    @Test
    fun loading_staysLoadingAfterMap() {
        val result: LoadResult<Int> = LoadResult.Loading
        assertEquals(LoadResult.Loading, result.map { it * 2 })
        assertNull(result.getOrNull())
        assertTrue(result.isLoading)
    }

    @Test
    fun error_keepsErrorAfterMap() {
        val result: LoadResult<Int> = LoadResult.Error(AppError.Timeout)
        assertEquals(LoadResult.Error(AppError.Timeout), result.map { it * 2 })
        assertNull(result.getOrNull())
    }

    @Test
    fun everyError_hasPolishMessage() {
        val errors = listOf(
            AppError.NoInternet,
            AppError.Timeout,
            AppError.NoRatesForDate,
            AppError.Server(503),
            AppError.MalformedResponse,
            AppError.Unknown(null)
        )
        errors.forEach { assertTrue(it.toUserMessage().isNotBlank()) }
        assertTrue(AppError.NoInternet.toUserMessage().contains("internetem"))
        assertTrue(AppError.Server(503).toUserMessage().contains("503"))
    }
}
