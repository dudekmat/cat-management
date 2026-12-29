package com.github.dudekmat.catmanagement.user.application.port.`in`

import com.github.dudekmat.catmanagement.common.error.InvalidInputException
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.catchThrowableOfType
import org.junit.jupiter.api.Test

class RegisterUserCommandTest {

    private fun invalidFields(username: String, password: String) =
        catchThrowableOfType(InvalidInputException::class.java) { RegisterUserCommand(username, password) }
            ?.errors?.map { it.field }

    @Test
    fun `normalizes the username`() {
        assertThat(RegisterUserCommand("  Anna.K ", "password1").username).isEqualTo("anna.k")
    }

    @Test
    fun `rejects bad usernames and passwords`() {
        assertThat(invalidFields("ab", "password1")).containsExactly("username")
        assertThat(invalidFields("has space", "password1")).containsExactly("username")
        assertThat(invalidFields("anna", "short")).containsExactly("password")
        assertThat(invalidFields("anna", " ".repeat(8))).containsExactly("password")
        assertThat(invalidFields("anna", "ż".repeat(37))).containsExactly("password")
    }
}
