package com.example.edu_connect.data

import com.google.android.gms.nearby.connection.Payload
import com.google.gson.Gson
import java.nio.charset.StandardCharsets

enum class PayloadType {
    CHAT,
    WHITEBOARD,
    HANDSHAKE, // For future user info exchange
    FILE_METADATA,
    PROFILE_UPDATE,
    POLL,
    VOTE
}

data class EduPayload(
    val type: PayloadType,
    val data: String // JSON data
)

data class FileMetadata(
    val name: String,
    val size: Long,
    val payloadId: Long
)

data class PollData(
    val id: String,
    val question: String,
    val options: List<String>,
    val creatorId: String
)

data class VoteData(
    val pollId: String,
    val optionIndex: Int,
    val voterId: String
)

data class ProfileInfo(
    val username: String,
    val displayName: String,
    val bio: String,
    val profilePic: String,
    val avatarColor: Long
)

object PayloadHandler {
    private val gson = Gson()

    fun createChatPayload(message: String): Payload {
        val eduPayload = EduPayload(PayloadType.CHAT, message)
        val json = gson.toJson(eduPayload)
        return Payload.fromBytes(json.toByteArray(StandardCharsets.UTF_8))
    }

    fun createWhiteboardPayload(pathJson: String): Payload {
        val eduPayload = EduPayload(PayloadType.WHITEBOARD, pathJson)
        val json = gson.toJson(eduPayload)
        return Payload.fromBytes(json.toByteArray(StandardCharsets.UTF_8))
    }

    fun createFileMetadataPayload(metadata: FileMetadata): Payload {
        val jsonMetadata = gson.toJson(metadata)
        val eduPayload = EduPayload(PayloadType.FILE_METADATA, jsonMetadata)
        val json = gson.toJson(eduPayload)
        return Payload.fromBytes(json.toByteArray(StandardCharsets.UTF_8))
    }

    fun createProfilePayload(profile: ProfileInfo): Payload {
        val jsonProfile = gson.toJson(profile)
        val eduPayload = EduPayload(PayloadType.PROFILE_UPDATE, jsonProfile)
        val json = gson.toJson(eduPayload)
        return Payload.fromBytes(json.toByteArray(StandardCharsets.UTF_8))
    }

    fun createPollPayload(poll: PollData): Payload {
        val jsonPoll = gson.toJson(poll)
        val eduPayload = EduPayload(PayloadType.POLL, jsonPoll)
        val json = gson.toJson(eduPayload)
        return Payload.fromBytes(json.toByteArray(StandardCharsets.UTF_8))
    }

    fun createVotePayload(vote: VoteData): Payload {
        val jsonVote = gson.toJson(vote)
        val eduPayload = EduPayload(PayloadType.VOTE, jsonVote)
        val json = gson.toJson(eduPayload)
        return Payload.fromBytes(json.toByteArray(StandardCharsets.UTF_8))
    }

    fun decodePayload(payload: Payload): EduPayload? {
        if (payload.type == Payload.Type.BYTES) {
            val bytes = payload.asBytes() ?: return null
            val json = String(bytes, StandardCharsets.UTF_8)
            return try {
                gson.fromJson(json, EduPayload::class.java)
            } catch (e: Exception) {
                e.printStackTrace()
                null
            }
        }
        return null
    }
}
