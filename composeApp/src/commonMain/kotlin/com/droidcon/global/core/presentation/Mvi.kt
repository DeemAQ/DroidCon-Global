package com.droidcon.global.core.presentation

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

interface Event
interface Effect

interface Mvi<ViewEvent : Event, ViewEffect : Effect> {
    val effect: Flow<ViewEffect>
    fun handleEvent(event: ViewEvent)
    suspend fun emitEffect(effect: ViewEffect)
}

class MviDelegate<ViewEvent : Event, ViewEffect : Effect> : Mvi<ViewEvent, ViewEffect> {
    private val _effect = Channel<ViewEffect>(Channel.BUFFERED)
    override val effect: Flow<ViewEffect> = _effect.receiveAsFlow()

    override fun handleEvent(event: ViewEvent) {}

    override suspend fun emitEffect(effect: ViewEffect) {
        _effect.send(effect)
    }
}
