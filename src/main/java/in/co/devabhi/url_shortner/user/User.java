package in.co.devabhi.url_shortner.user;

import java.time.Instant;
import java.util.List;

import in.co.devabhi.url_shortner.common.entity.BaseEntity;
import in.co.devabhi.url_shortner.shortener.ShortenedUrl;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity(name = "users")
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "unique_user_email_deleted_at", columnNames = { "email", "deleted_at" })
})
@Setter
@Getter
public class User extends BaseEntity {

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String password;

    @Column(name = "email_verified")
    private Boolean emailVerified = false;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "last_login_at")
    private Instant lastLogin;

    @OneToMany(mappedBy = "user")
    private List<ShortenedUrl> shortenedUrls;

}
