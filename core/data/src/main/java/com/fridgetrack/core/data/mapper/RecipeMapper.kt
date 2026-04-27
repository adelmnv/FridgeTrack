package com.fridgetrack.core.data.mapper

import com.fridgetrack.core.data.local.entity.RecipeEntity
import com.fridgetrack.core.domain.model.Recipe
import com.fridgetrack.core.domain.model.RecipeDifficulty
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private val gson = Gson()

fun RecipeEntity.toDomain(): Recipe = Recipe(
    id = id,
    title = title,
    description = description,
    ingredients = gson.fromJson(ingredients, object : TypeToken<List<String>>() {}.type),
    steps = gson.fromJson(steps, object : TypeToken<List<String>>() {}.type),
    cookingTimeMinutes = cookingTimeMinutes,
    difficulty = runCatching {
        RecipeDifficulty.valueOf(difficulty)
    }.getOrDefault(RecipeDifficulty.EASY),
    isFavourite = isFavourite,
    generatedAt = generatedAt
)

fun Recipe.toEntity(): RecipeEntity = RecipeEntity(
    id = id,
    title = title,
    description = description,
    ingredients = gson.toJson(ingredients),
    steps = gson.toJson(steps),
    cookingTimeMinutes = cookingTimeMinutes,
    difficulty = difficulty.name,
    isFavourite = isFavourite,
    generatedAt = generatedAt
)