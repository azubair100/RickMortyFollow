package com.example.rickmortyfollow.repositories

import com.androidfactory.network.models.domain.Episode
import com.example.network.ApiOperation
import com.example.network.KtorClient
import javax.inject.Inject

class EpisodesRepository @Inject constructor(private val ktorClient: KtorClient) {

    suspend fun fetchAllEpisodes(): ApiOperation<List<Episode>> = ktorClient.getAllEpisodes()
}