package com.rytways.config;

import java.util.HashMap;
import java.util.Map;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
    basePackages = "com.rytways.mssql1.repo",
    entityManagerFactoryRef = "thirdEntityManagerFactory",
    transactionManagerRef = "thirdTransactionManager"
)
@EntityScan(basePackages = "com.rytways.mssql1.model") 
public class SqlServerDataSourceConfig1 {

	@Value("${third.datasource.url}")
	private String url;
	
	@Value("${third.datasource.username}")
	private String username;
	
	@Value("${third.datasource.password}")
	private String password;
	
	@Value("${third.datasource.driver-class-name}")
	private String className;
	
	@Value("${third.jpa.properties.hibernate.dialect}")
	private String dialect;
	
	@Bean(name = "ThirdDataSource")
	public DataSource datasource() {
		DriverManagerDataSource ds = new DriverManagerDataSource();
		ds.setUrl(url);
		ds.setUsername(username);
		ds.setPassword(password);
		ds.setDriverClassName(className);
		return ds;
	}

	    @Bean(name = "thirdEntityManagerFactory")
	    public LocalContainerEntityManagerFactoryBean mysqlEntityManagerFactory() {
	    	LocalContainerEntityManagerFactoryBean bean = new LocalContainerEntityManagerFactoryBean();
	    	bean.setDataSource(datasource());
	    	JpaVendorAdapter adapter = new HibernateJpaVendorAdapter();
	    	bean.setJpaVendorAdapter(adapter);
	    	Map<String, Object> props = new HashMap<String, Object>();
	    	props.put("hibernate.hbm2ddl.auto", "update");
	    	props.put("hibernate.dialect",dialect);
	    	props.put("hibernate.physical_naming_strategy", "org.hibernate.boot.model.naming.PhysicalNamingStrategyStandardImpl");
//	    	props.put("hibernate.physical_naming_strategy", CamelCaseToUnderscoresNamingStrategy.class.getName());
	    	props.put("hibernate.show_sql", true);      
	    	props.put("hibernate.format_sql", true);
	    	bean.setJpaPropertyMap(props);
	    	bean.setPackagesToScan("com.rytways.mssql1.model");
	    	return bean;
	    }

    @Bean(name = "thirdTransactionManager")
    public PlatformTransactionManager sqlServerTransactionManager(
            @Qualifier("thirdEntityManagerFactory") EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
