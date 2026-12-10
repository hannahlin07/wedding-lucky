
package com.wedding.lucky.dto.room;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/**
 * 建立婚禮房間請求
 */
public record CreateRoomRequest(

        @NotBlank(message = "婚禮名稱不得為空")
        @Size(max = 100, message = "婚禮名稱不得超過100字")
        String roomName,

        @NotBlank(message = "新郎姓名不得為空")
        @Size(max = 50, message = "新郎姓名不得超過50字")
        String groomName,

        @NotBlank(message = "新娘姓名不得為空")
        @Size(max = 50, message = "新娘姓名不得超過50字")
        String brideName,

        @NotNull(message = "婚禮日期不得為空")
        LocalDate eventDate,

        @Size(max = 500, message = "活動介紹不得超過500字")
        String description

) {
}
