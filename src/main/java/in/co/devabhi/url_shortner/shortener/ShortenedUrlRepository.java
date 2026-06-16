package in.co.devabhi.url_shortner.shortener;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ShortenedUrlRepository extends JpaRepository<ShortenedUrl, Long> {
    boolean existsById(Long id);

    Optional<ShortenedUrl> findById(Long id);
}
