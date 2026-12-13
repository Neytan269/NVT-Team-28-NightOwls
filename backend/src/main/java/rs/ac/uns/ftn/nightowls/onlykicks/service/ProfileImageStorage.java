package rs.ac.uns.ftn.nightowls.onlykicks.service;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import java.net.URI;
import java.util.UUID;

@Service
public class ProfileImageStorage {
    private final S3Client client; private final String bucket;
    public ProfileImageStorage(@Value("${storage.s3.endpoint}") String endpoint, @Value("${storage.s3.region}") String region,
            @Value("${storage.s3.access-key}") String accessKey, @Value("${storage.s3.secret-key}") String secretKey, @Value("${storage.s3.bucket}") String bucket) {
        this.bucket = bucket;
        this.client = S3Client.builder().endpointOverride(URI.create(endpoint)).region(Region.of(region))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKey, secretKey))).forcePathStyle(true).build();
    }
    @PostConstruct void ensureBucket() {
        try { client.headBucket(HeadBucketRequest.builder().bucket(bucket).build()); }
        catch (Exception missing) { client.createBucket(CreateBucketRequest.builder().bucket(bucket).build()); }
    }
    public String put(MultipartFile image) {
        try {
            String ext = "image/png".equals(image.getContentType()) ? ".png" : ".jpg";
            String key = "profiles/" + UUID.randomUUID() + ext;
            client.putObject(PutObjectRequest.builder().bucket(bucket).key(key).contentType(image.getContentType()).build(), RequestBody.fromBytes(image.getBytes()));
            return key;
        } catch (Exception exception) { throw new IllegalStateException("Čuvanje profilne slike nije uspelo.", exception); }
    }
    public void delete(String key) { if (key != null && !key.isBlank()) client.deleteObject(DeleteObjectRequest.builder().bucket(bucket).key(key).build()); }
}
