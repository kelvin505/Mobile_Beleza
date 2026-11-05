package com.senacdf.belezamobile.util;

import com.senacdf.belezamobile.BuildConfig;

import java.io.UnsupportedEncodingException;
import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.IllegalWriteException;
import javax.mail.Message;
import javax.mail.MessagingException;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;

public class EmailSender {

    private static final String SENDER_EMAIL = BuildConfig.GMAIL_USER;
    private static final String SENDER_PASSWORD = BuildConfig.GMAIL_APP_PASSWORD;

    public static void enviarCodigo(String destinatario, String codigo)
            throws EmailException, UnsupportedEncodingException, MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");
        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(SENDER_EMAIL, "Salão-Escola Senac"));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
        message.setSubject("Código de Recuperação de Senha - Salão Senac");
        message.setText("Olá,\n\nSeu código de verificação para recuperação de senha é: " + codigo + "\n\nAtenciosamente,\nEquipe Salão-Escola Senac");

        Transport.send(message);
    }
}
