
package com.wedding.lucky.dto.room;

import com.wedding.lucky.entity.EventRoom;
import com.wedding.lucky.enums.RoomStatus;

import java.time.LocalDate;

/**
 * 賓客端公開婚禮房間資訊
 */
public record PublicRoomResponse(

        String roomCode,
        String roomName,
        String groomName,
        String brideName,
        LocalDate eventDate,
        String description,
        RoomStatus status

) {

    public static PublicRoomResponse from(EventRoom room) {

        return new PublicRoomResponse(
                room.getRoomCode(),
                room.getRoomName(),
                room.getGroomName(),
                room.getBrideName(),
                room.getEventDate(),
                room.getDescription(),
                room.getStatus()
        );
    }
}
