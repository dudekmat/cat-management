package com.github.dudekmat.catmanagement.user

import com.github.dudekmat.catmanagement.IntegrationTest
import com.github.dudekmat.catmanagement.user.application.port.out.PasswordHasherPort
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean
import org.mockito.Mockito.doAnswer
import org.mockito.ArgumentMatchers.anyString
import org.springframework.transaction.support.TransactionSynchronizationManager

class PasswordCheckIT : IntegrationTest() {

    @MockitoSpyBean
    lateinit var passwordHasher: PasswordHasherPort

    @Test
    fun `slow password hashing happens outside a database transaction`() {
        val name = uniqueName()
        viewer(name)
        val inTransaction = mutableListOf<Boolean>()
        doAnswer {
            inTransaction += TransactionSynchronizationManager.isActualTransactionActive()
            it.callRealMethod()
        }.`when`(passwordHasher).matches(anyString(), anyString())

        assertThat(client().login(name).status).isEqualTo(200)
        assertThat(client().login("nobody").status).isEqualTo(401)
        assertThat(inTransaction).containsExactly(false, false)
    }
}
