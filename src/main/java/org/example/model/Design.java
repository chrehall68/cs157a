package org.example.model;

import java.util.Date;

public record Design(
        int designId,
        int userId,
        String nickname,
        String description,
        String visibility,
        String status,
        Date creationDate) {
}
