package com.uc15.sharpWeb.model;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RepositoryUsuario extends JpaRepository<UsuarioEntity, Integer>{
    List<UsuarioEntity> findByTipo(UsuarioEntity.TipoUsuario tipo);
    UsuarioEntity findByTipoAndIdTipo(UsuarioEntity.TipoUsuario tipo, Integer idTipo);
    List<UsuarioEntity> findByLoginContainingIgnoreCase(String login);
    List<UsuarioEntity> findByLogin(String login);
    boolean existsByLogin(String login);
}
