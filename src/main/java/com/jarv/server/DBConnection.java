package com.jarv.server;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class DBConnection {

    private static SessionFactory sessionFactory;

    private DBConnection(){}

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                sessionFactory = new Configuration().configure("hibernate.cfg.xml").buildSessionFactory();
            } catch (Throwable ex) {
                System.err.println("Fallo al inicializar SessionFactory");
                ex.printStackTrace();
            }
        }
        return sessionFactory;
        }

        public static void shutdown(){
            if (sessionFactory != null) {
                sessionFactory.close();
            }
        }
    }

