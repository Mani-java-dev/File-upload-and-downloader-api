package com.file.uploaders.repository;

import com.file.uploaders.entity.OnlineUsers;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileUploadRepo extends JpaRepository<OnlineUsers,Integer> {

}
