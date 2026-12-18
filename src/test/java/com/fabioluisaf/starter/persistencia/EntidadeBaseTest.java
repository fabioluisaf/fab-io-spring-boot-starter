package com.fabioluisaf.starter.persistencia;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class EntidadeBaseTest {

  @Test
  void entidadesSaoIguaisPeloId() {
    final var id = UUID.randomUUID();
    final var primeira = comId(id);
    final var segunda = comId(id);

    assertEquals(primeira, segunda);
    assertEquals(primeira.hashCode(), segunda.hashCode());
    assertNotEquals(primeira, comId(UUID.randomUUID()));
  }

  @Test
  void entidadesSemIdSoSaoIguaisAElasMesmas() {
    final var primeira = new Entidade();

    assertEquals(primeira, primeira);
    assertNotEquals(primeira, new Entidade());
  }

  private static Entidade comId(UUID id) {
    final var entidade = new Entidade();

    ReflectionTestUtils.setField(entidade, "id", id);

    return entidade;
  }

  private static class Entidade extends EntidadeBase {}
}
