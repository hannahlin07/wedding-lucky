
package com.wedding.lucky.repository;

import com.wedding.lucky.entity.EventRoom;
import com.wedding.lucky.enums.RoomStatus;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface EventRoomRepository
        extends JpaRepository<EventRoom, Long> {

    Optional<EventRoom> findByRoomCode(String roomCode);

    boolean existsByRoomCode(String roomCode);

    Page<EventRoom> findByStatus(
            RoomStatus status,
            Pageable pageable
    );

    Page<EventRoom> findByRoomNameContainingIgnoreCase(
            String roomName,
            Pageable pageable
    );

    /**
     * 婚禮房間多條件分頁查詢
     */
    @Query("""
        SELECT r
        FROM EventRoom r
        WHERE
            (:status IS NULL OR r.status = :status)
        AND
            (
                :keyword IS NULL
                OR LOWER(r.roomName)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(r.roomCode)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(r.groomName)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
                OR LOWER(r.brideName)
                    LIKE LOWER(CONCAT('%', :keyword, '%'))
            )
        """)
    Page<EventRoom> searchRooms(
            @Param("keyword") String keyword,
            @Param("status") RoomStatus status,
            Pageable pageable
    );
}
