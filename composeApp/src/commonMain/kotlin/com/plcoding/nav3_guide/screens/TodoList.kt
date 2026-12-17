package com.plcoding.nav3_guide.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.plcoding.nav3_guide.viewmodels.TodoListViewModel

@Composable
fun TodoListScreen(
    viewModel: TodoListViewModel = viewModel {
        TodoListViewModel()
    },
    onTodoClick: (String) -> Unit, // 내비게이션 이벤트를 상위 컴포저블에 전달하기 위한 람다. 클릭한 할 일의 내용을 전달
    modifier: Modifier = Modifier
) {
    val todos by viewModel.todos.collectAsStateWithLifecycle()
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(16.dp)
    ) {
        items(todos) { todo ->
            Text(
                text = todo,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onTodoClick(todo)
                    }
                    .padding(16.dp)
            )
        }
    }
}