package com.campus.secondhand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.secondhand.entity.Message;
import com.campus.secondhand.exception.BusinessException;
import com.campus.secondhand.mapper.MessageMapper;
import com.campus.secondhand.service.MessageService;
import com.campus.secondhand.util.UserContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MessageServiceImpl implements MessageService {
    private final MessageMapper messageMapper;

    @Override
    public List<Message> list() {
        return messageMapper.selectList(new LambdaQueryWrapper<Message>()
                .eq(Message::getToUserId, UserContext.getUserId())
                .orderByDesc(Message::getCreatedAt));
    }

    @Override
    public void read(Long id) {
        Message message = messageMapper.selectById(id);
        if (message == null || !message.getToUserId().equals(UserContext.getUserId())) {
            throw new BusinessException(403, "无权操作该消息");
        }
        message.setIsRead(1);
        messageMapper.updateById(message);
    }
}
