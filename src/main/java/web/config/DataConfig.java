package web.config;

import org.apache.commons.dbcp2.BasicDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;
import org.springframework.core.env.Environment;
import org.springframework.dao.annotation.PersistenceExceptionTranslationPostProcessor;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.sql.DataSource;
import java.util.Properties;


@Configuration
@PropertySource("classpath:db.properties")
@PropertySource("classpath:hibernate.properties")
@EnableTransactionManagement
@ComponentScan(value = "web")
public class DataConfig {

    @Autowired
    private Environment env;

    @Bean
    public DataSource getDataSource() {
        BasicDataSource dataSource = new BasicDataSource();

        // Основные параметры подключения
        dataSource.setDriverClassName(env.getProperty("db.driver"));
        dataSource.setUrl(env.getProperty("db.url"));
        dataSource.setUsername(env.getProperty("db.username"));
        dataSource.setPassword(env.getProperty("db.password"));

        // Настройки пула DBCP2
        dataSource.setInitialSize(Integer.parseInt(env.getProperty("db.initialSize", "5")));
        dataSource.setMaxTotal(Integer.parseInt(env.getProperty("db.maxTotal", "20")));
        dataSource.setMaxIdle(Integer.parseInt(env.getProperty("db.maxIdle", "10")));
        dataSource.setMinIdle(Integer.parseInt(env.getProperty("db.minIdle", "5")));
        dataSource.setMaxWaitMillis(Integer.parseInt(env.getProperty("db.maxWaitMillis")));

        // Дополнительные настройки (опционально)
        dataSource.setTestOnBorrow(Boolean.parseBoolean(env.getProperty("db.testOnBorrow", "true")));
        dataSource.setValidationQuery(env.getProperty("db.validationQuery", "SELECT 1"));
        dataSource.setTestWhileIdle(Boolean.parseBoolean(env.getProperty("db.testWhileIdle", "true")));
        dataSource.setTimeBetweenEvictionRunsMillis(Long.parseLong(env.getProperty("db.timeBetweenEvictionRunsMillis", "60000")));
        dataSource.setMinEvictableIdleTimeMillis(Long.parseLong(env.getProperty("db.minEvictableIdleTimeMillis", "60000")));

        return dataSource;
    }

    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory() {
        LocalContainerEntityManagerFactoryBean em = new LocalContainerEntityManagerFactoryBean();
        em.setDataSource(getDataSource());
        em.setPackagesToScan("web.model");
        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        em.setJpaVendorAdapter(vendorAdapter);
        em.setJpaProperties(hibernateProperties());

        return em;
    }

    @Bean
    public PlatformTransactionManager transactionManager() {
        JpaTransactionManager transactionManager = new JpaTransactionManager();
        transactionManager.setEntityManagerFactory(entityManagerFactory().getObject());
        return transactionManager;
    }

    private Properties hibernateProperties() {
        Properties properties = new Properties();
        properties.put("jakarta.persistence.schema-generation.database.action",
                env.getProperty("hibernate.hbm2ddl.auto", "none"));
        properties.put("hibernate.dialect",
                env.getProperty("hibernate.dialect", "org.hibernate.dialect.MySQLDialect"));
        properties.put("hibernate.show_sql",
                env.getProperty("hibernate.show_sql", "false"));
        properties.put("hibernate.format_sql",
                env.getProperty("hibernate.format_sql", "false"));

        return properties;
    }

    @Bean
    public PersistenceExceptionTranslationPostProcessor exceptionTranslation(){
        return new PersistenceExceptionTranslationPostProcessor();
    }
}

