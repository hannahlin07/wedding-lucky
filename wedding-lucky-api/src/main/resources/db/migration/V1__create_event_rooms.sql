
CREATE TABLE event_rooms (
                             room_id BIGINT NOT NULL AUTO_INCREMENT,
                             room_code VARCHAR(12) NOT NULL,
                             room_name VARCHAR(100) NOT NULL,
                             groom_name VARCHAR(50) NOT NULL,
                             bride_name VARCHAR(50) NOT NULL,
                             event_date DATE NOT NULL,
                             description VARCHAR(500) NULL,
                             status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',

                             created_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6),

                             updated_at DATETIME(6) NOT NULL
        DEFAULT CURRENT_TIMESTAMP(6)
        ON UPDATE CURRENT_TIMESTAMP(6),

                             version BIGINT NOT NULL DEFAULT 0,

                             CONSTRAINT pk_event_rooms
                                 PRIMARY KEY (room_id),

                             CONSTRAINT uk_event_rooms_room_code
                                 UNIQUE (room_code),

                             CONSTRAINT chk_event_rooms_status
                                 CHECK (status IN (
                                                   'DRAFT',
                                                   'OPEN',
                                                   'CLOSED',
                                                   'ARCHIVED'
                                     )),

                             INDEX idx_event_rooms_status_date (
        status,
        event_date
    )

) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;
