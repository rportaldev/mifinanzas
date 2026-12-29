package com.rportaldev.mifinanzas;


import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rportaldev.mifinanzas.dto.categoria.CategoriaRequestDTO;
import com.rportaldev.mifinanzas.entity.Categoria;
import com.rportaldev.mifinanzas.entity.Usuario;
import com.rportaldev.mifinanzas.enums.TipoMovimiento;
import com.rportaldev.mifinanzas.exception.CategoriaInvalidaException;
import com.rportaldev.mifinanzas.repository.CategoriaRepository;
import com.rportaldev.mifinanzas.repository.MovimientoRepository;
import com.rportaldev.mifinanzas.repository.UsuarioRepository;
import com.rportaldev.mifinanzas.service.CategoriaService;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

	private static final String CORREO = "ricardo@test.com";

	@Mock
	private CategoriaRepository categoriaRepository;

	@Mock
	private UsuarioRepository usuarioRepository;

	@Mock
	private MovimientoRepository movimientoRepository;

	@InjectMocks
	private CategoriaService categoriaService;

	
	
	@Test
	void crearCategoria_conNombreDuplicado_lanzaExcepcionYNoGuarda() {

		Usuario usuario = new Usuario();
		usuario.setId(1L);
		when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
		when(categoriaRepository.existsByNombreAndUsuarioIdAndTipo("Comida", 1L, TipoMovimiento.GASTO))
				.thenReturn(true);

		CategoriaRequestDTO dto = new CategoriaRequestDTO("Comida", TipoMovimiento.GASTO);

		assertThrows(CategoriaInvalidaException.class,
				() -> categoriaService.crearCategoria(CORREO, dto));

		verify(categoriaRepository, never()).save(any());
	}

	
	
	@Test
	void eliminarCategoria_conMovimientos_lanzaExcepcionYNoBorra() {

		Usuario usuario = new Usuario();
		usuario.setId(1L);
		Categoria comida = new Categoria(10L, "Comida", TipoMovimiento.GASTO, usuario);

		when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
		when(categoriaRepository.findByIdAndUsuarioId(10L, 1L)).thenReturn(Optional.of(comida));
		when(movimientoRepository.existsByCategoriaId(10L)).thenReturn(true);

		assertThrows(CategoriaInvalidaException.class,
				() -> categoriaService.eliminarCategoria(CORREO, 10L));

		verify(categoriaRepository, never()).delete(any());
	}
	
	
	@Test
	void eliminarCategoria_sinMovimientos_laBorra() {

		Usuario usuario = new Usuario();
		usuario.setId(1L);
		Categoria comida = new Categoria(10L, "Comida", TipoMovimiento.GASTO, usuario);

		when(usuarioRepository.findByCorreo(CORREO)).thenReturn(Optional.of(usuario));
		when(categoriaRepository.findByIdAndUsuarioId(10L, 1L)).thenReturn(Optional.of(comida));
		when(movimientoRepository.existsByCategoriaId(10L)).thenReturn(false);

		categoriaService.eliminarCategoria(CORREO, 10L);

		verify(categoriaRepository).delete(comida);
	}
}
