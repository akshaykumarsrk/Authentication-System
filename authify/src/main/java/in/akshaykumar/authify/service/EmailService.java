package in.akshaykumar.authify.service;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
@RequiredArgsConstructor
public class EmailService
{
    private final JavaMailSender mailSender;

    private final TemplateEngine templateEngine;

    @Value("${spring.mail.properties.mail.smtp.from}")
    private String fromEmail;

    public void sendWelcomeEmail(String toEmail, String name)
    {
        SimpleMailMessage mailMessage = new SimpleMailMessage();
        mailMessage.setFrom(fromEmail);
        mailMessage.setTo(toEmail);
        mailMessage.setSubject("Welcome to Our Platform");
        mailMessage.setText("Hello "+name+", \n\n Thanks for registering with us! \n\n Regards,\n Authify Team");
        mailSender.send(mailMessage);
    }

    // public void sendResetOtpEmail(String toEmail, String otp)
    // {
    //     SimpleMailMessage mailMessage = new SimpleMailMessage();
    //     mailMessage.setFrom(fromEmail);
    //     mailMessage.setTo(toEmail);
    //     mailMessage.setSubject("Reset Password");
    //     mailMessage.setText("Your OTP for resetting your password is " + otp +". Use this OTP to proceed with resetting your password");
    //     mailSender.send(mailMessage);
    // }

    // public void sendOtpEmail(String toEmail, String otp)
    // {
    //     SimpleMailMessage mailMessage = new SimpleMailMessage();
    //     mailMessage.setFrom(fromEmail);
    //     mailMessage.setTo(toEmail);
    //     mailMessage.setSubject("OTP for resetting your password");
    //     mailMessage.setText("Your OTP is "+otp+". Use this OTP to verify your account");
    //     mailSender.send(mailMessage);
    // }

    public void sendOtpEmail(String toEmail, String otp)  throws MessagingException
    {
        Context context = new Context();
        context.setVariable("email", toEmail);
        context.setVariable("otp", otp);

        String process = templateEngine.process("verify-email", context);
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage);

        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject("Account Verification OTP");
        helper.setText(process, true);

        mailSender.send(mimeMessage);
    }

    public void sendResetOtpEmail(String toEmail, String otp)  throws MessagingException
    {
        Context context = new Context();
        context.setVariable("email", toEmail);
        context.setVariable("otp", otp);

        String process = templateEngine.process("password-reset-email", context);
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(mimeMessage);

        helper.setFrom(fromEmail);
        helper.setTo(toEmail);
        helper.setSubject("Forgot your password");
        helper.setText(process, true);

        mailSender.send(mimeMessage);
    }
}
