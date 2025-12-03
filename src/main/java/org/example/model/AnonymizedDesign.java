package org.example.model;

import java.sql.Date;

public record AnonymizedDesign(
        int designId,
        String nickname,
        String description,
        String status,
        Date creationDate) {

}
