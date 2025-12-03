package org.example.model;

import java.sql.Date;

public record Design(
        int designId,
        int userId,
        String nickname,
        String description,
        String visibility,
        String status,
        Date creationDate) {
}
