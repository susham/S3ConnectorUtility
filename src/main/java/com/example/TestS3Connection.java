package com.example;

import org.apache.commons.configuration.Configuration;
import org.apache.commons.configuration.PropertiesConfiguration;
import org.apache.logging.log4j.core.config.ConfigurationException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.ListBucketsResponse;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;
import software.amazon.awssdk.services.s3.model.Bucket;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.core.sync.ResponseTransformer;


public class TestS3Connection {

    public static void main(String[] args) {
       
       
        try{
         String configFileLocation = System.getProperty("config.file.location");
          System.out.println("DEBUG: config.file.location value is -> " + configFileLocation + " <-");
         Configuration config = new PropertiesConfiguration(configFileLocation);

         String accessKey = config.getString("S3ACCESSKEY");
         String secretKey = config.getString("S3SECRETKEY");
         String bucketName = config.getString("S3BUCKETNAME");
         String downloadObjKey = config.getString("S3DOWNLOAD_OBJKEY");
         String uploadObjKey = config.getString("S3UPLOAD_OBJKEY");
         String downloadPathStr = config.getString("FILE_DOWNLOAD_PATH");
         String regionName = config.getString("S3_REGION_NAME");
         Region region = Region.of(regionName);
         String localFilePath = config.getString("LOCAL_FILE_PATH");
         AwsBasicCredentials credentials = AwsBasicCredentials.create(accessKey, secretKey);
         StaticCredentialsProvider credentialsProvider = StaticCredentialsProvider.create(credentials);
         System.out.println("Connecting to region: " + region.toString());
            
            S3Client s3Client = S3Client.builder()
                    .region(region)
                    .credentialsProvider(credentialsProvider)
                    .build();
        
            listBuckets(s3Client);
            downloadObjectToFile(s3Client, bucketName, downloadObjKey, downloadPathStr);
            uploadFileToS3(bucketName,uploadObjKey,localFilePath,s3Client);
            s3Client.close();
            
        }
         
        catch (S3Exception e) {
            System.err.println("Error connecting to S3: " + e.awsErrorDetails().errorMessage());
        } catch (org.apache.commons.configuration.ConfigurationException e) {
            
            e.printStackTrace();
        }
       
    
    }

    public static void listBuckets(S3Client s3Client) {
        ListBucketsResponse response = s3Client.listBuckets();
        System.out.println("S3 Buckets in region:");
        for (Bucket bucket : response.buckets()) {
            System.out.println(" - " + bucket.name());
        }
    }
    
       public static void downloadObjectToFile(S3Client s3Client, String bucketName, String objectKey, String downloadPath) {
        try {
            Path downloadFilePath = Paths.get(downloadPath);
            
            GetObjectRequest getObjectRequest = GetObjectRequest.builder()
                    .bucket(bucketName)
                    .key(objectKey)
                    .build();

            // Use the getObject method with ResponseTransformer.toFile
            s3Client.getObject(getObjectRequest, ResponseTransformer.toFile(downloadFilePath));

            System.out.println("Successfully downloaded object '" + objectKey + "' to local file: " + downloadPath);

        } catch (S3Exception e) {
            System.err.println(e.awsErrorDetails().errorMessage());
        } catch (Exception e) {
            System.err.println("Error downloading file: " + e.getMessage());
        }
    }


    public static void uploadFileToS3(String bucketName, String key, String filePath,S3Client s3Client) {
        try {
            File file = new File(filePath);
            if (!file.exists()) {
                System.err.println("Error: File not found at " + filePath);
                
            }

            PutObjectRequest putObjectRequest = PutObjectRequest.builder()
                    .bucket(bucketName)
                    .key(key)
                    .build();

            // Upload the file using RequestBody.fromFile
            s3Client.putObject(putObjectRequest, RequestBody.fromFile(file));
            System.out.println("File uploaded successfully to S3: " + bucketName + "/" + key);
            

        } 
        catch (S3Exception e) {
            System.err.println("S3 error during file upload: " + e.getMessage());
        
        } 
    }

}

