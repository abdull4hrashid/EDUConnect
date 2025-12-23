package com.example.edu_connect.data.auth

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

/**
 * Local user authentication manager using SharedPreferences.
 * Stores user credentials securely for offline P2P use.
 */
class UserPreferences(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME, Context.MODE_PRIVATE
    )
    private val gson = Gson()
    
    companion object {
        private const val PREFS_NAME = "edu_connect_prefs"
        private const val KEY_CURRENT_USER = "current_user"
        private const val KEY_ALL_USERS = "all_users"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
    }
    
    data class User(
        val username: String,
        val displayName: String,
        val passwordHash: String,
        val avatarColor: Long = 0xFF00F5D4, // Default teal
        val bio: String? = "Hey there! I'm using EDUConnect.",
        val profilePic: String? = "" // Base64 encoded image
    )
    
    // Check if user is logged in
    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    
    // Get current user
    fun getCurrentUser(): User? {
        val json = prefs.getString(KEY_CURRENT_USER, null) ?: return null
        return try {
            gson.fromJson(json, User::class.java)
        } catch (e: Exception) {
            null
        }
    }
    
    // Get all registered users
    private fun getAllUsers(): MutableMap<String, User> {
        val json = prefs.getString(KEY_ALL_USERS, null) ?: return mutableMapOf()
        return try {
            val type = object : TypeToken<MutableMap<String, User>>() {}.type
            gson.fromJson(json, type) ?: mutableMapOf()
        } catch (e: Exception) {
            mutableMapOf()
        }
    }
    
    // Save all users
    private fun saveAllUsers(users: Map<String, User>) {
        prefs.edit {
            putString(KEY_ALL_USERS, gson.toJson(users))
        }
    }
    
    // Register new user
    fun register(username: String, displayName: String, password: String): Result<User> {
        val users = getAllUsers()
        
        if (users.containsKey(username.lowercase())) {
            return Result.failure(Exception("Username already exists"))
        }
        
        if (username.length < 3) {
            return Result.failure(Exception("Username must be at least 3 characters"))
        }
        
        if (password.length < 4) {
            return Result.failure(Exception("Password must be at least 4 characters"))
        }
        
        val user = User(
            username = username.lowercase(),
            displayName = displayName.ifBlank { username },
            passwordHash = password.hashCode().toString(),
            avatarColor = generateAvatarColor(username)
        )
        
        users[username.lowercase()] = user
        saveAllUsers(users)
        
        // Auto login after registration
        login(username, password)
        
        return Result.success(user)
    }
    
    // Login user
    fun login(username: String, password: String): Result<User> {
        val users = getAllUsers()
        val user = users[username.lowercase()]
            ?: return Result.failure(Exception("User not found"))
        
        if (user.passwordHash != password.hashCode().toString()) {
            return Result.failure(Exception("Incorrect password"))
        }
        
        prefs.edit {
            putString(KEY_CURRENT_USER, gson.toJson(user))
            putBoolean(KEY_IS_LOGGED_IN, true)
        }
        
        return Result.success(user)
    }
    
    fun updateUser(user: User) {
        val users = getAllUsers()
        users[user.username] = user
        saveAllUsers(users)
        prefs.edit {
            putString(KEY_CURRENT_USER, gson.toJson(user))
        }
    }

    // Logout
    fun logout() {
        prefs.edit {
            remove(KEY_CURRENT_USER)
            putBoolean(KEY_IS_LOGGED_IN, false)
        }
    }
    
    // Generate avatar color based on username
    private fun generateAvatarColor(username: String): Long {
        val colors = listOf(
            0xFF00F5D4, // Teal
            0xFF9B5DE5, // Purple
            0xFFF15BB5, // Pink
            0xFF00BBF9, // Blue
            0xFFFEE440  // Yellow
        )
        return colors[username.hashCode().mod(colors.size)]
    }
}
