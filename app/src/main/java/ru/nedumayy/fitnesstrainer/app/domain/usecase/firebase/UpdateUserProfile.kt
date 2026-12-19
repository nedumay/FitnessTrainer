package ru.nedumayy.fitnesstrainer.app.domain.usecase.firebase

import ru.nedumayy.fitnesstrainer.app.domain.repository.RepositoryFirebase
import javax.inject.Inject

class UpdateUserProfile @Inject constructor(private val repository: RepositoryFirebase) {
    suspend operator fun invoke(id: String, nickname: String, weight: String, targetWeight: String, height: String) =
        repository.updateUserProfile(id, nickname, weight, targetWeight, height)
}
