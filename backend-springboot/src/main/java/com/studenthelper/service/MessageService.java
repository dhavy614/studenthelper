package com.studenthelper.service;

import com.studenthelper.dto.MessageRequest;
import com.studenthelper.dto.MessageResponse;
import com.studenthelper.model.Message;
import com.studenthelper.model.User;
import com.studenthelper.repository.MessageRepository;
import com.studenthelper.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MessageService {

    @Autowired
    private MessageRepository messageRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Send a message
     */
    public MessageResponse sendMessage(MessageRequest messageRequest, Long senderId) {
        Optional<User> sender = userRepository.findById(senderId);
        Optional<User> recipient = userRepository.findById(messageRequest.getRecipientId());

        if (sender.isEmpty() || recipient.isEmpty()) {
            throw new RuntimeException("Sender or recipient not found");
        }

        Message message = new Message();
        message.setContent(messageRequest.getContent());
        message.setSender(sender.get());
        message.setReceiver(recipient.get());
        message.setIsRead(false);

        Message savedMessage = messageRepository.save(message);
        return convertToResponse(savedMessage);
    }

    /**
     * Get messages between two users
     */
    public List<MessageResponse> getConversation(Long userId1, Long userId2) {
        List<Message> messages = messageRepository.findBySenderIdAndReceiverId(userId1, userId2);
        // Also get messages in reverse direction
        List<Message> reverseMessages = messageRepository.findBySenderIdAndReceiverId(userId2, userId1);
        messages.addAll(reverseMessages);
        
        // Sort by creation date
        messages.sort((m1, m2) -> m1.getCreatedAt().compareTo(m2.getCreatedAt()));

        return messages.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all unread messages for a user
     */
    public List<MessageResponse> getUnreadMessages(Long userId) {
        List<Message> messages = messageRepository.findByReceiverIdAndIsReadFalse(userId);
        return messages.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Mark message as read
     */
    public MessageResponse markAsRead(Long messageId, Long userId) {
        Optional<Message> messageOptional = messageRepository.findById(messageId);
        if (messageOptional.isEmpty()) {
            throw new RuntimeException("Message not found");
        }

        Message message = messageOptional.get();

        // Verify the user is the receiver
        if (!message.getReceiver().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: You can only mark your own messages as read");
        }

        message.setIsRead(true);
        message.setReadAt(LocalDateTime.now());
        Message updatedMessage = messageRepository.save(message);
        return convertToResponse(updatedMessage);
    }

    /**
     * Delete message
     */
    public void deleteMessage(Long messageId, Long userId) {
        Optional<Message> messageOptional = messageRepository.findById(messageId);
        if (messageOptional.isEmpty()) {
            throw new RuntimeException("Message not found");
        }

        Message message = messageOptional.get();

        // Verify the user is either sender or receiver
        if (!message.getSender().getId().equals(userId) && !message.getReceiver().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized: You can only delete your own messages");
        }

        messageRepository.deleteById(messageId);
    }

    /**
     * Convert message entity to response DTO
     */
    private MessageResponse convertToResponse(Message message) {
        return new MessageResponse(
                message.getId(),
                message.getContent(),
                message.getIsRead(),
                message.getSender().getId(),
                message.getSender().getName(),
                message.getSender().getEmail(),
                message.getReceiver().getId(),
                message.getReceiver().getName(),
                message.getReceiver().getEmail(),
                message.getCreatedAt(),
                message.getReadAt()
        );
    }
}
