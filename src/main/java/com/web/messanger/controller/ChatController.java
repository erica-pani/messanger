package com.web.messanger.controller;

import com.web.messanger.model.ChatMessage;
import com.web.messanger.model.Group;
import com.web.messanger.model.User;
import com.web.messanger.model.dtos.MessageRequestDTO;
import com.web.messanger.repos.GroupRepository;
import com.web.messanger.repos.MessageRepository;
import com.web.messanger.repos.UserRepository;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessageHeaderAccessor;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {

  private final UserRepository userRepository;

  private final SimpMessageSendingOperations messageTemplate;

  private final MessageRepository messageRepository;

  private final GroupRepository groupRepository;

  public ChatController(
      UserRepository userRepository,
      SimpMessageSendingOperations messageTemplate,
      MessageRepository messageRepository,
      GroupRepository groupRepository) {
    this.userRepository = userRepository;
    this.messageTemplate = messageTemplate;
    this.messageRepository = messageRepository;
    this.groupRepository = groupRepository;
  }

  @MessageMapping("/chat.sendMessage")
  public ChatMessage sendMessage(
      @Payload MessageRequestDTO message, SimpMessageHeaderAccessor accessor) {

    Optional<Group> group = groupRepository.findById(message.groupId());
    Optional<User> sender = userRepository.findByUsername(message.senderName());

    if (!sender.isPresent() || !group.isPresent()) {
      throw new UsernameNotFoundException("User or group not found");
    }

    var chatMessage =
        ChatMessage.builder()
            .content(message.content())
            .sender(sender.get())
            .group(group.get())
            .time(LocalTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
            .build();

    ChatMessage savedMessage = messageRepository.save(chatMessage);

    messageTemplate.convertAndSend(
        "/topic/public/" + savedMessage.getGroup().getId(), savedMessage);

    return savedMessage;
  }

  @MessageMapping("/chat.addUser")
  public ChatMessage addUser(
      @Payload MessageRequestDTO message, SimpMessageHeaderAccessor accessor) {

    Optional<Group> group = groupRepository.findById(message.groupId());
    Optional<User> sender = userRepository.findByUsername(message.senderName());

    if (!sender.isPresent() || !group.isPresent()) {
      throw new UsernameNotFoundException("User or group not found");
    }

    var chatMessage =
        ChatMessage.builder()
            .content(message.content())
            .sender(sender.get())
            .group(group.get())
            .time(LocalTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")))
            .build();

    accessor.getSessionAttributes().put("username", chatMessage.getSender().getUsername());

    messageTemplate.convertAndSend("/topic/public/" + chatMessage.getGroup().getId(), chatMessage);

    return chatMessage;
  }
}
