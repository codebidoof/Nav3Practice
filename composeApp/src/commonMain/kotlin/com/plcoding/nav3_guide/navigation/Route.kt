package com.plcoding.nav3_guide.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

// 내비게이션 목적지 계층 구조
@Serializable
sealed interface Route: NavKey {

    @Serializable
    data object Auth: Route, NavKey {
        @Serializable
        data object Login: Route, NavKey

        @Serializable
        data object Register: Route, NavKey
    }

    @Serializable
    data object Todo: Route, NavKey {

        @Serializable
        data object TodoList: Route

        @Serializable
        data object TodoFavorites: Route

        @Serializable
        data class TodoDetail(val todo: String): Route

        @Serializable
        data object Settings: Route
    }
}