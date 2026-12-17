package com.plcoding.nav3_guide.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fitInside
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import androidx.savedstate.serialization.SavedStateConfiguration
import com.plcoding.nav3_guide.auth.LoginScreen
import com.plcoding.nav3_guide.auth.LoginViewModel
import com.plcoding.nav3_guide.auth.RegisterScreen
import com.plcoding.nav3_guide.auth.RegisterViewModel
import com.plcoding.nav3_guide.auth.SharedAuthViewModel
import com.plcoding.nav3_guide.navigation.Route
import com.plcoding.nav3_guide.navigation.TodoNavigationBar
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic

@Composable
fun TodoNavigation(
    modifier: Modifier = Modifier,
) {
    val todoBackStack = rememberNavBackStack(
        configuration = SavedStateConfiguration {
            serializersModule = SerializersModule {
                // 상태 복원 시 어떻게 직렬화되어야 하는지를 설정
                // KMP에서만 설정한다. only 안드로이드에서는 필요가 없다.

                // 다형성: NavKey라는 부모 클래스에서 직렬화할 수 있는 특정 자식 유형이 있다는 뜻
                polymorphic(NavKey::class) {
                    // 서브클래스들 설정
                    subclass(Route.Todo.TodoList::class, Route.Todo.TodoList.serializer())
                    subclass(Route.Todo.TodoDetail::class, Route.Todo.TodoDetail.serializer())
                }
            }
        },
        Route.Todo.TodoList
    )

    Scaffold(
        modifier = modifier,
        bottomBar = {
            TodoNavigationBar(
                selectedKey = Route.Todo.TodoList,
                onSelectKey = {
                    //TODO: Select key
                }
            )
        }
    ) { innerPadding ->
        // 관련 화면의 기능을 위한 백스택을 가지게 된다
        // 오직 투두 관련 화면 경로만 포함한다
        NavDisplay(
            backStack = todoBackStack,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            entryProvider = entryProvider {
                entry<Route.Todo.TodoList> {
                    TodoListScreen(
                        onTodoClick = {
                            todoBackStack.add(Route.Todo.TodoDetail(it))
                        }
                    )
                }

                entry<Route.Todo.TodoFavorites> {
                    TodoListScreen(
                        onTodoClick = {
                            todoBackStack.add(Route.Todo.TodoDetail(it))
                        }
                    )
                }

                entry<Route.Todo.Settings> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Settings")
                    }
                }

                entry<Route.Todo.TodoDetail> {
                    TodoDetailScreen(
                        todo = it.todo
                    )

                }
            },
            entryDecorators = listOf(
                rememberSaveableStateHolderNavEntryDecorator(),
                rememberViewModelStoreNavEntryDecorator()
            ),
        )
    }
}