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
@EnableJpaRepositories(basePackages = "com.rytways.mssql4.repo", entityManagerFactoryRef = "sixthEntityManagerFactory", transactionManagerRef = "sixthTransactionManager")
@EntityScan(basePackages = "com.rytways.mssql4.model")
public class SixthDataSourceConfig {

	@Value("${sixth.datasource.url}")
	private String url;

	@Value("${sixth.datasource.username}")
	private String username;

	@Value("${sixth.datasource.password}")
	private String password;

	@Value("${sixth.datasource.driver-class-name}")
	private String className;

	@Value("${sixth.jpa.properties.hibernate.dialect:org.hibernate.dialect.MySQL8Dialect}")
	private String dialect;

	@Bean(name = "sixthDataSource")
	public DataSource sixthDataSource() {
		DriverManagerDataSource ds = new DriverManagerDataSource();
		ds.setUrl(url);
		ds.setUsername(username);
		ds.setPassword(password);
		ds.setDriverClassName(className);
		return ds;
	}

	@Bean(name = "sixthEntityManagerFactory")
	public LocalContainerEntityManagerFactoryBean sixthEntityManagerFactory(
			@Qualifier("sixthDataSource") DataSource dataSource) {
		LocalContainerEntityManagerFactoryBean bean = new LocalContainerEntityManagerFactoryBean();
		bean.setDataSource(dataSource);
		JpaVendorAdapter adapter = new HibernateJpaVendorAdapter();
		bean.setJpaVendorAdapter(adapter);
		Map<String, Object> props = new HashMap<String, Object>();
		props.put("hibernate.hbm2ddl.auto", "update");
		props.put("hibernate.dialect", dialect);
		props.put("hibernate.physical_naming_strategy", CamelCaseToUnderscoresNamingStrategy.class.getName());
		props.put("hibernate.show_sql", true);
		props.put("hibernate.format_sql", true);
		bean.setJpaPropertyMap(props);
		bean.setPackagesToScan("com.rytways.mssql4.model");
		return bean;
	}

	@Bean(name = "sixthTransactionManager")
	public PlatformTransactionManager sixthTransactionManager(
			@Qualifier("sixthEntityManagerFactory") EntityManagerFactory emf) {
		return new JpaTransactionManager(emf);
	}
}
