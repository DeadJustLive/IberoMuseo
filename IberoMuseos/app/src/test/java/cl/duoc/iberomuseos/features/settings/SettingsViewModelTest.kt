package cl.duoc.iberomuseos.features.settings

import cl.duoc.iberomuseos.data.local.UserSessionData
import cl.duoc.iberomuseos.features.auth.model.UserRole
import cl.duoc.iberomuseos.features.settings.model.UnitSystem
import cl.duoc.iberomuseos.features.settings.model.calculateInitials
import cl.duoc.iberomuseos.features.settings.viewmodel.SettingsViewModel
import cl.duoc.iberomuseos.testutil.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SettingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `calculateInitials calcula correctamente iniciales simples y compuestas`() {
        assertEquals("FC", calculateInitials("Freddy Campos"))
        assertEquals("AB", calculateInitials("Ana Belén Pérez"))
        assertEquals("MU", calculateInitials("Museo"))
        assertEquals("IM", calculateInitials(""))
        assertEquals("IM", calculateInitials("   "))
    }

    @Test
    fun `updateProfile actualiza campos y recalcula iniciales`() {
        val viewModel = SettingsViewModel()
        viewModel.updateProfile(
            name = "Gabriela Mistral",
            role = "Curadora Patrimonial",
            email = "gmistral@museomuseos.cl",
            phone = "+56 9 1234 5678",
        )

        val state = viewModel.uiState.value
        assertEquals("Gabriela Mistral", state.profile.name)
        assertEquals("Curadora Patrimonial", state.profile.role)
        assertEquals("gmistral@museomuseos.cl", state.profile.email)
        assertEquals("+56 9 1234 5678", state.profile.phone)
        assertEquals("GM", state.profile.initials)
    }

    @Test
    fun `updateShippingData actualiza datos de despacho`() {
        val viewModel = SettingsViewModel()
        viewModel.updateShippingData(
            street = "Alameda",
            number = "1020",
            city = "Santiago",
            region = "RM",
            phone = "+56 9 9999 8888",
        )

        val shipping = viewModel.uiState.value.shippingData
        assertEquals("Alameda", shipping.street)
        assertEquals("1020", shipping.number)
        assertEquals("Santiago", shipping.city)
        assertEquals("RM", shipping.region)
        assertEquals("+56 9 9999 8888", shipping.phone)
    }

    @Test
    fun `updateUnitSystem cambia entre metrico e imperial`() {
        val viewModel = SettingsViewModel()
        assertEquals(UnitSystem.METRIC, viewModel.uiState.value.unitSystem)

        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        assertEquals(UnitSystem.IMPERIAL, viewModel.uiState.value.unitSystem)

        viewModel.updateUnitSystem(UnitSystem.METRIC)
        assertEquals(UnitSystem.METRIC, viewModel.uiState.value.unitSystem)
    }

    @Test
    fun `onNotificationsChange alterna el estado del switch`() {
        val viewModel = SettingsViewModel()
        assertTrue(viewModel.uiState.value.notificationsEnabled)

        viewModel.onNotificationsChange(false)
        assertFalse(viewModel.uiState.value.notificationsEnabled)

        viewModel.onNotificationsChange(true)
        assertTrue(viewModel.uiState.value.notificationsEnabled)
    }

    @Test
    fun `syncSession actualiza perfil con rol e institucion`() {
        val viewModel = SettingsViewModel()
        val session = UserSessionData(
            userName = "Dr. Alberto Cruz",
            userEmail = "acruz@patrimonio.cl",
            role = UserRole.RESEARCHER,
            institutionOrUniversity = "Museo Histórico Nacional",
            careerOrId = "ORCID: 0000-0001-2345-6789",
        )
        viewModel.syncSession(session)

        val state = viewModel.uiState.value
        assertEquals("Dr. Alberto Cruz", state.profile.name)
        assertEquals("acruz@patrimonio.cl", state.profile.email)
        assertEquals("Investigador · Museo Histórico Nacional", state.profile.role)
        assertEquals("DA", state.profile.initials)
    }
}
