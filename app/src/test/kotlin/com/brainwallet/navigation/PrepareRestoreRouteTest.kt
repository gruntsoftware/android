package com.brainwallet.navigation

import kotlinx.serialization.json.Json
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertSame
import org.junit.Test

class PrepareRestoreRouteTest {

    @Test
    fun `PrepareRestore survives a kotlinx serialization round trip`() {
        // Type-safe navigation (composable<Route.PrepareRestore>) relies on this serializer.
        val serializer = Route.PrepareRestore.serializer()

        val decoded = Json.decodeFromString(serializer, Json.encodeToString(serializer, Route.PrepareRestore))

        assertSame(Route.PrepareRestore, decoded)
    }

    @Test
    fun `PrepareRestore is distinct from Restore`() {
        val route: Route = Route.PrepareRestore

        assertNotEquals(Route.Restore() as Any, route as Any)
    }
}
