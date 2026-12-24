
package org.example.backend.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CloudinaryService {

    private final Cloudinary cloudinary;

    // UPLOAD IMAGE
    public Map<String, Object> uploadImage(
            MultipartFile file,
            String folder
    ) {

        try {

            if (file == null || file.isEmpty()) {
                throw new RuntimeException("Image file is required");
            }

            Map<?, ?> result = cloudinary.uploader().upload(
                    file.getBytes(),
                    ObjectUtils.asMap(
                            "folder", folder,
                            "resource_type", "image"
                    )
            );

            return Map.of(
                    "url", result.get("secure_url").toString(),
                    "publicId", result.get("public_id").toString()
            );

        } catch (IOException e) {

            throw new RuntimeException("Image upload failed", e);
        }
    }

    // DELETE IMAGE
    public void deleteImage(String publicId) {

        try {

            if (publicId == null || publicId.isBlank()) {
                return;
            }

            cloudinary.uploader().destroy(
                    publicId,
                    ObjectUtils.emptyMap()
            );

        } catch (Exception e) {

            throw new RuntimeException("Image deletion failed", e);
        }
    }
}
