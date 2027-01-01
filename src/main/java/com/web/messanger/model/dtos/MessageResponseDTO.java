package com.web.messanger.model.dtos;

public record MessageResponseDTO(
    Long messageId, String content, String senderName, Long groupId, String time) {}
