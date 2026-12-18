package com.campus.secondhand.service;

import com.campus.secondhand.entity.Message;

import java.util.List;

public interface MessageService {
    List<Message> list();
    void read(Long id);
}
