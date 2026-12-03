package util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class ApplicationContext {
    private static ApplicationContext instance;
    private Map<Class<?>, Object> beans = new HashMap<>();

    private ApplicationContext() {
        initializingBean();
    }

    private void initializingBean() {
        registerBean(EntityManagerFactory.class, createEntityManagerFactory());
        registerBean(EntityManager.class, createEntityManager());
        registerBean(TransactionManager.class, createTransactionManager());
        registerBean(TransactionRepository.class, createTransactionRepository());
        registerBean(AccountRepository.class, createAccountRepository());
        registerBean(AccountFactory.class, createAccountFactory());
        registerBean(TransactionFactory.class, createTransactionFactory());
        registerBean(Console.class, createSystemConsole());
        registerBean(AdminMenu.class, createAdminMenu());
        registerBean(OwnerMenu.class, createOwnerMenu());
        registerBean(MainMenu.class, createMainMenu());
    }

    private EntityManager createEntityManager() {
        EntityManager entityManager = (EntityManager) beans.get(EntityManager.class);
        if (entityManager == null) {
            entityManager = getBean(EntityManagerFactory.class).createEntityManager();
        }
        return entityManager;
    }


    private EntityManagerFactory createEntityManagerFactory() {
        EntityManagerFactory entityManagerFactory = (EntityManagerFactory) beans.get(EntityManagerFactory.class);
        if (entityManagerFactory == null) {
            entityManagerFactory = Persistence.createEntityManagerFactory("default");
        }
        return entityManagerFactory;
    }

    private <T> void registerBean(Class<T> tClass, T t) {
        beans.put(tClass, t);
    }

    public static ApplicationContext getInstance() {
        if (instance == null) {
            instance = new ApplicationContext();
        }
        return instance;
    }

    public <T> T getBean(Class<T> tClass) {
        Object bean = beans.get(tClass);
        if (Objects.isNull(bean)) {
            throw new RuntimeException("no bean found for class: " + tClass.getSimpleName());
        }
        return tClass.cast(bean);
    }


}



