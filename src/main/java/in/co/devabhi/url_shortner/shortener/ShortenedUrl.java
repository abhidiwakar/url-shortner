package in.co.devabhi.url_shortner.shortener;

import in.co.devabhi.url_shortner.common.entity.BaseEntity;
import in.co.devabhi.url_shortner.user.User;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@Entity(name = "shortened_url")
@Table(uniqueConstraints = {
        @UniqueConstraint(name = "unique_id_full_url", columnNames = { "id", "full_url", "deleted_at" })
})
public class ShortenedUrl extends BaseEntity {

    @Column(name = "full_url", nullable = false, columnDefinition = "TEXT")
    private String fullUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}
