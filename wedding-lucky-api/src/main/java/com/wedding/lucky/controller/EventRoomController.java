
package com.wedding.lucky.controller;

import com.wedding.lucky.dto.PageResponse;
import com.wedding.lucky.dto.room.CreateRoomRequest;
import com.wedding.lucky.dto.room.UpdateRoomRequest;
import com.wedding.lucky.dto.room.UpdateRoomStatusRequest;
import com.wedding.lucky.dto.room.RoomResponse;
import com.wedding.lucky.dto.room.PublicRoomResponse;
import com.wedding.lucky.enums.RoomStatus;
import com.wedding.lucky.service.EventRoomService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class EventRoomController {

    private final EventRoomService roomService;

    /**
     * 建立婚禮房間
     */
    @PostMapping("/admin/rooms")
    public ResponseEntity<RoomResponse> createRoom(
            @Valid @RequestBody CreateRoomRequest request
    ) {
        RoomResponse response = roomService.createRoom(request);

        URI location = URI.create(
                "/api/admin/rooms/" + response.roomId()
        );

        return ResponseEntity
                .created(location)
                .body(response);
    }

    /**
     * 查詢婚禮房間清單
     * 支援關鍵字、狀態篩選與分頁
     */
    @GetMapping("/admin/rooms")
    public ResponseEntity<PageResponse<RoomResponse>> getRooms(
            @RequestParam(name = "keyword", required = false)
            String keyword,

            @RequestParam(name = "status", required = false)
            RoomStatus status,

            @RequestParam(name = "page", defaultValue = "0")
            int page,

            @RequestParam(name = "size", defaultValue = "10")
            int size
    ) {
        PageResponse<RoomResponse> response =
                roomService.getRooms(keyword, status, page, size);

        return ResponseEntity.ok(response);
    }

    /**
     * 查詢單一婚禮房間詳細資料
     */
    @GetMapping("/admin/rooms/{roomId}")
    public ResponseEntity<RoomResponse> getRoom(
            @PathVariable("roomId") @Positive Long roomId
    ) {
        RoomResponse response = roomService.getRoom(roomId);

        return ResponseEntity.ok(response);
    }

    /**
     * 修改婚禮房間基本資料
     */
    @PutMapping("/admin/rooms/{roomId}")
    public ResponseEntity<RoomResponse> updateRoom(
            @PathVariable("roomId") @Positive Long roomId,

            @Valid @RequestBody UpdateRoomRequest request
    ) {
        RoomResponse response =
                roomService.updateRoom(roomId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * 修改婚禮房間狀態
     */
    @PatchMapping("/admin/rooms/{roomId}/status")
    public ResponseEntity<RoomResponse> updateStatus(
            @PathVariable("roomId") @Positive Long roomId,

            @Valid @RequestBody UpdateRoomStatusRequest request
    ) {
        RoomResponse response =
                roomService.updateStatus(roomId, request);

        return ResponseEntity.ok(response);
    }

    /**
     * 賓客查詢公開婚禮房間
     * 僅允許查詢 OPEN 狀態的房間
     */
    @GetMapping("/rooms/{roomCode}")
    public ResponseEntity<PublicRoomResponse> getPublicRoom(
            @PathVariable("roomCode") String roomCode
    ) {
        PublicRoomResponse response =
                roomService.getPublicRoom(roomCode);

        return ResponseEntity.ok(response);
    }
}
