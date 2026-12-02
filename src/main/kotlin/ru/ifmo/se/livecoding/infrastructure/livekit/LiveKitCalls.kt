package ru.ifmo.se.livecoding.infrastructure.livekit

import retrofit2.Call

class LiveKitException(
    message: String,
) : RuntimeException(message)

fun <T> Call<T>.executeOrThrow(): T? {
    val response = execute()
    if (!response.isSuccessful) {
        throw LiveKitException("LiveKit responded with ${response.code()}: ${response.errorBody()?.string().orEmpty()}")
    }
    return response.body()
}
