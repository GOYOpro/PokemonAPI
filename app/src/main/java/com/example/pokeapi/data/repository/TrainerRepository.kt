package com.example.pokeapi.data.repository

import com.example.pokeapi.data.remote.PokeApiService
import com.example.pokeapi.data.remote.dto.UpdateTrainerRequest
import com.example.pokeapi.data.safeApiCall

class TrainerRepository(private val api: PokeApiService) {

    suspend fun getTrainers(page: Int = 1) = safeApiCall { api.getTrainers(page) }

    suspend fun getTrainer(id: Int) = safeApiCall { api.getTrainer(id).data }

    suspend fun update(id: Int, body: UpdateTrainerRequest) = safeApiCall { api.updateTrainer(id, body).data }

    suspend fun delete(id: Int) = safeApiCall { api.deleteTrainer(id) }
}
