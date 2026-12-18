package com.fabioluisaf.starter.identidade;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Optional;

public interface ProvedorIdentidade {

  Optional<IdentidadeExterna> identificar(HttpServletRequest request);
}
