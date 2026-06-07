package com.turnoapp.convertidorapp.data.api

import com.turnoapp.convertidorapp.data.model.ExchangeResponse
import retrofit2.http.GET

interface ExchangeApi {

    @GET("v6/latest/USD")
    suspend fun getRates(): ExchangeResponse
}
