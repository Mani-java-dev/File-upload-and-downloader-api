package com.file.uploaders.entity;

import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import lombok.Data;

@Entity
@Table(name = "up_users")
@Data
public class OnlineUsers {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(name = "user_name")
    private String userName;

    @Column(name = "user_number")
    private String userMobileNumber;

    @Column(name = "unique_id")
    private String userIdentityNumber;

    @Column(name = "dob")
    private String dateOfBirth;
}
