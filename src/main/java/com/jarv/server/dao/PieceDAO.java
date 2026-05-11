package com.jarv.server.dao;

import com.jarv.domain.Piece;

import java.util.List;
import java.util.Optional;

public interface PieceDAO {
    Optional<Piece> findById(Long id);

    List<Piece> findByName(String name);

    List<Piece> findAll();

    void insert(Piece piece);

    void update(Piece piece);

    void delete(Piece piece);

    boolean hasLines(Piece piece);
}
