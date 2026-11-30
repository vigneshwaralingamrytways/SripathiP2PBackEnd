package com.rytways.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.rytways.model.Token;

@Repository
public interface TokenRepo  extends JpaRepository<Token,Long>{

	Optional<Token> findByTokenType(String string);

}
