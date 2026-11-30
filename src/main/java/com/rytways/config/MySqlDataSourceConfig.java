package com.rytways.config;

import java.util.HashMap;
import java.util.Map;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.hibernate.boot.model.naming.CamelCaseToUnderscoresNamingStrategy;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.JpaVendorAdapter;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@Configuration
@EnableTransactionManagement
@EnableJpaRepositories(
    basePackages = "com.rytways.repository",
    entityManagerFactoryRef = "mysqlEntityManagerFactory",
    transactionManagerRef = "mysqlTransactionManager"
)
@EntityScan(basePackages = "com.rytways.model") 
public class MySqlDataSourceConfig {
	
	@Value("${spring.datasource.url}")
	private String url;
	
	@Value("${spring.datasource.username}")
	private String username;
	
	@Value("${spring.datasource.password}")
	private String password;
	
	@Value("${spring.datasource.driver-class-name}")
	private String className;
	
	@Value("${spring.jpa.properties.hibernate.dialect}")
	private String dialect;
	
	@Primary
	@Bean(name = "PrimaryDataSource")
	public DataSource datasource() {
		DriverManagerDataSource ds = new DriverManagerDataSource();
		ds.setUrl(url);
		ds.setUsername(username);
		ds.setPassword(password);
		ds.setDriverClassName(className);
		return ds;
	}

	    @Primary
	    @Bean(name = "mysqlEntityManagerFactory")
	    public LocalContainerEntityManagerFactoryBean mysqlEntityManagerFactory() {
	    	LocalContainerEntityManagerFactoryBean bean = new LocalContainerEntityManagerFactoryBean();
	    	bean.setDataSource(datasource());
	    	JpaVendorAdapter adapter = new HibernateJpaVendorAdapter();
	    	bean.setJpaVendorAdapter(adapter);
	    	Map<String, Object> props = new HashMap<String, Object>();
	    	props.put("hibernate.hbm2ddl.auto", "update");
	    	props.put("hibernate.dialect", dialect);
	    	props.put("hibernate.physical_naming_strategy", CamelCaseToUnderscoresNamingStrategy.class.getName());
	    	props.put("hibernate.show_sql", true);      
	    	props.put("hibernate.format_sql", true);
	    	bean.setJpaPropertyMap(props);
	    	bean.setPackagesToScan("com.rytways.model");
	    	return bean;
	    }

	    @Primary
	    @Bean(name = "mysqlTransactionManager")
	    public PlatformTransactionManager mysqlTransactionManager(
	            @Qualifier("mysqlEntityManagerFactory") EntityManagerFactory emf) {
	        return new JpaTransactionManager(emf);
	    }
}
