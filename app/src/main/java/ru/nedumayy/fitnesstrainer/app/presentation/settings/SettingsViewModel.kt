package ru.nedumayy.fitnesstrainer.app.presentation.settings

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ru.nedumayy.fitnesstrainer.app.common.Resource
import ru.nedumayy.fitnesstrainer.app.domain.model.user.User
import ru.nedumayy.fitnesstrainer.app.domain.usecase.firebase.DeleteUserFromFirebase
import ru.nedumayy.fitnesstrainer.app.domain.usecase.firebase.GetUserFromFirebase
import ru.nedumayy.fitnesstrainer.app.domain.usecase.firebase.SignOutUserFromFirebase
import ru.nedumayy.fitnesstrainer.app.domain.usecase.firebase.UpdateUserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

class SettingsViewModel @Inject constructor(
    private val getUserFromFirebase: GetUserFromFirebase,
    private val signOutUserFromFirebase: SignOutUserFromFirebase,
    private val deleteUserFromFirebase: DeleteUserFromFirebase,
    private val updateUserProfile: UpdateUserProfile
) : ViewModel() {

    private var _userInfo = MutableStateFlow<Resource<User>>(Resource.Loading)
    val userInfo = _userInfo.asStateFlow()

    fun updateProfile(id: String, nickname: String, weight: String, targetWeight: String, height: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            try {
                updateUserProfile(id, nickname, weight, targetWeight, height)
                (_userInfo.value as? Resource.Success)?.data?.let { user ->
                    user.nickname = nickname
                    user.weight = weight
                    user.targetWeight = targetWeight
                    user.height = height
                    _userInfo.value = Resource.Success(user)
                }
                onResult(true, null)
            } catch (e: Exception) { onResult(false, e.message) }
        }
    }

    fun loadDataForUser(currentId: String) {
        viewModelScope.launch {
            try {
                _userInfo.value = Resource.Loading
                val data = getUserFromFirebase.invoke(currentId)
                _userInfo.value = Resource.Success(data!!)
            } catch (e: Exception) {
                _userInfo.value = Resource.Error(e.message.toString())
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            try {
                signOutUserFromFirebase.invoke()
                _userInfo.value = Resource.Loading
            } catch (e: Exception) {
                _userInfo.value = Resource.Error(e.message.toString())
            }
        }
    }

    fun deleteUser(currentId: String) {
        viewModelScope.launch {
            try {
                deleteUserFromFirebase.invoke(currentId)
                signOutUserFromFirebase.invoke()
                _userInfo.value = Resource.Loading
            } catch (e: Exception) {
                _userInfo.value = Resource.Error(e.message.toString())
            }
        }
    }
}
