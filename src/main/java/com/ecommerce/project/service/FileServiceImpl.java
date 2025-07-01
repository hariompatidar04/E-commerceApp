package com.ecommerce.project.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileServiceImpl implements FileService {
    @Override
    public String uplodeImage(String path, MultipartFile file) throws IOException {
        //getting the original/curren file name
        String orignalFileName = file.getOriginalFilename();

        //generating unique name of the file
        String randomfileName = UUID.randomUUID().toString();
        //concting orignal file type with randimFileName
        String newFileName = randomfileName.concat(orignalFileName.substring(orignalFileName.lastIndexOf(".")));
        //new path name
        String filePath = path + File.separator + newFileName;

        File folder = new File(path);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        Files.copy(file.getInputStream(), Paths.get(filePath));

        return newFileName;
    }
}
