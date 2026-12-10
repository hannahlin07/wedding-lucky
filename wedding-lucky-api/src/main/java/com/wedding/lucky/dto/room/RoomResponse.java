
package com.wedding.lucky.dto.room;

import com.wedding.lucky.entity.EventRoom;
import com.wedding.lucky.enums.RoomStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 管理端婚禮房間回傳資料
 */
public record RoomResponse(

        Long roomId,
        String roomCode,
        String roomName,
        String groomName,
        String brideName,
        LocalDate eventDate,
        String description,
        RoomStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        Long version

) {

    public static RoomResponse from(EventRoom room) {

        return new RoomResponse(
                room.getRoomId(),
                room.getRoomCode(),
                room.getRoomName(),
                room.getGroomName(),
                room.getBrideName(),
                room.getEventDate(),
                room.getDescription(),
                room.getStatus(),
                room.getCreatedAt(),
                room.getUpdatedAt(),
                room.getVersion()
        );
    }
}
