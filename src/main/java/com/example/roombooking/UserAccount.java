package com.example.roombooking;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("users")
public class UserAccount {
    @Id private String id;
    private String name,email,password,role="CUSTOMER";
    public UserAccount(){}
    public UserAccount(String name,String email,String password,String role){this.name=name;this.email=email;this.password=password;this.role=role;}
    public String getId(){return id;} public void setId(String v){id=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getPassword(){return password;} public void setPassword(String v){password=v;}
    public String getRole(){return role;} public void setRole(String v){role=v;}
}
