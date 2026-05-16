package com.jarv.server.handler;

import com.jarv.domain.Piece;
import com.jarv.protocol.Request;
import com.jarv.protocol.Response;
import com.jarv.server.service.PieceService;
import com.jarv.server.service.impl.PieceServiceImpl;
import jakarta.persistence.OptimisticLockException;

import java.util.List;
import java.util.Optional;

public class PieceHandler implements Handler {
    private final PieceService pieceService = new PieceServiceImpl();

    @Override
    public Response handle(Request request) {
        Response response = null;

        switch (request.getOperation()) {
            case GET_PIECE_BY_ID:
                Long id = (Long) request.getData();
                Optional<Piece> piece = pieceService.findById(id);
                if (piece.isPresent()) {
                    response = new Response(true, piece.get(), null);
                } else {
                    response = new Response(false, null, "Pieza no encontrada");
                }
                break;
            case GET_PIECE_BY_NAME:
                String name = (String) request.getData();
                List<Piece> piecesByName = pieceService.findByName(name);
                response = new Response(true, piecesByName, null);
                break;
            case GET_ALL_PIECES:
                List<Piece> pieces = pieceService.findAll();
                response = new Response(true, pieces, null);
                break;
            case INSERT_PIECE:
                Piece newPiece = (Piece) request.getData();
                Optional<Piece> existingPiece = pieceService.findById(newPiece.getId());
                if (existingPiece.isPresent()) {
                    response = new Response(false, null, "Ya existe una pieza con esta referencia");
                } else {
                    pieceService.insert(newPiece);
                    response = new Response(true, null, null);
                }
                break;
            case UPDATE_PIECE:
                Piece updatedPiece = (Piece) request.getData();
                try {
                    pieceService.update(updatedPiece);
                    response = new Response(true, null, null);
                } catch (OptimisticLockException e) {
                    response = new Response(false, null, "La pieza ha sido modificada por otro usuario. Por favor recarga los datos.");
                }
                break;
            case DELETE_PIECE:
                Piece deletedPiece = (Piece) request.getData();
                pieceService.delete(deletedPiece);
                response = new Response(true, null, null);
                break;
        }
        return response;
    }
}
