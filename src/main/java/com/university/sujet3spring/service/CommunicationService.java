package com.university.sujet3spring.service;

import com.university.sujet3spring.model.Deliverable;
import com.university.sujet3spring.model.Message;
import com.university.sujet3spring.model.User;
import com.university.sujet3spring.repository.MessageRepository;
import com.university.sujet3spring.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CommunicationService {

    private final MessageRepository messageRepository;
    private final UserRepository userRepository;
    private final FileStorageService fileStorageService;

    public CommunicationService(MessageRepository messageRepository, UserRepository userRepository, FileStorageService fileStorageService) {
        this.messageRepository = messageRepository;
        this.userRepository = userRepository;
        this.fileStorageService = fileStorageService;
    }

    @Transactional
    public void sendMessage(String senderEmail, String receiverEmail, String subject, String content, MultipartFile attachment) {
        User sender = userRepository.findByEmail(senderEmail);
        User receiver = userRepository.findByEmail(receiverEmail);

        if (receiver == null) {
            throw new RuntimeException("Receiver not found");
        }

        Message message = new Message();
        message.setSender(sender);
        message.setReceiver(receiver);
        message.setSubject(subject);
        message.setContent(content);
        message.setSentAt(LocalDateTime.now());
        message.setRead(false);

        if (attachment != null && !attachment.isEmpty()) {
            String fileName = fileStorageService.storeFile(attachment);
            Deliverable file = new Deliverable();
            file.setFileName(attachment.getOriginalFilename());
            file.setPath(fileName);
            file.setUploadDate(LocalDateTime.now());
            message.setAttachment(file);
        }

        messageRepository.save(message);
    }

    public List<Message> getInbox(String email) {
        User user = userRepository.findByEmail(email);
        return messageRepository.findByReceiverIdOrderBySentAtDesc(user.getId());
    }

    public List<Message> getSent(String email) {
        User user = userRepository.findByEmail(email);
        return messageRepository.findBySenderIdOrderBySentAtDesc(user.getId());
    }
}
