package ru.nedumayy.fitnesstrainer.app.presentation.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ru.nedumayy.fitnesstrainer.app.common.Resource
import ru.nedumayy.fitnesstrainer.app.domain.model.notification.NotificationDashboard
import ru.nedumayy.fitnesstrainer.app.domain.usecase.notification.AddNotificationItemUseCase
import ru.nedumayy.fitnesstrainer.app.domain.usecase.notification.ClearAllNotificationFromDbUseCase
import ru.nedumayy.fitnesstrainer.app.domain.usecase.notification.GetNotificationItemUseCase
import ru.nedumayy.fitnesstrainer.app.domain.usecase.notification.GetAllNotificationItemsUseCase
import ru.nedumayy.fitnesstrainer.app.domain.usecase.notification.UpdateNotificationItemUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class NotificationViewModel @Inject constructor(
    private val addNotificationItemUseCase: AddNotificationItemUseCase,
    private val getNotificationItemUseCase: GetNotificationItemUseCase,
    private val updateNotificationItemUseCase: UpdateNotificationItemUseCase,
    private val clearAllNotificationFromDbUseCase: ClearAllNotificationFromDbUseCase,
    private val getAllNotificationItemsUseCase: GetAllNotificationItemsUseCase

) : ViewModel() {

    private var _notificationInfo =
        MutableStateFlow<Resource<NotificationDashboard>>(Resource.Loading)
    val notificationInfo = _notificationInfo.asStateFlow()

    private var _notificationInfoAlarm =
        MutableStateFlow<Resource<NotificationDashboard>>(Resource.Loading)
    val notificationInfoAlarm = _notificationInfoAlarm.asStateFlow()


    fun getNotificationItem(id: Int, idUser: String) {
        viewModelScope.launch {
            try {
                _notificationInfo.value = Resource.Loading
                val data = getNotificationItemUseCase.invoke(id, idUser)
                _notificationInfo.value = Resource.Success(data)

            } catch (e: Exception) {
                _notificationInfo.value = Resource.Error(e.message.toString())
            }
        }
    }

    fun getNotificationItem(name: String) {
        viewModelScope.launch {
            try {
                delay(3500)
                _notificationInfoAlarm.value = Resource.Loading
                val data = getNotificationItemUseCase.invoke(name)
                _notificationInfoAlarm.value = Resource.Success(data)
            } catch (e: Exception) {
                _notificationInfoAlarm.value = Resource.Error(e.message.toString())
            }
        }
    }

    fun addNotificationItem(
        idUser: String, name: String, hour: Int, minute: Int, days: List<String>,
        countDay: Int, countWeek: Int,
        onSuccess: ((NotificationDashboard) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val notificationItemDashboard = NotificationDashboard(
                idUser = idUser, name = name, hour = hour, minute = minute,
                days = days, countDay = countDay, countWeek = countWeek
            )
            val savedItem = addNotificationItemUseCase.invoke(notificationItemDashboard)
            onSuccess?.invoke(savedItem)
        }
    }

    fun updateNotificationItem(
        id: Int, idUser: String, name: String, hour: Int, minute: Int, days: List<String>,
        countDay: Int, countWeek: Int,
        onSuccess: (() -> Unit)? = null,
        onError: ((Exception) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val notificationItem = NotificationDashboard(
                idUser = idUser, name = name, hour = hour,
                minute = minute, days = days, countDay = countDay, countWeek = countWeek, id = id
            )
            try {
                updateNotificationItemUseCase.invoke(notificationItem)
                onSuccess?.invoke()
            } catch (e: Exception) {
                onError?.invoke(e)
            }
        }
    }

    fun clearAllNotification(onItemsLoaded: (List<NotificationDashboard>) -> Unit) {
        viewModelScope.launch {
            val items = getAllNotificationItemsUseCase.invoke()
            onItemsLoaded(items)
            clearAllNotificationFromDbUseCase.invoke()
        }
    }
}
