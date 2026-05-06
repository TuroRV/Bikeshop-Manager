package com.jarv.server.dao.impl;

import com.jarv.domain.Piece;
import com.jarv.server.DBConnection;
import com.jarv.server.dao.PieceDAO;
import org.hibernate.Session;

import java.util.List;
import java.util.Optional;

public class PieceDAOImpl implements PieceDAO {
    @Override
    public Optional<Piece> findById(Long id) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            Piece piece = session.get(Piece.class, id);
            return Optional.ofNullable(piece);
        }
    }

    @Override
    public List<Piece> findByName(String name) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery(
                            "FROM Piece p WHERE lower(p.name) LIKE lower(:name)", Piece.class)
                    .setParameter("name", "%" + name + "%")
                    .list();
        }
    }

    @Override
    public List<Piece> findAll() {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            return session.createQuery("from Piece", Piece.class).list();
        }
    }

    @Override
    public void insert(Piece piece) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.persist(piece);
            session.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error insertando pieza en base de datos");
            ex.printStackTrace();
        }

    }

    @Override
    public void update(Piece piece) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.merge(piece);
            session.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error actualizando pieza en base de datos");
            ex.printStackTrace();
        }

    }

    @Override
    public void delete(Piece piece) {
        try (Session session = DBConnection.getSessionFactory().openSession()) {
            session.beginTransaction();
            session.remove(session.merge(piece));
            session.getTransaction().commit();
        } catch (Exception ex) {
            System.out.println("Error eliminando pieza en base de datos");
            ex.printStackTrace();
        }

    }
}
