package com.joaopaulo.musicas.repositories;

import com.joaopaulo.musicas.entities.UserArtist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserArtistRepository extends MongoRepository<UserArtist, String> {

    Page<UserArtist> findByUserId(Long userId, Pageable pageable);

    List<UserArtist> findByUserId(Long userId);

    Optional<UserArtist> findByUserIdAndArtistId(Long userId, String artistId);

    void deleteByUserIdAndArtistId(Long userId, String artistId);

    boolean existsByUserIdAndArtistId(Long userId, String artistId);
}
