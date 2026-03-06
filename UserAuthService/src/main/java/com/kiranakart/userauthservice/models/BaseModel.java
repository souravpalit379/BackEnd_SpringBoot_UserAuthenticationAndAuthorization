package com.kiranakart.userauthservice.models;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.MappedSuperclass;
//import org.springframework.data.annotation.Id;
import jakarta.persistence.Id;


import java.util.Date;

//no need tp create table in db for this class
//rather i have this fields defined for child classes of it
@MappedSuperclass
public abstract class BaseModel {
    @Id //act as primary key
    @GeneratedValue(strategy = GenerationType.IDENTITY)//tells orm to auto increment and generate ids
    private Long id;
    private Date createdAt;
    private Date updatedAt;
    private State state;

    public Long getId() {
        return id;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Date getUpdatedAt() {
        return updatedAt;
    }

    public State getState() {
        return state;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public void setUpdatedAt(Date updatedAt) {
        this.updatedAt = updatedAt;
    }

    public void setState(State state) {
        this.state = state;
    }
}
