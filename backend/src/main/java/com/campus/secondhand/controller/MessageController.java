package com.campus.secondhand.controller;

import com.campus.secondhand.common.Result;
import com.campus.secondhand.entity.Message;
import com.campus.secondhand.service.MessageService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/message")
@RequiredArgsConstructor
public class MessageController {
    private final MessageService messageService;

    @GetMapping("/list")
    public Result<List<Message>> list() {
        return Result.success(messageService.list());
    }

    @PutMapping("/read/{id}")
    public Result<Void> read(@PathVariable Long id) {
        messageService.read(id);
        return Result.success();
    }
}
