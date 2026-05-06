package com.jarv.server.service.impl;

import com.jarv.domain.Piece;
import com.jarv.server.dao.PieceDAO;
import com.jarv.server.dao.impl.PieceDAOImpl;
import com.jarv.server.service.PieceService;

import java.util.List;
import java.util.Optional;

public class PieceServiceImpl implements PieceService {

    private final PieceDAO pieceDAO = new PieceDAOImpl();

    @Override
    public Optional<Piece> findById(Long id) {
        return pieceDAO.findById(id);
    }

    @Override
    public List<Piece> findByName(String name) {
        return pieceDAO.findByName(name);
    }

    @Override
    public List<Piece> findAll() {
        return pieceDAO.findAll();
    }

    @Override
    public void insert(Piece piece) {
        pieceDAO.insert(piece);
    }

    @Override
    public void update(Piece piece) {
        pieceDAO.update(piece);
    }

    @Override
    public void delete(Piece piece) {
        pieceDAO.delete(piece);
    }
}
