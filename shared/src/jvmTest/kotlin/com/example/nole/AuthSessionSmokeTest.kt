package com.example.nole

import com.example.nole.features.auth.data.InMemoryAuthRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class AuthSessionSmokeTest {
    @Test
    fun secondRegisterSurvivesLogout() {
        val auth = InMemoryAuthRepository()
        assertNull(auth.register("a", "One@Mail.com", "pass1"))
        assertEquals("one@mail.com", auth.currentUser.value?.email)
        auth.logout()
        assertNull(auth.currentUser.value)
        assertEquals(1, auth.registeredUsers.value.size)
        assertNull(auth.register("b", "two@mail.com", "pass2"))
        assertEquals("two@mail.com", auth.currentUser.value?.email)
        assertEquals(2, auth.registeredUsers.value.size)
        auth.logout()
        assertNull(auth.login("two@mail.com", "pass2"))
        assertNotNull(auth.currentUser.value)
        assertNull(auth.login("ONE@mail.com", "pass1"))
    }
}
