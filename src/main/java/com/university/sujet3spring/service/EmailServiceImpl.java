package com.university.sujet3spring.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Override
    public void sendSimpleMessage(String to, String subject, String text) {
        logger.info("================ EMAIL SIMULATION ================");
        logger.info("TO: {}", to);
        logger.info("SUBJECT: {}", subject);
        logger.info("TEXT: {}", text);
        logger.info("==================================================");
    }
}
