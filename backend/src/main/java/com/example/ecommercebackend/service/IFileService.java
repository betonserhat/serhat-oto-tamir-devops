package com.example.ecommercebackend.service;

import com.example.ecommercebackend.dto.FileRequestDto;
import com.example.ecommercebackend.entity.File;
import com.example.ecommercebackend.service.IStorageStrategy;

import java.util.List;

public interface IFileService<T extends File,R extends FileRequestDto> {
    T save(R file,Integer id);  // Dosya kaydetme
    String delete(Integer id);  // Dosya silme
    T getById(Integer id);  // Belirli ID'ye sahip dosyayı getir
    List<T> getAll();  // Tüm dosyaları getir
    void setStorageStrategy(IStorageStrategy strategy); // Depolama türünü belirle
    String getFileExtension(String fileName);
    boolean isFileExist(Integer id);
}
