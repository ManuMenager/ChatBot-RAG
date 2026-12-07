package ar.edu.unq.epersgeist.modelo;
import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;

import java.util.Date;

@MappedSuperclass
public abstract class Auditable {

    @Temporal(TemporalType.TIMESTAMP)
    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    protected Date createdAt;

    @Temporal(TemporalType.TIMESTAMP)
    @Column(nullable = true)
    protected Date updatedAt;

    @Column(nullable = false)
    protected Boolean deletedAt = false;

    @PrePersist
    protected void onCreate() {
        this.createdAt = new Date();
        this.deletedAt = false;
    }


    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = new Date();
    }

    public Date getCreatedAt() { return createdAt; }

    public Date getUpdatedAt() { return updatedAt; }

    public Boolean getDeletedAt() { return deletedAt; }

    public void setDeletedAt(Boolean deletedAt) { this.deletedAt = deletedAt; }

}
