package com.example.edu_connect.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.edu_connect.data.ConnectionManager
import com.example.edu_connect.data.EduPayload
import com.example.edu_connect.data.FileMetadata
import com.example.edu_connect.data.PayloadHandler
import com.example.edu_connect.data.PayloadType
import com.example.edu_connect.data.ProfileInfo
import com.example.edu_connect.ui.screens.SharedFile
import com.google.android.gms.nearby.connection.Payload
import com.google.android.gms.nearby.connection.PayloadTransferUpdate
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import com.example.edu_connect.data.auth.UserPreferences
import java.io.File

import com.example.edu_connect.data.PollData
import com.example.edu_connect.data.VoteData

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val connectionManager = ConnectionManager(application)
    private val gson = Gson()
    private val userPrefs = UserPreferences(application)

    // Expose Connection State
    val isAdvertising = connectionManager.isAdvertising
    val isDiscovering = connectionManager.isDiscovering
    val discoveredEndpoints = connectionManager.discoveredEndpoints
    val connectedEndpoints = connectionManager.connectedEndpoints

    // App State
    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages = _chatMessages.asStateFlow()

    private val _whiteboardPaths = MutableStateFlow<List<WhiteboardPath>>(emptyList())
    val whiteboardPaths = _whiteboardPaths.asStateFlow()

    private val _participants = MutableStateFlow<Map<String, ProfileInfo>>(emptyMap())
    val participants = _participants.asStateFlow()

    private val _sharedFiles = MutableStateFlow<List<SharedFile>>(emptyList())
    val sharedFiles = _sharedFiles.asStateFlow()

    private val _polls = MutableStateFlow<List<PollState>>(emptyList())
    val polls = _polls.asStateFlow()

    // Internal tracking for file transfers
    private val incomingFileMetadata = mutableMapOf<Long, FileMetadata>()
    private val incomingFiles = mutableMapOf<Long, File>()
    private val outgoingFilePayloads = mutableMapOf<Long, SharedFile>()

    init {
        // Handle new connections
        connectionManager.onConnectionEstablished = { endpointId ->
            val currentUser = userPrefs.getCurrentUser()
            if (currentUser != null) {
                val profileInfo = ProfileInfo(
                    username = currentUser.username,
                    displayName = currentUser.displayName,
                    bio = currentUser.bio ?: "",
                    profilePic = currentUser.profilePic ?: "",
                    avatarColor = currentUser.avatarColor
                )
                updateProfile(profileInfo)
            }
        }

        // Listen for incoming payloads
        viewModelScope.launch {
            connectionManager.incomingPayloads.collect { pair ->
                pair?.let { (endpointId, payload) ->
                    if (payload.type == Payload.Type.BYTES) {
                        val eduPayload = PayloadHandler.decodePayload(payload)
                        eduPayload?.let { handlePayload(it, endpointId) }
                    } else if (payload.type == Payload.Type.FILE) {
                        handleFilePayload(payload, endpointId)
                    }
                }
            }
        }

        // Listen for transfer updates
        viewModelScope.launch {
            connectionManager.transferUpdates.collect { pair ->
                pair?.let { (endpointId, update) ->
                    handleTransferUpdate(endpointId, update)
                }
            }
        }
    }

    private fun handlePayload(payload: EduPayload, senderId: String) {
        when (payload.type) {
            PayloadType.CHAT -> {
                val newMsg = ChatMessage(senderId, payload.data, isMe = false)
                _chatMessages.value = _chatMessages.value + newMsg
            }
            PayloadType.WHITEBOARD -> {
                try {
                    val path = gson.fromJson(payload.data, WhiteboardPath::class.java)
                    _whiteboardPaths.value = _whiteboardPaths.value + path
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            PayloadType.FILE_METADATA -> {
                try {
                    val metadata = gson.fromJson(payload.data, FileMetadata::class.java)
                    incomingFileMetadata[metadata.payloadId] = metadata
                    // Notify UI that a file is coming?
                    val placeholder = SharedFile(
                        name = metadata.name,
                        size = metadata.size,
                        uri = Uri.EMPTY, // Not yet available
                        isReceived = true,
                        progress = 0f
                    )
                    // We might want to track this by ID to update it later
                    // For now, just add to list
                    // _sharedFiles.value = _sharedFiles.value + placeholder
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            PayloadType.PROFILE_UPDATE -> {
                try {
                    val profile = gson.fromJson(payload.data, ProfileInfo::class.java)
                    val current = _participants.value.toMutableMap()
                    current[senderId] = profile
                    _participants.value = current
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            PayloadType.POLL -> {
                try {
                    val pollData = gson.fromJson(payload.data, PollData::class.java)
                    val newPoll = PollState(pollData, emptyMap())
                    _polls.value = _polls.value + newPoll
                    
                    // Add a system message to chat
                    val msg = ChatMessage("System", "New Poll: ${pollData.question}", isMe = false)
                    _chatMessages.value = _chatMessages.value + msg
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            PayloadType.VOTE -> {
                try {
                    val voteData = gson.fromJson(payload.data, VoteData::class.java)
                    val currentPolls = _polls.value.toMutableList()
                    val pollIndex = currentPolls.indexOfFirst { it.data.id == voteData.pollId }
                    
                    if (pollIndex != -1) {
                        val poll = currentPolls[pollIndex]
                        val currentVotes = poll.votes.toMutableMap()
                        currentVotes[voteData.voterId] = voteData.optionIndex
                        currentPolls[pollIndex] = poll.copy(votes = currentVotes)
                        _polls.value = currentPolls
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
            PayloadType.HANDSHAKE -> {}
        }
    }

    private fun handleFilePayload(payload: Payload, senderId: String) {
        val payloadId = payload.id
        val metadata = incomingFileMetadata[payloadId]
        
        if (metadata != null) {
            val file = payload.asFile()?.asJavaFile()
            if (file != null) {
                incomingFiles[payloadId] = file
            }
            
            // In a real app, move this file to a permanent location when done
            // For now, we just track it
            val sharedFile = SharedFile(
                name = metadata.name,
                size = metadata.size,
                uri = Uri.EMPTY, // Will be updated on completion
                isReceived = true,
                progress = 0f
            )
            // Add or update list
             _sharedFiles.value = _sharedFiles.value + sharedFile
        }
    }

    private fun handleTransferUpdate(endpointId: String, update: PayloadTransferUpdate) {
        val payloadId = update.payloadId
        
        // Check Incoming
        if (incomingFileMetadata.containsKey(payloadId)) {
            val metadata = incomingFileMetadata[payloadId]!!
            val progress = if (metadata.size > 0) update.bytesTransferred.toFloat() / metadata.size else 0f
            
            // Update the file in the list
            val currentList = _sharedFiles.value.toMutableList()
            val index = currentList.indexOfFirst { it.name == metadata.name && it.size == metadata.size } // Simple matching
            
            if (index != -1) {
                val updatedFile = currentList[index].copy(progress = progress)
                currentList[index] = updatedFile
                _sharedFiles.value = currentList
            } else {
                 // If not found (maybe metadata came after file start?), add it
                 // This logic is a bit racy, but okay for demo
            }

            if (update.status == PayloadTransferUpdate.Status.SUCCESS) {
                // Rename/Move file if needed
                val file = incomingFiles[payloadId]
                if (file != null) {
                    try {
                        val context = getApplication<Application>()
                        // Ensure unique name or overwrite
                        val targetFile = File(context.filesDir, metadata.name)
                        
                        // Copy instead of rename to be safe with Nearby Connections internal file management
                        file.copyTo(targetFile, overwrite = true)
                        
                        val uri = androidx.core.content.FileProvider.getUriForFile(
                            context,
                            "${context.packageName}.provider",
                            targetFile
                        )
                        
                        // Update the file in the list with the new URI
                        val currentList = _sharedFiles.value.toMutableList()
                        val index = currentList.indexOfFirst { it.name == metadata.name && it.size == metadata.size }
                        
                        if (index != -1) {
                            val updatedFile = currentList[index].copy(uri = uri, progress = 1f)
                            currentList[index] = updatedFile
                            _sharedFiles.value = currentList
                        }
                        
                        // Clean up tracking
                        incomingFiles.remove(payloadId)
                        incomingFileMetadata.remove(payloadId)
                    } catch (e: Exception) {
                        e.printStackTrace()
                    }
                }
            }
        }
        // Check Outgoing
        else if (outgoingFilePayloads.containsKey(payloadId)) {
            val file = outgoingFilePayloads[payloadId]!!
            val progress = if (file.size > 0) update.bytesTransferred.toFloat() / file.size else 0f
            
            // Update list
            val currentList = _sharedFiles.value.toMutableList()
            val index = currentList.indexOfFirst { it.name == file.name && it.size == file.size && !it.isReceived }
            
            if (index != -1) {
                val updatedFile = currentList[index].copy(progress = progress)
                currentList[index] = updatedFile
                _sharedFiles.value = currentList
            }
            
            if (update.status == PayloadTransferUpdate.Status.SUCCESS || 
                update.status == PayloadTransferUpdate.Status.FAILURE ||
                update.status == PayloadTransferUpdate.Status.CANCELED) {
                outgoingFilePayloads.remove(payloadId)
            }
        }
    }
    
    fun startAdvertising(name: String) {
        connectionManager.startAdvertising(name)
    }

    fun stopAdvertising() {
        connectionManager.stopAdvertising()
    }

    fun startDiscovery() {
        connectionManager.startDiscovery()
    }

    fun stopDiscovery() {
        connectionManager.stopDiscovery()
    }

    fun connectToPeer(endpointId: String, myName: String) {
        connectionManager.requestConnection(endpointId, myName)
    }

    fun sendChatMessage(message: String) {
        val msg = ChatMessage("Me", message, isMe = true)
        _chatMessages.value = _chatMessages.value + msg
        val payload = PayloadHandler.createChatPayload(message)
        connectionManager.sendPayload(payload)
    }

    fun sendWhiteboardPath(jsonPath: String) {
        try {
            val path = gson.fromJson(jsonPath, WhiteboardPath::class.java)
             _whiteboardPaths.value = _whiteboardPaths.value + path
        } catch (e: Exception) {
            e.printStackTrace()
        }
        val payload = PayloadHandler.createWhiteboardPayload(jsonPath)
        connectionManager.sendPayload(payload)
    }

    fun sendFile(uri: Uri, name: String, size: Long) {
        try {
            val context = getApplication<Application>()
            val pfd = context.contentResolver.openFileDescriptor(uri, "r")
            val filePayload = Payload.fromFile(pfd!!)
            
            val metadata = FileMetadata(name, size, filePayload.id)
            val metadataPayload = PayloadHandler.createFileMetadataPayload(metadata)
            
            // Send Metadata first
            connectionManager.sendPayload(metadataPayload)
            // Send File
            connectionManager.sendPayload(filePayload)
            
            // Add to local list
            val sharedFile = SharedFile(name, size, uri, isReceived = false, progress = 0f)
            _sharedFiles.value = _sharedFiles.value + sharedFile
            
            outgoingFilePayloads[filePayload.id] = sharedFile
            
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun updateProfile(profile: ProfileInfo) {
        val payload = PayloadHandler.createProfilePayload(profile)
        connectionManager.sendPayload(payload)
    }

    fun createPoll(question: String, options: List<String>) {
        val currentUser = userPrefs.getCurrentUser() ?: return
        val pollData = PollData(
            id = System.currentTimeMillis().toString(),
            question = question,
            options = options,
            creatorId = currentUser.username
        )
        
        val newPoll = PollState(pollData, emptyMap())
        _polls.value = _polls.value + newPoll
        
        val payload = PayloadHandler.createPollPayload(pollData)
        connectionManager.sendPayload(payload)
    }

    fun votePoll(pollId: String, optionIndex: Int) {
        val currentUser = userPrefs.getCurrentUser() ?: return
        
        // Update local state
        val currentPolls = _polls.value.toMutableList()
        val pollIndex = currentPolls.indexOfFirst { it.data.id == pollId }
        
        if (pollIndex != -1) {
            val poll = currentPolls[pollIndex]
            val currentVotes = poll.votes.toMutableMap()
            currentVotes[currentUser.username] = optionIndex
            currentPolls[pollIndex] = poll.copy(votes = currentVotes)
            _polls.value = currentPolls
            
            // Send vote
            val voteData = VoteData(pollId, optionIndex, currentUser.username)
            val payload = PayloadHandler.createVotePayload(voteData)
            connectionManager.sendPayload(payload)
        }
    }
}

data class ChatMessage(val senderId: String, val message: String, val isMe: Boolean)
data class WhiteboardPath(val color: Long, val strokeWidth: Float, val points: List<Pair<Float, Float>>)
data class PollState(val data: PollData, val votes: Map<String, Int>) // voterId -> optionIndex
