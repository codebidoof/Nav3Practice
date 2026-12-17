package com.plcoding.nav3_guide.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.plcoding.nav3_guide.auth.AuthNavigation
import com.plcoding.nav3_guide.screens.TodoDetailScreen
import com.plcoding.nav3_guide.screens.TodoListScreen
import com.plcoding.nav3_guide.screens.TodoNavigation
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Composable
fun NavigationRoot(
    modifier: Modifier = Modifier
) {
    // 컴포즈의 상태 목록일 뿐이다. 단순한 목록.
    // NavDisplay는 이 상태를 관찰하고, 백스택이 변경될 때마다
    // 리컴포지션되어 entryProvider에게 새 키를 전달
    // 그러면 entryProvider는 키를 현재 백스택에서 방문한 화면에 표시될
    // 특정 컴포저블에 매핑
    val rootBackStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                // 상태 복원 시 어떻게 직렬화되어야 하는지를 설정
                // KMP에서만 설정한다. only 안드로이드에서는 필요가 없다.

                // 다형성: NavKey라는 부모 클래스에서 직렬화할 수 있는 특정 자식 유형이 있다는 뜻
                polymorphic(NavKey::class) {
                    // 서브클래스들 설정
                    subclass(Route.Auth::class, Route.Auth.serializer())
                    subclass(Route.Todo::class, Route.Todo.serializer())
                }
            }
        },

        // 첫 번째 시작 목적지
        // TODO: 로그인 상태에 따라 분기 처리
        Route.Auth
    )
    NavDisplay(
        modifier = modifier,
        backStack = rootBackStack,
        // 뷰 모델을 특정 내비게이션 항목에 적용하려면 해야 하는 처리
        // 데코레이터 패턴: 특정 동작 추가
        // NavEntry에 대한 데코레이터 목록 인수. 미리 정의된 데코레이터를 추가하면
        // 백 스택이 제대로 유지되고 뷰 모델의 범위도 적절하게 지정됨
        // rememberViewModelStoreNavEntryDecorator: 뷰 모델이 제대로 스코프 지정되도록 해 줌
        //
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),
        // T: 우리가 사용할 내비게이션 키의 유형. 즉 NavKey, 즉 현재 위치.
        // 이것을 NavEntry에 매핑
        // NavEntry는 컴포저블을 감싸는 래퍼. 앱에서 특정 화면의 역할을 한다.
        entryProvider = entryProvider {
            // 뷰 모델을 해당 진입에 맞게 범위 지정
            entry<Route.Auth> {
                AuthNavigation(
                    // Auth 화면에는 Scaffold가 없으므로 시스템 바 인셋을 직접 처리
                    modifier = Modifier
                        .fillMaxSize()
                        .safeDrawingPadding(),
                    onLogin = {
                        rootBackStack.remove(Route.Auth)
                        rootBackStack.add(Route.Todo)
                    }
                )
            }
            entry<Route.Todo> {
                TodoNavigation()
            }
        }
    )
}