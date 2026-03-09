package com.example.rickmortyfollow.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.rickmortyfollow.components.character.CharacterDetailsNamePlateComponent
import com.example.rickmortyfollow.components.common.CharacterImage
import com.example.rickmortyfollow.components.common.DataPoint
import com.example.rickmortyfollow.components.common.DataPointComponent
import com.example.rickmortyfollow.components.common.LoadingState
import com.example.rickmortyfollow.components.common.SimpleToolbar
import com.example.rickmortyfollow.theme.RickAction
import com.example.rickmortyfollow.theme.SimpleRickTheme
import com.example.network.models.domain.Character
import com.example.network.models.domain.CharacterGender
import com.example.network.models.domain.CharacterStatus
import com.example.rickmortyfollow.viewmodels.CharacterDetailsViewModel

sealed interface CharacterDetailsViewState {
    object Loading : CharacterDetailsViewState
    data class Error(val message: String) : CharacterDetailsViewState
    data class Success(
        val character: Character,
        val characterDataPoints: List<DataPoint>
    ) : CharacterDetailsViewState
}

@Composable
fun CharacterDetailsScreen(
    characterId: Int,
    viewModel: CharacterDetailsViewModel = hiltViewModel(),
    onEpisodeClicked: (Int) -> Unit,
    onBackClicked: () -> Unit
) {

    LaunchedEffect(key1 = Unit, block = {
        viewModel.fetchCharacter(characterId)
    })

    val state by viewModel.stateFlow.collectAsState()

    CharacterDetailsScreenContent(
        viewState = state,
        onEpisodeClicked = onEpisodeClicked,
        onBackClicked = onBackClicked
    )
}

@Composable
private fun CharacterDetailsScreenContent(
    viewState: CharacterDetailsViewState,
    onEpisodeClicked: (Int) -> Unit,
    onBackClicked: () -> Unit
) {
    Column {
        SimpleToolbar(title = "Character details", onBackAction = onBackClicked)
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(all = 16.dp)
        ) {

            when (viewState) {
                CharacterDetailsViewState.Loading -> item { LoadingState() }
                is CharacterDetailsViewState.Error -> {
                    // todo
                }

                is CharacterDetailsViewState.Success -> {
                    // Name plate
                    item {
                        CharacterDetailsNamePlateComponent(
                            name = viewState.character.name,
                            status = viewState.character.status
                        )
                    }

                    item { Spacer(modifier = Modifier.height(8.dp)) }

                    // Image
                    item {
                        CharacterImage(imageUrl = viewState.character.imageUrl)
                    }

                    // Data points
                    items(viewState.characterDataPoints) {
                        Spacer(modifier = Modifier.height(32.dp))
                        DataPointComponent(dataPoint = it)
                    }

                    item { Spacer(modifier = Modifier.height(32.dp)) }

                    // Button
                    item {
                        Text(
                            text = "View all episodes",
                            color = RickAction,
                            fontSize = 18.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .padding(horizontal = 32.dp)
                                .border(
                                    width = 1.dp,
                                    color = RickAction,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onEpisodeClicked(viewState.character.id)
                                }
                                .padding(vertical = 8.dp)
                                .fillMaxWidth()
                        )
                    }

                    item { Spacer(modifier = Modifier.height(64.dp)) }
                }
            }
        }
    }
}

@Preview
@Composable
private fun CharacterDetailsScreenPreview() {
    SimpleRickTheme {
        CharacterDetailsScreenContent(
            viewState = CharacterDetailsViewState.Success(
                character = Character(
                    created = "2017-11-04T18:48:46.250Z",
                    episodeIds = listOf(1, 2, 3),
                    gender = CharacterGender.Male,
                    id = 1,
                    imageUrl = "https://rickandmortyapi.com/api/character/avatar/1.jpeg",
                    location = Character.Location(name = "Earth (Replacement Dimension)", url = ""),
                    name = "Rick Sanchez",
                    origin = Character.Origin(name = "Earth (C-137)", url = ""),
                    species = "Human",
                    status = CharacterStatus.Alive,
                    type = ""
                ),
                characterDataPoints = listOf(
                    DataPoint(title = "Last known location", description = "Earth (Replacement Dimension)"),
                    DataPoint(title = "Species", description = "Human"),
                    DataPoint(title = "Gender", description = "Male")
                )
            ),
            onEpisodeClicked = {},
            onBackClicked = {}
        )
    }
}
