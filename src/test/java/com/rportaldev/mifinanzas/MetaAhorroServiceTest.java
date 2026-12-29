package com.rportaldev.mifinanzas;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.rportaldev.mifinanzas.entity.MetaAhorro;
import com.rportaldev.mifinanzas.enums.EstadoMeta;
import com.rportaldev.mifinanzas.repository.AporteAhorroRepository;
import com.rportaldev.mifinanzas.repository.MetaAhorroRepository;
import com.rportaldev.mifinanzas.service.MetaAhorroService;

@ExtendWith(MockitoExtension.class)
class MetaAhorroServiceTest {

	@Mock
	private MetaAhorroRepository metaAhorroRepository;

	@Mock
	private AporteAhorroRepository aporteAhorroRepository;

	@InjectMocks
	private MetaAhorroService metaAhorroService;
	
	@Test
	void pasaACompletada_cuandoLoAhorradoLlegaAlObjetivo() {

		MetaAhorro meta = new MetaAhorro();
		meta.setId(1L);
		meta.setMontoObjetivo(new BigDecimal("1200"));
		meta.setEstado(EstadoMeta.ACTIVA);

		when(aporteAhorroRepository.sumarAportesPorMeta(1L))
				.thenReturn(new BigDecimal("1200"));

		metaAhorroService.verificarYActualizarEstado(meta);

		assertEquals(EstadoMeta.COMPLETADA, meta.getEstado());
	}
	
	@Test
	void sigueActiva_cuandoLoAhorradoNoLlegaAlObjetivo() {

		MetaAhorro meta = new MetaAhorro();
		meta.setId(1L);
		meta.setMontoObjetivo(new BigDecimal("1200"));
		meta.setEstado(EstadoMeta.ACTIVA);

		when(aporteAhorroRepository.sumarAportesPorMeta(1L))
				.thenReturn(new BigDecimal("500"));

		metaAhorroService.verificarYActualizarEstado(meta);

		assertEquals(EstadoMeta.ACTIVA, meta.getEstado());
	}

	@Test
	void cancelada_noCambiaDeEstado() {

		MetaAhorro meta = new MetaAhorro();
		meta.setId(1L);
		meta.setMontoObjetivo(new BigDecimal("1200"));
		meta.setEstado(EstadoMeta.CANCELADA);

		metaAhorroService.verificarYActualizarEstado(meta);

		assertEquals(EstadoMeta.CANCELADA, meta.getEstado());
	}

}
