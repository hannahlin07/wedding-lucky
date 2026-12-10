
package com.wedding.lucky.service;

import com.wedding.lucky.dto.PageResponse;
import com.wedding.lucky.dto.room.*;
import com.wedding.lucky.entity.EventRoom;
import com.wedding.lucky.enums.RoomStatus;
import com.wedding.lucky.exception.BusinessException;
import com.wedding.lucky.exception.ResourceNotFoundException;
import com.wedding.lucky.repository.EventRoomRepository;
import com.wedding.lucky.util.RoomCodeGenerator;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.Locale;
import java.util.Objects;

@Slf4j
@Service
@Validated
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EventRoomService {

    private static final int MAX_CODE_ATTEMPTS = 10;
    private static final int MAX_PAGE_SIZE = 100;

    private final EventRoomRepository roomRepository;
    private final RoomCodeGenerator roomCodeGenerator;

    /**
     * 建立婚禮房間
     */
    @Transactional
    public RoomResponse createRoom(
            @NotNull @Valid CreateRoomRequest request
    ) {

        EventRoom room = new EventRoom();

        room.setRoomCode(generateUniqueRoomCode());
        room.setRoomName(request.roomName().strip());
        room.setGroomName(request.groomName().strip());
        room.setBrideName(request.brideName().strip());
        room.setEventDate(request.eventDate());

        room.setDescription(
                normalizeDescription(request.description())
        );

        room.setStatus(RoomStatus.DRAFT);

        EventRoom savedRoom = roomRepository.saveAndFlush(room);

        log.info(
                "Wedding room created. roomId={}",
                savedRoom.getRoomId()
        );

        return RoomResponse.from(savedRoom);
    }

    /**
     * 分頁查詢婚禮房間
     */
    public PageResponse<RoomResponse> getRooms(
            String keyword,
            RoomStatus status,
            int page,
            int size
    ) {

        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_PAGINATION",
                    "頁碼不得小於0，每頁筆數必須介於1至100"
            );
        }

        String normalizedKeyword =
                keyword == null || keyword.isBlank()
                        ? null
                        : keyword.strip();

        if (normalizedKeyword != null
                && normalizedKeyword.length() > 100) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "INVALID_KEYWORD",
                    "搜尋關鍵字不得超過100字"
            );
        }

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by(
                        Sort.Order.desc("createdAt"),
                        Sort.Order.desc("roomId")
                )
        );

        Page<EventRoom> result = roomRepository.searchRooms(
                normalizedKeyword,
                status,
                pageable
        );

        Page<RoomResponse> response =
                result.map(RoomResponse::from);

        return PageResponse.from(response);
    }

    /**
     * 查詢婚禮房間詳細資訊
     */
    public RoomResponse getRoom(Long roomId) {

        EventRoom room = findRoomOrThrow(roomId);

        return RoomResponse.from(room);
    }

    /**
     * 修改婚禮房間基本資訊
     */
    @Transactional
    public RoomResponse updateRoom(
            Long roomId,
            @NotNull @Valid UpdateRoomRequest request
    ) {

        EventRoom room = findRoomOrThrow(roomId);

        validateVersion(room, request.version());

        ensureEditable(room);

        room.setRoomName(request.roomName().strip());
        room.setGroomName(request.groomName().strip());
        room.setBrideName(request.brideName().strip());
        room.setEventDate(request.eventDate());

        room.setDescription(
                normalizeDescription(request.description())
        );

        roomRepository.flush();

        log.info(
                "Wedding room updated. roomId={}",
                roomId
        );

        return RoomResponse.from(room);
    }

    /**
     * 修改婚禮房間狀態
     */
    @Transactional
    public RoomResponse updateStatus(
            Long roomId,
            @NotNull @Valid UpdateRoomStatusRequest request
    ) {

        EventRoom room = findRoomOrThrow(roomId);

        validateVersion(room, request.version());

        RoomStatus currentStatus = room.getStatus();
        RoomStatus targetStatus = request.status();

        // 相同狀態不重複更新
        if (currentStatus == targetStatus) {
            return RoomResponse.from(room);
        }

        validateStatusTransition(
                currentStatus,
                targetStatus
        );

        room.setStatus(targetStatus);

        roomRepository.flush();

        log.info(
                "Wedding room status changed. roomId={}, from={}, to={}",
                roomId,
                currentStatus,
                targetStatus
        );

        return RoomResponse.from(room);
    }

    /**
     * 賓客端查詢公開婚禮房間
     */
    public PublicRoomResponse getPublicRoom(String roomCode) {

        if (roomCode == null || roomCode.isBlank()) {
            throw new ResourceNotFoundException(
                    "找不到婚禮房間"
            );
        }

        String normalizedCode =
                roomCode.strip().toUpperCase(Locale.ROOT);

        EventRoom room = roomRepository
                .findByRoomCode(normalizedCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "找不到婚禮房間"
                        )
                );

        // 只有開放中的房間可供賓客查詢
        if (room.getStatus() != RoomStatus.OPEN) {
            throw new ResourceNotFoundException(
                    "找不到婚禮房間或活動尚未開放"
            );
        }

        return PublicRoomResponse.from(room);
    }

    /**
     * 共用：依主鍵查詢房間
     */
    private EventRoom findRoomOrThrow(Long roomId) {

        return roomRepository.findById(roomId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "找不到婚禮房間"
                        )
                );
    }

    /**
     * 共用：產生尚未使用的房間代碼候選值
     */
    private String generateUniqueRoomCode() {

        for (int i = 0; i < MAX_CODE_ATTEMPTS; i++) {

            String roomCode = roomCodeGenerator.generate();

            if (!roomRepository.existsByRoomCode(roomCode)) {
                return roomCode;
            }
        }

        throw new BusinessException(
                HttpStatus.SERVICE_UNAVAILABLE,
                "ROOM_CODE_GENERATION_FAILED",
                "暫時無法產生房間代碼，請稍後再試"
        );
    }

    /**
     * 共用：確認資料版本
     */
    private void validateVersion(
            EventRoom room,
            Long requestVersion
    ) {

        if (!Objects.equals(
                room.getVersion(),
                requestVersion
        )) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "VERSION_CONFLICT",
                    "資料已被其他使用者修改，請重新整理後再試"
            );
        }
    }

    /**
     * 共用：確認房間是否可修改
     */
    private void ensureEditable(EventRoom room) {

        if (room.getStatus() == RoomStatus.ARCHIVED) {

            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "ROOM_ARCHIVED",
                    "已封存的婚禮房間不得修改"
            );
        }
    }

    /**
     * 共用：驗證房間狀態轉換
     */
    private void validateStatusTransition(
            RoomStatus current,
            RoomStatus target
    ) {

        boolean allowed = switch (current) {

            case DRAFT ->
                    target == RoomStatus.OPEN;

            case OPEN ->
                    target == RoomStatus.CLOSED;

            case CLOSED ->
                    target == RoomStatus.OPEN
                            || target == RoomStatus.ARCHIVED;

            case ARCHIVED -> false;
        };

        if (!allowed) {
            throw new BusinessException(
                    HttpStatus.CONFLICT,
                    "INVALID_STATUS_TRANSITION",
                    "不允許房間狀態由 "
                            + current + " 變更為 " + target
            );
        }
    }

    /**
     * 共用：整理活動介紹
     */
    private String normalizeDescription(String description) {

        if (description == null || description.isBlank()) {
            return null;
        }

        return description.strip();
    }
}
