package com.rportaldev.mifinanzas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rportaldev.mifinanzas.dto.movimiento.MovimientoRequestDTO;
import com.rportaldev.mifinanzas.dto.movimiento.MovimientoResponseDTO;
import com.rportaldev.mifinanzas.entity.Categoria;
import com.rportaldev.mifinanzas.entity.Movimiento;
import com.rportaldev.mifinanzas.entity.Usuario;
import com.rportaldev.mifinanzas.enums.TipoMovimiento;
import com.rportaldev.mifinanzas.exception.CategoriaInvalidaException;
import com.rportaldev.mifinanzas.exception.MontoInvalidoException;
import com.rportaldev.mifinanzas.repository.CategoriaRepository;
import com.rportaldev.mifinanzas.repository.MovimientoRepository;
import com.rportaldev.mifinanzas.repository.UsuarioRepository;
import com.rportaldev.mifinanzas.service.MovimientoService;

@ExtendWith(MockitoExtension.class)
class MovimientoServiceTest {

	private static final String CORREO = "ricardo@test.com";

	@Mock
	private MovimientoRepository movimientoRepository;

	@Mock
	private CategoriaRepository categoriaRepository;

	@Mock
	private UsuarioRepository usuarioRepository;

	@InjectMocks
	private MovimientoService movimientoService;

	
	@Test
	void crearMovimiento_guardaElMovimiento() {

		Usuario usuario = new Usuario();
		usuario.setId(1L);
		Categoria comida = new Categoria(10L, "Comida", TipoMovimiento.GASTO, usuario);

		when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
		when(categoriaRepository.findByIdAndUsuarioId(10L, 1L)).thenReturn(Optional.of(comida));

		MovimientoRequestDTO dto = new MovimientoRequestDTO(
				TipoMovimiento.GASTO, new BigDecimal("8.50"),
				LocalDate.of(2026, 10, 20), "Almuerzo", 10L);

		MovimientoResponseDTO respuesta = movimientoService.crearMovimiento(CORREO, dto);

		verify(movimientoRepository).save(any(Movimiento.class));
		assertEquals("Comida", respuesta.getCategoriaNombre());
	}
	
	
	@Test
	void crearMovimiento_conTipoDistintoAlDeLaCategoria_lanzaExcepcion() {

		Usuario usuario = new Usuario();
		usuario.setId(1L);
		Categoria salario = new Categoria(11L, "Salario", TipoMovimiento.INGRESO, usuario);

		when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
		when(categoriaRepository.findByIdAndUsuarioId(11L, 1L)).thenReturn(Optional.of(salario));

		MovimientoRequestDTO dto = new MovimientoRequestDTO(
				TipoMovimiento.GASTO, new BigDecimal("50.00"),
				LocalDate.of(2026, 10, 20), "Prueba", 11L);

		assertThrows(CategoriaInvalidaException.class,
				() -> movimientoService.crearMovimiento(CORREO, dto));
	}
	
	
	@Test
	void crearMovimiento_conMontoCero_lanzaExcepcionYNoGuarda() {

		Usuario usuario = new Usuario();
		usuario.setId(1L);
		Categoria comida = new Categoria(10L, "Comida", TipoMovimiento.GASTO, usuario);

		when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
		when(categoriaRepository.findByIdAndUsuarioId(10L, 1L)).thenReturn(Optional.of(comida));

		MovimientoRequestDTO dto = new MovimientoRequestDTO(
				TipoMovimiento.GASTO, new BigDecimal("0"),
				LocalDate.of(2026, 10, 20), "Prueba", 10L);

		assertThrows(MontoInvalidoException.class,
				() -> movimientoService.crearMovimiento(CORREO, dto));

		verify(movimientoRepository, never()).save(any());
	}
}
