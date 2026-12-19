package ru.nedumayy.fitnesstrainer.app.domain.usecase.notification

import ru.nedumayy.fitnesstrainer.app.domain.repository.RepositoryNotification
import javax.inject.Inject

class GetAllNotificationItemsUseCase @Inject constructor(
    private val repository: RepositoryNotification
) {
    suspend operator fun invoke() = repository.getAllNotificationItems()
}
