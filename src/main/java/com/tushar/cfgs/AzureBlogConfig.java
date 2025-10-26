package com.tushar.cfgs;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;


@Configuration
public class AzureBlogConfig {
	
	@Value("${azure.storage.connection-string}")
	private String ConnectionString;
	
	@Bean
	public BlobServiceClient blobServiceClient() {
		return new BlobServiceClientBuilder().connectionString(ConnectionString).buildClient();
	}

}
