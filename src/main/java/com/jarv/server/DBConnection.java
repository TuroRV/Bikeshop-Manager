package com.jarv.server;

import com.jarv.domain.*;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class DBConnection {

    private static SessionFactory sessionFactory;

    private DBConnection(){}

    public static synchronized SessionFactory getSessionFactory() {
        if (sessionFactory == null) {
            try {
                Configuration configuration = new Configuration();

                configuration.setProperty("hibernate.connection.driver_class", "com.mysql.cj.jdbc.Driver");
                configuration.setProperty("hibernate.connection.url", Config.get("db.url"));
                configuration.setProperty("hibernate.connection.username", Config.get("db.username"));
                configuration.setProperty("hibernate.connection.password", Config.get("db.password"));
                configuration.setProperty("hibernate.hbm2ddl.auto", "update");
                configuration.setProperty("hibernate.show_sql", "true");
                configuration.setProperty("hibernate.format_sql", "true");

                configuration.setProperty("hibernate.connection.url",
                        Config.get("db.url") + "?useSSL=false&allowPublicKeyRetrieval=true");

                configuration.addAnnotatedClass(Customer.class);
                configuration.addAnnotatedClass(Bicycle.class);
                configuration.addAnnotatedClass(WorkOrder.class);
                configuration.addAnnotatedClass(WorkOrderLine.class);
                configuration.addAnnotatedClass(Piece.class);
                configuration.addAnnotatedClass(Labor.class);
                configuration.addAnnotatedClass(User.class);

                sessionFactory = configuration.buildSessionFactory();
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

