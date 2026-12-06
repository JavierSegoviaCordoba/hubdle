package com.kotlin.jvm

import app.cash.molecule.RecompositionMode
import app.cash.molecule.moleculeFlow
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.takeWhile
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking

class MoleculeTest {

    @Test
    fun states() {
        val states: List<FooState> = runBlocking {
            val store = FooMoleculeStore(FooDatasource())
            moleculeFlow(RecompositionMode.Immediate) { store.state() }
                .onEach { state ->
                    if (state.counter == 1) store.effect(FooEffect.A)
                    if (state.counter == 3) store.effect(FooEffect.B)
                }
                .takeWhile { state -> state.counter < 5 }
                .toList()
        }
        assertTrue(states.any { state -> state.name == "Unknown" })
        assertTrue(states.any { state -> state.name == "B" })
    }
}
