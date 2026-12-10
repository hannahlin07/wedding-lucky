
package com.wedding.lucky.entity;

import com.wedding.lucky.enums.RoomStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "event_rooms")
@Getter
@Setter
@NoArgsConstructor
public class EventRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "room_id")
    private Long roomId;

    @Column(
            name = "room_code",
            nullable = false,
            unique = true,
            length = 12,
            updatable = false
    )
    private String roomCode;

    @Column(
            name = "room_name",
            nullable = false,
            length = 100
    )
    private String roomName;

    @Column(
            name = "groom_name",
            nullable = false,
            length = 50
    )
    private String groomName;

    @Column(
            name = "bride_name",
            nullable = false,
            length = 50
    )
    private String brideName;

    @Column(name = "event_date", nullable = false)
    private LocalDate eventDate;

    @Column(name = "description", length = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "status",
            nullable = false,
            length = 20
    )
    private RoomStatus status = RoomStatus.DRAFT;

    @CreationTimestamp
    @Column(
            name = "created_at",
            nullable = false,
            updatable = false
    )
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

}
