package com.kacper.portfele.data.remote.nbp

import retrofit2.http.GET
import retrofit2.http.Path

/** Adresy API NBP (tabela A). Retrofit sam tworzy z tego interfejsu kod zapytań HTTP. */
interface NbpApi {

    @GET("api/exchangerates/rates/a/{code}/?format=json")
    suspend fun getCurrentRate(
        @Path("code") code: String
    ): NbpRatesResponseDto

    @GET("api/exchangerates/rates/a/{code}/{startDate}/{endDate}/?format=json")
    suspend fun getRatesInRange(
        @Path("code") code: String,
        @Path("startDate") startDate: String,
        @Path("endDate") endDate: String
    ): NbpRatesResponseDto
}