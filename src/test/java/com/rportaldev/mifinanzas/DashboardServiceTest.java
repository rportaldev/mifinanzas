package com.rportaldev.mifinanzas;


import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rportaldev.mifinanzas.dto.dashboard.GastoCategoriaDTO;
import com.rportaldev.mifinanzas.dto.dashboard.ResumenFinancieroDTO;
import com.rportaldev.mifinanzas.entity.Usuario;
import com.rportaldev.mifinanzas.enums.TipoMovimiento;
import com.rportaldev.mifinanzas.exception.MontoInvalidoException;
import com.rportaldev.mifinanzas.repository.AporteAhorroRepository;
import com.rportaldev.mifinanzas.repository.MovimientoRepository;
import com.rportaldev.mifinanzas.repository.UsuarioRepository;
import com.rportaldev.mifinanzas.service.DashboardService;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

	private static final String CORREO = "ricardo@test.com";

	@Mock
	private MovimientoRepository movimientoRepository;

	@Mock
	private AporteAhorroRepository aporteAhorroRepository;

	@Mock
	private UsuarioRepository usuarioRepository;

	@InjectMocks
	private DashboardService dashboardService;
	
	
	@Test
	void calculaElDisponible_ingresosMenosGastosMenosAportes() {

		Usuario usuario = new Usuario();
		usuario.setId(1L);
		when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));

		LocalDate desde = LocalDate.of(2026, 10, 1);
		LocalDate hasta = LocalDate.of(2026, 10, 31);

		when(movimientoRepository.sumarMontoPorUsuarioYTipo(1L, TipoMovimiento.INGRESO, desde, hasta))
				.thenReturn(new BigDecimal("900.00"));
		when(movimientoRepository.sumarMontoPorUsuarioYTipo(1L, TipoMovimiento.GASTO, desde, hasta))
				.thenReturn(new BigDecimal("200.00"));
		when(aporteAhorroRepository.sumarAportesPorUsuarioYFecha(1L, desde, hasta))
				.thenReturn(new BigDecimal("200.00"));

		ResumenFinancieroDTO resumen = dashboardService.obtenerResumen(CORREO, 10, 2026);

		assertEquals(new BigDecimal("500.00"), resumen.getDisponible());
	}
	
	
	@Test
	void mesInvalido_lanzaExcepcion() {

		Usuario usuario = new Usuario();
		usuario.setId(1L);
		when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));

		assertThrows(MontoInvalidoException.class,
				() -> dashboardService.obtenerResumen(CORREO, 13, 2026));
	}
	
	
	@Test
	void gastosPorCategoria_convierteLaFilaEnDTO() {

		Usuario usuario = new Usuario();
		usuario.setId(1L);
		when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));

		List<Object[]> filas = new ArrayList<>();
		filas.add(new Object[] { "Comida", new BigDecimal("150.00") });

		when(movimientoRepository.sumarGastosPorCategoria(
				1L, TipoMovimiento.GASTO, LocalDate.of(2026, 10, 1), LocalDate.of(2026, 10, 31)))
				.thenReturn(filas);

		List<GastoCategoriaDTO> resultado = dashboardService.obtenerGastosPorCategoria(CORREO, 10, 2026);

		assertEquals("Comida", resultado.get(0).getCategoria());
		assertEquals(new BigDecimal("150.00"), resultado.get(0).getTotal());
	}

}
