package edu.augusta.sccs.betting.mysql;

import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;

public class DbConfig {
    private final SessionFactory sessionFactory;

    private DbConfig(String configFile) {
        Configuration hibernateConfig = new Configuration();
        hibernateConfig.configure(configFile);

        // Betting app entities
        hibernateConfig.addAnnotatedClass(DbUser.class);
        hibernateConfig.addAnnotatedClass(DbWallet.class);
        hibernateConfig.addAnnotatedClass(DbBet.class);
        hibernateConfig.addAnnotatedClass(DbIdempotencyRecord.class);

        sessionFactory = hibernateConfig.buildSessionFactory();
    }

    private static DbConfig instance = null;

    public static SessionFactory getSessionFactory() {
        if (instance == null) {
            String configFile = "hibernate.cfg.xml";  // default for Docker
            System.out.println("Using Hibernate config: " + configFile);
            instance = new DbConfig(configFile);
        }
        return instance.sessionFactory;
    }

    // For testing allows manual specification
    public static SessionFactory getSessionFactory(String configFile) {
        if (instance == null) {
            instance = new DbConfig(configFile);
        }
        return instance.sessionFactory;
    }
}
