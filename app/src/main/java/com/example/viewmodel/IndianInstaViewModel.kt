package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AuthResult
import com.example.data.SocialRepository
import com.example.model.AuthMode
import com.example.model.AuthUiState
import com.example.model.FeedPost
import com.example.model.UserProfile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class IndianInstaViewModel(
  private val repository: SocialRepository,
) : ViewModel() {

  val activeUser: StateFlow<UserProfile?> =
    repository.activeUserFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000L),
      initialValue = null,
    )

  val feedPosts: StateFlow<List<FeedPost>> =
    repository.feedPostsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000L),
      initialValue = emptyList(),
    )

  val creators: StateFlow<List<UserProfile>> =
    repository.allCreatorsFlow.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000L),
      initialValue = emptyList(),
    )

  private val _authState = MutableStateFlow(AuthUiState())
  val authState: StateFlow<AuthUiState> = _authState.asStateFlow()

  private val _selectedCreatorFilter = MutableStateFlow<String?>(null)
  val selectedCreatorFilter: StateFlow<String?> = _selectedCreatorFilter.asStateFlow()

  init {
    viewModelScope.launch { repository.ensureSeeded() }
  }

  fun setAuthMode(mode: AuthMode) {
    _authState.update { it.copy(mode = mode, error = null) }
  }

  fun updateHandle(value: String) {
    _authState.update { it.copy(handle = value, error = null) }
  }

  fun updateDisplayName(value: String) {
    _authState.update { it.copy(displayName = value, error = null) }
  }

  fun updateCity(value: String) {
    _authState.update { it.copy(city = value, error = null) }
  }

  fun updatePassword(value: String) {
    _authState.update { it.copy(password = value, error = null) }
  }

  fun submitAuth() {
    val current = _authState.value
    if (current.isSubmitting) return
    _authState.update { it.copy(isSubmitting = true, error = null) }

    viewModelScope.launch {
      val result =
        when (current.mode) {
          AuthMode.LOGIN -> repository.login(current.handle, current.password)
          AuthMode.REGISTER ->
            repository.register(
              rawHandle = current.handle,
              displayName = current.displayName,
              city = current.city,
              password = current.password,
            )
        }
      when (result) {
        is AuthResult.Success -> {
          _authState.value = AuthUiState()
        }
        is AuthResult.Failure -> {
          _authState.update { it.copy(isSubmitting = false, error = result.error) }
        }
      }
    }
  }

  fun quickDemoSignIn() {
    _authState.update { it.copy(isSubmitting = true, error = null) }
    viewModelScope.launch {
      repository.quickDemoLogin()
      _authState.value = AuthUiState()
    }
  }

  fun signOut() {
    viewModelScope.launch {
      _selectedCreatorFilter.value = null
      repository.signOut()
    }
  }

  fun selectCreatorFilter(handle: String?) {
    _selectedCreatorFilter.update { current -> if (current == handle) null else handle }
  }

  fun toggleLike(postId: Long) {
    val user = activeUser.value ?: return
    viewModelScope.launch { repository.toggleLike(postId, user.handle) }
  }

  fun doubleTapLike(postId: Long) {
    val user = activeUser.value ?: return
    viewModelScope.launch { repository.setLiked(postId, user.handle) }
  }

  fun toggleBookmark(postId: Long) {
    val user = activeUser.value ?: return
    viewModelScope.launch { repository.toggleBookmark(postId, user.handle) }
  }

  fun addComment(postId: Long, text: String) {
    val user = activeUser.value ?: return
    viewModelScope.launch { repository.addComment(postId, user, text) }
  }

  fun publishPost(imageUri: String, caption: String, location: String) {
    val user = activeUser.value ?: return
    viewModelScope.launch { repository.createPost(user, imageUri, caption, location) }
  }

  fun updateProfile(displayName: String, bio: String, location: String) {
    val user = activeUser.value ?: return
    viewModelScope.launch { repository.updateProfile(user.handle, displayName, bio, location) }
  }

  class Factory(private val repository: SocialRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return IndianInstaViewModel(repository) as T
    }
  }
}
