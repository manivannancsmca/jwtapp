package com.jwtapp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.jwtapp.entity.RefreshToken;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
	@Query("SELECT COUNT(rt) > 0 FROM RefreshToken rt WHERE rt.user.username = :username")
	boolean existsByUsername(@Param("username") String username);

	
	Optional<RefreshToken> findByToken(String token);
}
