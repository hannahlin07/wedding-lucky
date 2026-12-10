
package com.wedding.lucky.dto.room;

import com.wedding.lucky.enums.RoomStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * 修改婚禮房間狀態請求
 */
public record UpdateRoomStatusRequest(

        @NotNull(message = "房間狀態不得為空")
        RoomStatus status,

        @NotNull(message = "資料版本不得為空")
        @PositiveOrZero(message = "資料版本不得小於0")
        Long version

) {
}
