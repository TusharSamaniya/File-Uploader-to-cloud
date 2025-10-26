package com.tushar.service;

import java.io.InputStream;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.azure.storage.blob.BlobClient;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;

import lombok.Getter;

@Service("serve")
@Getter
public class AzureBlobService {
	
	@Autowired
	private BlobServiceClient blobServiceClient;
	
	@Value("${azure.storage.container-name}")
	private String containerName;
	
	 public BlobContainerClient getContainerClient() {
	        return blobServiceClient.getBlobContainerClient(containerName);
	 }
	
	
	//Upload files to Azure Blob Storage
	public String uploadFile(String blobName, InputStream inputStream) {
		
		BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(containerName);
		BlobClient blobClient = containerClient.getBlobClient(blobName);
		blobClient.upload(inputStream, true);
		return blobClient.getBlobUrl();
	}
	
	//Download file from the Azure Blob Storage
	public InputStream downloadFile(String BlobName) {
		BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(containerName);
		BlobClient blobClient= containerClient.getBlobClient(BlobName);
		return blobClient.openInputStream();
	}
	
	//Delete tfile from Azure Blob Storage
	public void deleteFile(String blobName) {
		BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(containerName);
		BlobClient blobclient = containerClient.getBlobClient(blobName);
		blobclient.delete();
	}

}
