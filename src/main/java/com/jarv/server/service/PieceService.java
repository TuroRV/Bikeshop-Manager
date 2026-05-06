package com.jarv.server.service;

import com.jarv.domain.Piece;

import java.util.List;
import java.util.Optional;

public interface PieceService {
    Optional<Piece> findById(Long id);

    List<Piece> findByName(String name);

    List<Piece> findAll();

    void insert(Piece piece);

    void update(Piece piece);

    void delete(Piece piece);
}
