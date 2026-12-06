package com.qorva.zeno.ui.screens

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.qorva.zeno.data.local.AgentTaskDao
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class AgentTaskUi(
    val id: Long,
    val title: String,
    val description: String,
    val status: String,
    val progress: Int
)

@HiltViewModel
class TasksViewModel @Inject constructor(
    agentTaskDao: AgentTaskDao
) : ViewModel() {

    val tasks: StateFlow<List<AgentTaskUi>> = agentTaskDao.observeTasks()
        .map { list ->
            list.map {
                AgentTaskUi(
                    id = it.id,
                    title = it.title,
                    description = it.description,
                    status = it.status,
                    progress = it.progress
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
