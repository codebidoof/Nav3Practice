package com.plcoding.nav3_guide.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSerializable
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.savedstate.compose.serialization.serializers.MutableStateSerializer
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.serializer

/**
 * 앱의 내비게이션 상태를 관리하는 클래스.
 *
 * 시작 화면, 현재 선택된 최상위 화면, 각 최상위 화면의 독립적인 백스택을 관리한다.
 *
 * @property startRoute 앱이 시작될 때 표시되는 기본 최상위 화면
 * @property topLevelRoute 현재 선택된 최상위 화면을 나타내는 상태.
 * MutableState의 위임을 통해 현재 값을 읽는다.
 * @property backStack 각 최상위 화면([NavKey])에 대응하는 독립적인 백스택
 *
 * @property stacksInUse 현재 사용해야 하는 백스택의 최상위 화면 목록.
 * 시작 화면은 항상 포함하며, 현재 선택된 화면이 시작 화면과 다르면 함께 포함한다.
 */
class NavigationState(
    val startRoute: NavKey,
    topLevelRoute: MutableState<NavKey>,
    val backStacks: Map<NavKey, NavBackStack<NavKey>>
) {
    // 여기서 by가 의미하는 바:
    // .value 생략
    val topLevelRoute by topLevelRoute

    val stacksInUse: List<NavKey>
        get() = if (topLevelRoute == startRoute) {
            listOf(startRoute)
        } else {
            listOf(startRoute, topLevelRoute)
        }
}

/**
 * 앱의 내비게이션 상태를 생성하고 기억한다.
 *
 * 현재 선택된 최상위 화면과 각 최상위 화면의 독립적인 백스택을 관리한다.
 * 상태 저장 및 복원을 지원하여 구성 변경이나 프로세스 재생성 이후에도
 * 기존 내비게이션 상태를 복원할 수 있다.
 *
 * @param startRoute 앱 실행 시 처음 표시할 최상위 화면
 * @param topLevelRoutes 앱에서 사용할 최상위 화면 목록
 *
 * @return 현재 선택된 최상위 화면과 각 화면의 백스택을 포함하는 [NavigationState]
 */
@Composable
fun rememberNavigationState(
    startRoute: NavKey,
    topLevelRoutes: Set<NavKey>
): NavigationState {

    // 현재 선택된 최상위 탭을 기억
    val topLevelRoute = rememberSerializable(
        startRoute,
        topLevelRoutes,
        configuration = serializersConfig,
        serializer = MutableStateSerializer(
            PolymorphicSerializer(NavKey::class)
        )
    ) {
        mutableStateOf(startRoute)
    }

    // 탭마다 독립적인 NavBackStack 생성
    val backStacks = topLevelRoutes.associateWith { key ->
        rememberNavBackStack(
            configuration = serializersConfig,
            key
        )
    }

    // NavigationState 객체 생성 및 기억
    return remember(startRoute, topLevelRoute) {
        NavigationState(
            startRoute = startRoute,
            topLevelRoute = topLevelRoute,
            backStacks = backStacks
        )
    }
}

// 상태 복원 시 어떻게 직렬화되어야 하는지를 설정
// KMP에서만 설정한다. only 안드로이드에서는 필요가 없다.
val serializersConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {

        // 다형성: NavKey라는 부모 클래스에서 직렬화할 수 있는 특정 자식 유형이 있다는 뜻
        polymorphic(NavKey::class) {
            // 서브클래스들 설정
            subclass(Route.Todo.TodoList::class, Route.Todo.TodoList.serializer())
            subclass(Route.Todo.TodoDetail::class, Route.Todo.TodoDetail.serializer())
            subclass(Route.Todo.TodoFavorites::class, Route.Todo.TodoFavorites.serializer())
            subclass(Route.Todo.Settings::class, Route.Todo.Settings.serializer())
        }
    }
}