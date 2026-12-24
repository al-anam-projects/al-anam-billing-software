
package org.example.backend.category.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CategoryResponse {

    private Long id;

    private String categoryName;

    private String slug;

    private String description;

    private String imageUrl;

    private String imagePublicId;

    private Boolean status;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}
