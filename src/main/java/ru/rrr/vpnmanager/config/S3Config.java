package ru.rrr.vpnmanager.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3Configuration;
import software.amazon.awssdk.services.s3.model.CreateBucketRequest;
import software.amazon.awssdk.services.s3.model.HeadBucketRequest;
import software.amazon.awssdk.services.s3.model.NoSuchBucketException;

import java.net.URI;
@Slf4j
@Configuration
public class S3Config {

    @Value("${aws.s3.endpoint}")
    private String endpoint;

    @Value("${aws.s3.access-key-id}")
    private String accessKey;

    @Value("${aws.s3.secret-access-key}")
    private String secretKey;

    @Value("${aws.s3.region}")
    private String region;
    @Value("${aws.s3.bucket-name}")
    private String bucketName;
    @Bean
    public S3Client s3Client() {
        S3Client s3Client = S3Client.builder()
                .endpointOverride(URI.create(endpoint)) // важная часть для MinIO
                .region(Region.of(region))
                .credentialsProvider(
                        StaticCredentialsProvider.create(
                                AwsBasicCredentials.create(accessKey, secretKey)
                        )
                )
                .serviceConfiguration(
                        S3Configuration.builder()
                                .pathStyleAccessEnabled(true) // для MinIO обязательно
                                .build()
                )
                .build();
        initializeBucket(s3Client);
        return s3Client;
    }

    /**
     * Проверяет доступность бакета и создает его при необходимости.
     */
    private void initializeBucket(S3Client client) {
        try {
            client.headBucket(HeadBucketRequest.builder()
                    .bucket(bucketName)
                    .build());
            log.info("S3 bucket '{}' is accessible", bucketName);
        } catch (NoSuchBucketException e) {
            createBucket(client);
        }
    }

    private void createBucket(S3Client client) {
        client.createBucket(CreateBucketRequest.builder()
                .bucket(bucketName)
                .build());
        log.info("Bucket '{}' created successfully", bucketName);
    }
}