package com.tushar.controller;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.models.BlobItem;
import com.tushar.service.AzureBlobService;

@RestController
@RequestMapping("/api/blob")
@CrossOrigin(origins = "http://localhost:8080")
public class AzureBlobController {

	@Autowired
	private AzureBlobService azureBlobService;
	
	@PostMapping("/upload")
	public ResponseEntity<String> uploadFiles(@RequestParam("file") MultipartFile file) throws IOException{
		String blobUrl = azureBlobService.uploadFile(file.getOriginalFilename(), file.getInputStream());
		return ResponseEntity.ok("File uploaded successfully " + blobUrl);
	}
	
	@GetMapping("/download/{blobName}")
	public ResponseEntity<InputStreamResource> downloadFile(@PathVariable String blobName){
		InputStream inputStream = azureBlobService.downloadFile(blobName);
		InputStreamResource resource = new InputStreamResource(inputStream);
		String contentType = "application/octet-stream";
		if(blobName.endsWith(".jpg") || blobName.endsWith(".jpeg")) {
			contentType = "image/jpeg";
		}else if(blobName.endsWith(".pdf")) {
			contentType = "application/pdf";
		}
		HttpHeaders headers = new HttpHeaders();
		headers.add("Content-Disposition", "attachment; filename=" + blobName);
        headers.add("Cache-Control", "no-cache, no-store, must-revalidate");
        headers.add("Pragma", "no-cache");
        headers.add("Expires", "0");
        
        return ResponseEntity.ok()
                .headers(headers)
                .contentType(MediaType.parseMediaType(contentType))
                .body(resource);
        
	}
	
	@DeleteMapping("/delete/{blobName}")
	public ResponseEntity<String> detelteFile(@PathVariable String blobName){
		azureBlobService.deleteFile(blobName);
		return ResponseEntity.ok("file deleted scuuessfully: " + blobName);
	}
	
	@GetMapping("/list")
	public ResponseEntity<List<String>> listFiles(){
		BlobContainerClient containerClient = azureBlobService.getContainerClient(); 
		List<String> fileNames = new ArrayList<>();
		for(BlobItem blobItem : containerClient.listBlobs()) {
			fileNames.add(blobItem.getName());
		}
		return ResponseEntity.ok(fileNames);
	}
	
}
