
package bg.tu_varna.ii.restaurantmanager.model.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.Set;

@Entity
@Table(name = "shifts")
public class Shift {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column(nullable = false)
    private LocalDateTime endTime;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "shift_waiters",
            joinColumns = @JoinColumn(name = "shift_id"),
            inverseJoinColumns = @JoinColumn(name = "waiter_id")
    )
    private Set<User> waiters = new LinkedHashSet<>();

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    protected Shift() {}

    public Shift(LocalDateTime startTime, LocalDateTime endTime, Set<User> waiters) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.waiters = new LinkedHashSet<>(waiters);
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() {return id;}

    public LocalDateTime getStartTime() {return startTime;}

    public void setStartTime(LocalDateTime startTime) {this.startTime = startTime;}

    public LocalDateTime getEndTime() {return endTime;}

    public void setEndTime(LocalDateTime endTime) {this.endTime = endTime;}

    public Set<User> getWaiters() {return waiters;}

    public void setWaiters(Set<User> waiters) {this.waiters = new LinkedHashSet<>(waiters);}

    public LocalDateTime getCreatedAt() {return createdAt;}
}